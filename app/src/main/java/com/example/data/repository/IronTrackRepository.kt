package com.example.data.repository

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import com.example.data.local.IronTrackDatabase
import com.example.data.local.SeedData
import com.example.data.local.entity.BodyMeasurement
import com.example.data.local.entity.Exercise
import com.example.data.local.entity.FitnessGoal
import com.example.data.local.entity.FoodEntry
import com.example.data.local.entity.FoodItem
import com.example.data.local.entity.Meal
import com.example.data.local.entity.ProgressPhoto
import com.example.data.local.entity.SleepEntry
import com.example.data.local.entity.UserProfile
import com.example.data.local.entity.UserSettings
import com.example.data.local.entity.WaterEntry
import com.example.data.local.entity.WeightEntry
import com.example.data.local.entity.Workout
import com.example.data.local.entity.WorkoutCategory
import com.example.data.local.entity.WorkoutExercise
import com.example.data.local.entity.WorkoutSet
import com.example.domain.EthiopianCalendarConverter
import com.example.domain.ExperienceLevel
import com.example.domain.FitnessCalculator
import com.example.domain.FitnessGoalType
import com.example.domain.ActivityLevel
import com.example.domain.Gender
import com.example.domain.MealType
import com.example.domain.PhotoCategory
import com.example.domain.SleepQuality
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

class IronTrackRepository(
    private val db: IronTrackDatabase,
    private val appContext: Context
) {
    private val profileDao = db.userProfileDao()
    private val settingsDao = db.userSettingsDao()
    private val nutritionDao = db.nutritionDao()
    private val workoutDao = db.workoutDao()
    private val bodyDao = db.bodyTrackingDao()

    val profileFlow: Flow<UserProfile?> = profileDao.observeProfile()
    val settingsFlow: Flow<UserSettings> = settingsDao.observeSettings().map { it ?: UserSettings() }

    val foodItemsFlow: Flow<List<FoodItem>> = nutritionDao.observeAllFoodItems()
    val allFoodEntriesFlow: Flow<List<FoodEntry>> = nutritionDao.observeAllFoodEntries()
    fun observeFoodEntriesForDate(dateKey: String): Flow<List<FoodEntry>> =
        nutritionDao.observeFoodEntriesForDate(dateKey)

    val workoutCategoriesFlow: Flow<List<WorkoutCategory>> = workoutDao.observeCategories()
    val exercisesFlow: Flow<List<Exercise>> = workoutDao.observeExercises()
    val workoutsFlow: Flow<List<Workout>> = workoutDao.observeWorkouts()
    val activeWorkoutFlow: Flow<Workout?> = workoutDao.observeActiveWorkout()
    val allWorkoutSetsFlow: Flow<List<WorkoutSet>> = workoutDao.observeAllSets()
    fun observeWorkoutExercises(workoutId: Long): Flow<List<WorkoutExercise>> =
        workoutDao.observeWorkoutExercises(workoutId)
    fun observeSetsForWorkout(workoutId: Long): Flow<List<WorkoutSet>> =
        workoutDao.observeSetsForWorkout(workoutId)

    val weightEntriesFlow: Flow<List<WeightEntry>> = bodyDao.observeWeightEntries()
    val bodyMeasurementsFlow: Flow<List<BodyMeasurement>> = bodyDao.observeBodyMeasurements()
    val allWaterEntriesFlow: Flow<List<WaterEntry>> = bodyDao.observeAllWaterEntries()
    fun observeWaterForDate(dateKey: String): Flow<List<WaterEntry>> = bodyDao.observeWaterForDate(dateKey)
    val sleepEntriesFlow: Flow<List<SleepEntry>> = bodyDao.observeSleepEntries()
    val progressPhotosFlow: Flow<List<ProgressPhoto>> = bodyDao.observeProgressPhotos()
    val fitnessGoalsFlow: Flow<List<FitnessGoal>> = bodyDao.observeFitnessGoals()

    suspend fun ensureSeeded() {
        db.withTransaction {
            if (settingsDao.getSettingsOnce() == null) {
                settingsDao.upsertSettings(UserSettings())
            }
            if (nutritionDao.getFoodItemCount() == 0) {
                nutritionDao.insertFoodItems(SeedData.defaultFoodItems())
            }
            if (workoutDao.getCategoryCount() == 0) {
                workoutDao.insertCategories(SeedData.defaultCategories())
            }
            if (workoutDao.getExerciseCount() == 0) {
                workoutDao.insertExercises(SeedData.defaultExercises())
            }
            if (bodyDao.getAllFitnessGoalsOnce().isEmpty()) {
                SeedData.defaultGoals().forEach { bodyDao.upsertFitnessGoal(it) }
            }
        }
    }

    suspend fun saveProfile(profile: UserProfile, syncWeightEntry: Boolean = false) {
        db.withTransaction {
            profileDao.upsertProfile(profile.copy(id = 1, updatedAt = System.currentTimeMillis()))
            if (syncWeightEntry) {
                bodyDao.upsertWeightEntry(
                    WeightEntry(
                        dateKey = EthiopianCalendarConverter.todayKey(),
                        weightKg = profile.currentWeightKg,
                        note = "Profile update"
                    )
                )
            }
            syncCalculatedGoals(profile)
        }
    }

    private suspend fun syncCalculatedGoals(profile: UserProfile) {
        val gender = runCatching { Gender.valueOf(profile.gender) }.getOrDefault(Gender.MALE)
        val activity = runCatching { ActivityLevel.valueOf(profile.activityLevel) }.getOrDefault(ActivityLevel.MODERATELY_ACTIVE)
        val goal = runCatching { FitnessGoalType.valueOf(profile.mainGoal) }.getOrDefault(FitnessGoalType.MUSCLE_GAIN)
        val targets = FitnessCalculator.calculateAllTargets(
            weightKg = profile.currentWeightKg,
            heightCm = profile.heightCm,
            age = profile.age,
            gender = gender,
            activityLevel = activity,
            goalType = goal,
            customSurplusKcal = profile.customSurplusKcal,
            customDeficitKcal = profile.customDeficitKcal
        )
        val existing = bodyDao.getAllFitnessGoalsOnce().associateBy { it.goalKey }
        val updates = listOf(
            FitnessGoal(
                id = existing["TARGET_WEIGHT"]?.id ?: 0,
                goalKey = "TARGET_WEIGHT",
                title = "Target Body Weight",
                targetValue = profile.targetWeightKg,
                unit = "kg"
            ),
            FitnessGoal(
                id = existing["DAILY_CALORIES"]?.id ?: 0,
                goalKey = "DAILY_CALORIES",
                title = "Daily Calories",
                targetValue = (profile.dailyCalorieTargetOverride ?: targets.dailyCalorieTarget).toDouble(),
                unit = "kcal"
            ),
            FitnessGoal(
                id = existing["DAILY_PROTEIN"]?.id ?: 0,
                goalKey = "DAILY_PROTEIN",
                title = "Daily Protein",
                targetValue = (profile.dailyProteinTargetOverride ?: targets.proteinGrams).toDouble(),
                unit = "g"
            ),
            FitnessGoal(
                id = existing["DAILY_WATER"]?.id ?: 0,
                goalKey = "DAILY_WATER",
                title = "Daily Water",
                targetValue = (profile.dailyWaterTargetMlOverride ?: targets.recommendedWaterMl).toDouble(),
                unit = "ml"
            ),
            FitnessGoal(
                id = existing["WEEKLY_WORKOUTS"]?.id ?: 0,
                goalKey = "WEEKLY_WORKOUTS",
                title = "Weekly Workouts",
                targetValue = profile.workoutsPerWeek.toDouble(),
                unit = "sessions"
            ),
            FitnessGoal(
                id = existing["SLEEP_DURATION"]?.id ?: 0,
                goalKey = "SLEEP_DURATION",
                title = "Sleep Duration",
                targetValue = profile.sleepTargetHours,
                unit = "hrs"
            )
        )
        updates.forEach { bodyDao.upsertFitnessGoal(it) }
    }

    suspend fun saveSettings(settings: UserSettings) {
        settingsDao.upsertSettings(settings.copy(id = 1))
    }

    // Nutrition
    suspend fun upsertFoodItem(item: FoodItem): Long = nutritionDao.upsertFoodItem(item)
    suspend fun deleteFoodItem(item: FoodItem) = nutritionDao.deleteFoodItem(item)

    suspend fun logFoodEntry(entry: FoodEntry) {
        db.withTransaction {
            var meal = nutritionDao.getMealForDateAndType(entry.dateKey, entry.mealType)
            if (meal == null) {
                val mealId = nutritionDao.insertMeal(
                    Meal(dateKey = entry.dateKey, mealType = entry.mealType)
                )
                meal = Meal(id = mealId, dateKey = entry.dateKey, mealType = entry.mealType)
            }
            nutritionDao.upsertFoodEntry(entry.copy(mealId = meal.id))
        }
    }

    suspend fun deleteFoodEntry(entry: FoodEntry) = nutritionDao.deleteFoodEntry(entry)

    // Workouts
    suspend fun addWorkoutCategory(name: String) {
        val clean = name.trim()
        if (clean.isNotEmpty()) {
            workoutDao.insertCategory(WorkoutCategory(name = clean, isCustom = true))
        }
    }

    suspend fun upsertExercise(exercise: Exercise): Long = workoutDao.upsertExercise(exercise)
    suspend fun deleteExercise(exercise: Exercise) = workoutDao.deleteExercise(exercise)

    suspend fun startWorkout(title: String, dateKey: String, selectedExercises: List<Exercise>): Long {
        return db.withTransaction {
            val workoutId = workoutDao.upsertWorkout(
                Workout(
                    title = title.ifBlank { "Strength Session" },
                    dateKey = dateKey,
                    startTimeMillis = System.currentTimeMillis(),
                    isCompleted = false
                )
            )
            selectedExercises.forEachIndexed { idx, ex ->
                workoutDao.upsertWorkoutExercise(
                    WorkoutExercise(
                        workoutId = workoutId,
                        exerciseId = ex.id,
                        exerciseName = ex.name,
                        category = ex.category,
                        targetSets = ex.defaultSets,
                        targetReps = ex.defaultReps,
                        targetWeightKg = ex.defaultWeightKg,
                        restSeconds = ex.defaultRestSeconds,
                        orderIndex = idx
                    )
                )
            }
            workoutId
        }
    }

    suspend fun addExerciseToWorkout(workoutId: Long, exercise: Exercise, targetSets: Int, targetReps: Int, targetWeightKg: Double) {
        val current = workoutDao.getWorkoutExercisesOnce(workoutId)
        workoutDao.upsertWorkoutExercise(
            WorkoutExercise(
                workoutId = workoutId,
                exerciseId = exercise.id,
                exerciseName = exercise.name,
                category = exercise.category,
                targetSets = targetSets,
                targetReps = targetReps,
                targetWeightKg = targetWeightKg,
                restSeconds = exercise.defaultRestSeconds,
                orderIndex = current.size
            )
        )
    }

    suspend fun updateWorkoutExerciseTargets(we: WorkoutExercise) {
        workoutDao.upsertWorkoutExercise(we)
    }

    suspend fun removeExerciseFromWorkout(we: WorkoutExercise) {
        workoutDao.deleteWorkoutExercise(we)
    }

    suspend fun logWorkoutSet(set: WorkoutSet): Long = workoutDao.upsertWorkoutSet(set)
    suspend fun deleteWorkoutSet(set: WorkoutSet) = workoutDao.deleteWorkoutSet(set)

    suspend fun finishWorkout(workoutId: Long, durationSeconds: Int, notes: String = "") {
        db.withTransaction {
            val workout = workoutDao.getWorkoutById(workoutId) ?: return@withTransaction
            val sets = workoutDao.observeSetsForWorkout(workoutId)
            val allSets = workoutDao.getAllWorkoutSetsOnce().filter { it.workoutId == workoutId && it.isCompleted }
            val volume = allSets.sumOf { it.weightKg * it.reps }
            workoutDao.upsertWorkout(
                workout.copy(
                    endTimeMillis = System.currentTimeMillis(),
                    durationSeconds = durationSeconds.coerceAtLeast(60),
                    totalSets = allSets.size,
                    totalVolumeKg = volume,
                    isCompleted = true,
                    notes = notes
                )
            )
        }
    }

    suspend fun deleteWorkout(workout: Workout) {
        db.withTransaction {
            workoutDao.deleteSetsByWorkout(workout.id)
            workoutDao.deleteExercisesByWorkout(workout.id)
            workoutDao.deleteWorkout(workout)
        }
    }

    // Weight, Measurements, Water, Sleep, Goals, Photos
    suspend fun saveWeightEntry(dateKey: String, weightKg: Double, note: String = "") {
        db.withTransaction {
            bodyDao.upsertWeightEntry(WeightEntry(dateKey = dateKey, weightKg = weightKg, note = note))
            if (dateKey == EthiopianCalendarConverter.todayKey()) {
                val profile = profileDao.getProfileOnce()
                if (profile != null) {
                    val updated = profile.copy(currentWeightKg = weightKg, updatedAt = System.currentTimeMillis())
                    profileDao.upsertProfile(updated)
                    syncCalculatedGoals(updated)
                }
            }
        }
    }

    suspend fun updateWeightEntry(entry: WeightEntry) = bodyDao.upsertWeightEntry(entry)
    suspend fun deleteWeightEntry(entry: WeightEntry) = bodyDao.deleteWeightEntry(entry)

    suspend fun saveBodyMeasurement(entry: BodyMeasurement) = bodyDao.upsertBodyMeasurement(entry)
    suspend fun deleteBodyMeasurement(entry: BodyMeasurement) = bodyDao.deleteBodyMeasurement(entry)

    suspend fun addWaterEntry(dateKey: String, amountMl: Int) {
        bodyDao.insertWaterEntry(WaterEntry(dateKey = dateKey, amountMl = amountMl))
    }

    suspend fun deleteWaterEntry(entry: WaterEntry) = bodyDao.deleteWaterEntry(entry)

    suspend fun saveSleepEntry(entry: SleepEntry) = bodyDao.upsertSleepEntry(entry)
    suspend fun deleteSleepEntry(entry: SleepEntry) = bodyDao.deleteSleepEntry(entry)

    suspend fun saveFitnessGoal(goal: FitnessGoal) = bodyDao.upsertFitnessGoal(goal)
    suspend fun deleteFitnessGoal(goal: FitnessGoal) = bodyDao.deleteFitnessGoal(goal)

    suspend fun saveProgressPhotoFromUri(uri: Uri, dateKey: String, category: PhotoCategory, note: String): ProgressPhoto? =
        withContext(Dispatchers.IO) {
            val dir = File(appContext.filesDir, "progress_photos").apply { mkdirs() }
            val outFile = File(dir, "photo_${System.currentTimeMillis()}.jpg")
            appContext.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(outFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext null
            val entity = ProgressPhoto(
                dateKey = dateKey,
                category = category.name,
                localFilePath = outFile.absolutePath,
                note = note
            )
            val id = bodyDao.insertProgressPhoto(entity)
            entity.copy(id = id)
        }

    suspend fun deleteProgressPhoto(photo: ProgressPhoto) = withContext(Dispatchers.IO) {
        runCatching { File(photo.localFilePath).delete() }
        bodyDao.deleteProgressPhoto(photo)
    }

    suspend fun saveCustomImageFromUri(uri: Uri, folder: String): String? =
        withContext(Dispatchers.IO) {
            val dir = File(appContext.filesDir, folder).apply { mkdirs() }
            val outFile = File(dir, "img_${System.currentTimeMillis()}.jpg")
            appContext.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(outFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext null
            outFile.absolutePath
        }

    // Optional Demo Mode
    suspend fun enableDemoData(enabled: Boolean) {
        db.withTransaction {
            val currentSettings = settingsDao.getSettingsOnce() ?: UserSettings()
            settingsDao.upsertSettings(currentSettings.copy(demoModeEnabled = enabled))
            if (!enabled) return@withTransaction

            val today = EthiopianCalendarConverter.todayKey()
            val profile = profileDao.getProfileOnce() ?: UserProfile(
                fullName = "Dawit T.",
                gender = Gender.MALE.name,
                age = 26,
                heightCm = 178.0,
                currentWeightKg = 72.8,
                targetWeightKg = 76.0,
                mainGoal = FitnessGoalType.MUSCLE_GAIN.name,
                workoutsPerWeek = 4,
                activityLevel = ActivityLevel.MODERATELY_ACTIVE.name,
                onboardingCompleted = true
            )
            profileDao.upsertProfile(profile.copy(onboardingCompleted = true))
            syncCalculatedGoals(profile)

            // Seed 14 days of realistic optional demo weight, nutrition, water, sleep, and 4 workouts
            val exercises = workoutDao.getAllExercisesOnce()
            val bench = exercises.firstOrNull { it.name == "Bench Press" }
            val squat = exercises.firstOrNull { it.name == "Barbell Squat" }
            val row = exercises.firstOrNull { it.name == "Barbell Row" }
            val press = exercises.firstOrNull { it.name == "Shoulder Press" }

            for (daysAgo in 13 downTo 0) {
                val dk = EthiopianCalendarConverter.dateKeyDaysAgo(daysAgo, today)
                val w = 71.9 + ((13 - daysAgo) * 0.07)
                bodyDao.upsertWeightEntry(WeightEntry(dateKey = dk, weightKg = ((w * 10).toInt() / 10.0), note = "Demo check-in"))
                bodyDao.insertWaterEntry(WaterEntry(dateKey = dk, amountMl = 2200 + (daysAgo % 3) * 300))
                bodyDao.upsertSleepEntry(
                    SleepEntry(
                        dateKey = dk,
                        sleepTimeLabel = "22:30",
                        wakeTimeLabel = "06:15",
                        durationHours = 7.2 + (daysAgo % 3) * 0.4,
                        quality = if (daysAgo % 4 == 0) SleepQuality.EXCELLENT.name else SleepQuality.GOOD.name
                    )
                )
                nutritionDao.upsertFoodEntry(
                    FoodEntry(
                        dateKey = dk,
                        mealType = MealType.BREAKFAST.name,
                        foodName = "Rolled Oats & Boiled Eggs",
                        servingSizeGrams = 100.0,
                        quantityAmount = 150.0,
                        calories = 540,
                        proteinGrams = 29.0,
                        carbsGrams = 68.0,
                        fatGrams = 16.0
                    )
                )
                nutritionDao.upsertFoodEntry(
                    FoodEntry(
                        dateKey = dk,
                        mealType = MealType.LUNCH.name,
                        foodName = "Injera & Misir Wat with Chicken",
                        servingSizeGrams = 100.0,
                        quantityAmount = 300.0,
                        calories = 790,
                        proteinGrams = 48.0,
                        carbsGrams = 92.0,
                        fatGrams = 20.0
                    )
                )
                nutritionDao.upsertFoodEntry(
                    FoodEntry(
                        dateKey = dk,
                        mealType = MealType.DINNER.name,
                        foodName = "Shiro Wat, Injera & Roasted Peanuts",
                        servingSizeGrams = 100.0,
                        quantityAmount = 280.0,
                        calories = 860,
                        proteinGrams = 38.0,
                        carbsGrams = 104.0,
                        fatGrams = 26.0
                    )
                )
            }

            // 4 sample workouts across 2 weeks for progressive overload demonstration
            val workoutDays = listOf(11 to 40.0, 8 to 50.0, 4 to 42.5, 1 to 55.0)
            workoutDays.forEachIndexed { index, (daysAgo, baseWeight) ->
                val dk = EthiopianCalendarConverter.dateKeyDaysAgo(daysAgo, today)
                val ex = if (index % 2 == 0) bench else squat
                val ex2 = if (index % 2 == 0) row else press
                val startTs = System.currentTimeMillis() - (daysAgo * 86_400_000L)
                val wid = workoutDao.upsertWorkout(
                    Workout(
                        title = if (index % 2 == 0) "Upper Push & Pull" else "Lower & Shoulders",
                        dateKey = dk,
                        startTimeMillis = startTs,
                        endTimeMillis = startTs + 3_300_000L,
                        durationSeconds = 3300,
                        totalSets = 6,
                        totalVolumeKg = baseWeight * 30 + 30.0 * 30,
                        isCompleted = true
                    )
                )
                if (ex != null) {
                    val weId = workoutDao.upsertWorkoutExercise(
                        WorkoutExercise(
                            workoutId = wid,
                            exerciseId = ex.id,
                            exerciseName = ex.name,
                            category = ex.category,
                            targetSets = 3,
                            targetReps = 10,
                            targetWeightKg = baseWeight,
                            restSeconds = 90,
                            orderIndex = 0
                        )
                    )
                    for (s in 1..3) {
                        workoutDao.upsertWorkoutSet(
                            WorkoutSet(
                                workoutId = wid,
                                workoutExerciseId = weId,
                                exerciseId = ex.id,
                                exerciseName = ex.name,
                                setNumber = s,
                                reps = 10,
                                weightKg = baseWeight,
                                isCompleted = true,
                                timestamp = startTs + s * 180_000L
                            )
                        )
                    }
                }
                if (ex2 != null) {
                    val weId2 = workoutDao.upsertWorkoutExercise(
                        WorkoutExercise(
                            workoutId = wid,
                            exerciseId = ex2.id,
                            exerciseName = ex2.name,
                            category = ex2.category,
                            targetSets = 3,
                            targetReps = 10,
                            targetWeightKg = 30.0,
                            restSeconds = 90,
                            orderIndex = 1
                        )
                    )
                    for (s in 1..3) {
                        workoutDao.upsertWorkoutSet(
                            WorkoutSet(
                                workoutId = wid,
                                workoutExerciseId = weId2,
                                exerciseId = ex2.id,
                                exerciseName = ex2.name,
                                setNumber = s,
                                reps = 10,
                                weightKg = 30.0,
                                isCompleted = true,
                                timestamp = startTs + (s + 3) * 180_000L
                            )
                        )
                    }
                }
            }

            bodyDao.upsertBodyMeasurement(
                BodyMeasurement(
                    dateKey = EthiopianCalendarConverter.dateKeyDaysAgo(13, today),
                    bodyWeightKg = 71.9,
                    chestCm = 98.0,
                    waistCm = 79.0,
                    shouldersCm = 114.0,
                    leftBicepsCm = 34.5,
                    rightBicepsCm = 34.8,
                    leftForearmCm = 28.0,
                    rightForearmCm = 28.2,
                    thighsCm = 55.5,
                    neckCm = 37.5
                )
            )
            bodyDao.upsertBodyMeasurement(
                BodyMeasurement(
                    dateKey = today,
                    bodyWeightKg = 72.8,
                    chestCm = 99.0,
                    waistCm = 79.2,
                    shouldersCm = 115.0,
                    leftBicepsCm = 35.0,
                    rightBicepsCm = 35.2,
                    leftForearmCm = 28.3,
                    rightForearmCm = 28.5,
                    thighsCm = 56.2,
                    neckCm = 37.6
                )
            )
        }
    }

    // Export CSV
    suspend fun exportHistoryCsv(): File = withContext(Dispatchers.IO) {
        val dir = File(appContext.cacheDir, "exports").apply { mkdirs() }
        val out = File(dir, "irontrack_history_${EthiopianCalendarConverter.todayKey()}.csv")
        val sb = StringBuilder()
        sb.appendLine("type,date,detail,value1,value2,value3,value4")

        nutritionDao.getAllFoodEntriesOnce().forEach {
            sb.appendLine("FOOD,${it.dateKey},\"${it.foodName.replace("\"", "'")} (${it.mealType})\",${it.calories} kcal,${it.proteinGrams}g P,${it.carbsGrams}g C,${it.fatGrams}g F")
        }
        workoutDao.getAllWorkoutsOnce().forEach {
            sb.appendLine("WORKOUT,${it.dateKey},\"${it.title.replace("\"", "'")}\",${it.totalSets} sets,${it.totalVolumeKg} kg vol,${it.durationSeconds / 60} min,${if (it.isCompleted) "Completed" else "Active"}")
        }
        bodyDao.getAllWeightEntriesOnce().forEach {
            sb.appendLine("WEIGHT,${it.dateKey},Weight,${it.weightKg} kg,\"${it.note.replace("\"", "'")}\",,")
        }
        bodyDao.getAllWaterEntriesOnce().forEach {
            sb.appendLine("WATER,${it.dateKey},Hydration,${it.amountMl} ml,,,")
        }
        bodyDao.getAllSleepEntriesOnce().forEach {
            sb.appendLine("SLEEP,${it.dateKey},${it.sleepTimeLabel}-${it.wakeTimeLabel},${it.durationHours} hrs,${it.quality},,")
        }
        bodyDao.getAllBodyMeasurementsOnce().forEach {
            sb.appendLine("MEASUREMENT,${it.dateKey},Body Measurements,Chest ${it.chestCm ?: "-"},Waist ${it.waistCm ?: "-"},Biceps ${it.rightBicepsCm ?: "-"},Thighs ${it.thighsCm ?: "-"}")
        }
        out.writeText(sb.toString())
        out
    }

    // Local JSON Backup & Restore
    suspend fun createLocalBackupJson(): File = withContext(Dispatchers.IO) {
        val dir = File(appContext.filesDir, "backups").apply { mkdirs() }
        val file = File(dir, "irontrack_backup_latest.json")
        val root = JSONObject()
        root.put("version", 1)
        root.put("exportedAt", System.currentTimeMillis())

        profileDao.getProfileOnce()?.let { p ->
            root.put("profile", JSONObject().apply {
                put("fullName", p.fullName)
                put("gender", p.gender)
                put("age", p.age)
                put("heightCm", p.heightCm)
                put("currentWeightKg", p.currentWeightKg)
                put("targetWeightKg", p.targetWeightKg)
                put("experienceLevel", p.experienceLevel)
                put("mainGoal", p.mainGoal)
                put("workoutsPerWeek", p.workoutsPerWeek)
                put("activityLevel", p.activityLevel)
                put("preferredWorkoutMinutes", p.preferredWorkoutMinutes)
                put("preferredUnit", p.preferredUnit)
                put("customSurplusKcal", p.customSurplusKcal)
                put("customDeficitKcal", p.customDeficitKcal)
                put("targetWeeklyGainKg", p.targetWeeklyGainKg)
                put("sleepTargetHours", p.sleepTargetHours)
                put("onboardingCompleted", p.onboardingCompleted)
            })
        }

        root.put("foodEntries", JSONArray().apply {
            nutritionDao.getAllFoodEntriesOnce().forEach { e ->
                put(JSONObject().apply {
                    put("dateKey", e.dateKey)
                    put("mealType", e.mealType)
                    put("foodName", e.foodName)
                    put("servingSizeGrams", e.servingSizeGrams)
                    put("quantityAmount", e.quantityAmount)
                    put("calories", e.calories)
                    put("proteinGrams", e.proteinGrams)
                    put("carbsGrams", e.carbsGrams)
                    put("fatGrams", e.fatGrams)
                    put("timestamp", e.timestamp)
                })
            }
        })

        root.put("weightEntries", JSONArray().apply {
            bodyDao.getAllWeightEntriesOnce().forEach { w ->
                put(JSONObject().apply {
                    put("dateKey", w.dateKey)
                    put("weightKg", w.weightKg)
                    put("note", w.note)
                    put("timestamp", w.timestamp)
                })
            }
        })

        root.put("waterEntries", JSONArray().apply {
            bodyDao.getAllWaterEntriesOnce().forEach { w ->
                put(JSONObject().apply {
                    put("dateKey", w.dateKey)
                    put("amountMl", w.amountMl)
                    put("timestamp", w.timestamp)
                })
            }
        })

        root.put("sleepEntries", JSONArray().apply {
            bodyDao.getAllSleepEntriesOnce().forEach { s ->
                put(JSONObject().apply {
                    put("dateKey", s.dateKey)
                    put("sleepTimeLabel", s.sleepTimeLabel)
                    put("wakeTimeLabel", s.wakeTimeLabel)
                    put("durationHours", s.durationHours)
                    put("quality", s.quality)
                    put("timestamp", s.timestamp)
                })
            }
        })

        root.put("bodyMeasurements", JSONArray().apply {
            bodyDao.getAllBodyMeasurementsOnce().forEach { m ->
                put(JSONObject().apply {
                    put("dateKey", m.dateKey)
                    m.bodyWeightKg?.let { put("bodyWeightKg", it) }
                    m.chestCm?.let { put("chestCm", it) }
                    m.waistCm?.let { put("waistCm", it) }
                    m.shouldersCm?.let { put("shouldersCm", it) }
                    m.leftBicepsCm?.let { put("leftBicepsCm", it) }
                    m.rightBicepsCm?.let { put("rightBicepsCm", it) }
                    m.leftForearmCm?.let { put("leftForearmCm", it) }
                    m.rightForearmCm?.let { put("rightForearmCm", it) }
                    m.thighsCm?.let { put("thighsCm", it) }
                    m.neckCm?.let { put("neckCm", it) }
                    put("notes", m.notes)
                })
            }
        })

        root.put("workouts", JSONArray().apply {
            val allWe = workoutDao.getAllWorkoutExercisesOnce().groupBy { it.workoutId }
            val allSets = workoutDao.getAllWorkoutSetsOnce().groupBy { it.workoutId }
            workoutDao.getAllWorkoutsOnce().forEach { w ->
                put(JSONObject().apply {
                    put("title", w.title)
                    put("dateKey", w.dateKey)
                    put("startTimeMillis", w.startTimeMillis)
                    w.endTimeMillis?.let { put("endTimeMillis", it) }
                    put("durationSeconds", w.durationSeconds)
                    put("totalSets", w.totalSets)
                    put("totalVolumeKg", w.totalVolumeKg)
                    put("isCompleted", w.isCompleted)
                    put("notes", w.notes)
                    put("exercises", JSONArray().apply {
                        (allWe[w.id] ?: emptyList()).forEach { we ->
                            put(JSONObject().apply {
                                put("exerciseId", we.exerciseId)
                                put("exerciseName", we.exerciseName)
                                put("category", we.category)
                                put("targetSets", we.targetSets)
                                put("targetReps", we.targetReps)
                                put("targetWeightKg", we.targetWeightKg)
                                put("restSeconds", we.restSeconds)
                                put("orderIndex", we.orderIndex)
                            })
                        }
                    })
                    put("sets", JSONArray().apply {
                        (allSets[w.id] ?: emptyList()).forEach { s ->
                            put(JSONObject().apply {
                                put("exerciseId", s.exerciseId)
                                put("exerciseName", s.exerciseName)
                                put("setNumber", s.setNumber)
                                put("reps", s.reps)
                                put("weightKg", s.weightKg)
                                put("isCompleted", s.isCompleted)
                                put("timestamp", s.timestamp)
                            })
                        }
                    })
                })
            }
        })

        file.writeText(root.toString(2))
        file
    }

    suspend fun restoreFromBackupJson(jsonText: String): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val root = JSONObject(jsonText)
            db.withTransaction {
                clearUserRecordsOnly()
                root.optJSONObject("profile")?.let { p ->
                    profileDao.upsertProfile(
                        UserProfile(
                            id = 1,
                            fullName = p.optString("fullName", "Athlete"),
                            gender = p.optString("gender", Gender.MALE.name),
                            age = p.optInt("age", 25),
                            heightCm = p.optDouble("heightCm", 175.0),
                            currentWeightKg = p.optDouble("currentWeightKg", 70.0),
                            targetWeightKg = p.optDouble("targetWeightKg", 75.0),
                            experienceLevel = p.optString("experienceLevel", ExperienceLevel.BEGINNER.name),
                            mainGoal = p.optString("mainGoal", FitnessGoalType.MUSCLE_GAIN.name),
                            workoutsPerWeek = p.optInt("workoutsPerWeek", 4),
                            activityLevel = p.optString("activityLevel", ActivityLevel.MODERATELY_ACTIVE.name),
                            preferredWorkoutMinutes = p.optInt("preferredWorkoutMinutes", 60),
                            preferredUnit = p.optString("preferredUnit", com.example.domain.MeasurementUnit.METRIC.name),
                            customSurplusKcal = p.optInt("customSurplusKcal", 225),
                            customDeficitKcal = p.optInt("customDeficitKcal", 400),
                            targetWeeklyGainKg = p.optDouble("targetWeeklyGainKg", 0.25),
                            sleepTargetHours = p.optDouble("sleepTargetHours", 8.0),
                            onboardingCompleted = p.optBoolean("onboardingCompleted", true)
                        )
                    )
                }

                root.optJSONArray("foodEntries")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        nutritionDao.upsertFoodEntry(
                            FoodEntry(
                                dateKey = o.getString("dateKey"),
                                mealType = o.getString("mealType"),
                                foodName = o.getString("foodName"),
                                servingSizeGrams = o.optDouble("servingSizeGrams", 100.0),
                                quantityAmount = o.optDouble("quantityAmount", 100.0),
                                calories = o.optInt("calories", 0),
                                proteinGrams = o.optDouble("proteinGrams", 0.0),
                                carbsGrams = o.optDouble("carbsGrams", 0.0),
                                fatGrams = o.optDouble("fatGrams", 0.0),
                                timestamp = o.optLong("timestamp", System.currentTimeMillis())
                            )
                        )
                    }
                }

                root.optJSONArray("weightEntries")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        bodyDao.upsertWeightEntry(
                            WeightEntry(
                                dateKey = o.getString("dateKey"),
                                weightKg = o.getDouble("weightKg"),
                                note = o.optString("note", ""),
                                timestamp = o.optLong("timestamp", System.currentTimeMillis())
                            )
                        )
                    }
                }

                root.optJSONArray("waterEntries")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        bodyDao.insertWaterEntry(
                            WaterEntry(
                                dateKey = o.getString("dateKey"),
                                amountMl = o.getInt("amountMl"),
                                timestamp = o.optLong("timestamp", System.currentTimeMillis())
                            )
                        )
                    }
                }

                root.optJSONArray("sleepEntries")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        bodyDao.upsertSleepEntry(
                            SleepEntry(
                                dateKey = o.getString("dateKey"),
                                sleepTimeLabel = o.optString("sleepTimeLabel", "22:30"),
                                wakeTimeLabel = o.optString("wakeTimeLabel", "06:30"),
                                durationHours = o.getDouble("durationHours"),
                                quality = o.optString("quality", SleepQuality.GOOD.name),
                                timestamp = o.optLong("timestamp", System.currentTimeMillis())
                            )
                        )
                    }
                }

                root.optJSONArray("bodyMeasurements")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        bodyDao.upsertBodyMeasurement(
                            BodyMeasurement(
                                dateKey = o.getString("dateKey"),
                                bodyWeightKg = if (o.has("bodyWeightKg")) o.getDouble("bodyWeightKg") else null,
                                chestCm = if (o.has("chestCm")) o.getDouble("chestCm") else null,
                                waistCm = if (o.has("waistCm")) o.getDouble("waistCm") else null,
                                shouldersCm = if (o.has("shouldersCm")) o.getDouble("shouldersCm") else null,
                                leftBicepsCm = if (o.has("leftBicepsCm")) o.getDouble("leftBicepsCm") else null,
                                rightBicepsCm = if (o.has("rightBicepsCm")) o.getDouble("rightBicepsCm") else null,
                                leftForearmCm = if (o.has("leftForearmCm")) o.getDouble("leftForearmCm") else null,
                                rightForearmCm = if (o.has("rightForearmCm")) o.getDouble("rightForearmCm") else null,
                                thighsCm = if (o.has("thighsCm")) o.getDouble("thighsCm") else null,
                                neckCm = if (o.has("neckCm")) o.getDouble("neckCm") else null,
                                notes = o.optString("notes", "")
                            )
                        )
                    }
                }

                root.optJSONArray("workouts")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        val w = arr.getJSONObject(i)
                        val wid = workoutDao.upsertWorkout(
                            Workout(
                                title = w.getString("title"),
                                dateKey = w.getString("dateKey"),
                                startTimeMillis = w.getLong("startTimeMillis"),
                                endTimeMillis = if (w.has("endTimeMillis")) w.getLong("endTimeMillis") else null,
                                durationSeconds = w.optInt("durationSeconds", 0),
                                totalSets = w.optInt("totalSets", 0),
                                totalVolumeKg = w.optDouble("totalVolumeKg", 0.0),
                                isCompleted = w.optBoolean("isCompleted", true),
                                notes = w.optString("notes", "")
                            )
                        )
                        val exArr = w.optJSONArray("exercises")
                        var firstWeId = 0L
                        if (exArr != null) {
                            for (j in 0 until exArr.length()) {
                                val ex = exArr.getJSONObject(j)
                                val weId = workoutDao.upsertWorkoutExercise(
                                    WorkoutExercise(
                                        workoutId = wid,
                                        exerciseId = ex.optLong("exerciseId", 0),
                                        exerciseName = ex.getString("exerciseName"),
                                        category = ex.optString("category", "Chest"),
                                        targetSets = ex.optInt("targetSets", 3),
                                        targetReps = ex.optInt("targetReps", 10),
                                        targetWeightKg = ex.optDouble("targetWeightKg", 20.0),
                                        restSeconds = ex.optInt("restSeconds", 90),
                                        orderIndex = ex.optInt("orderIndex", j)
                                    )
                                )
                                if (j == 0) firstWeId = weId
                            }
                        }
                        val setsArr = w.optJSONArray("sets")
                        if (setsArr != null) {
                            for (j in 0 until setsArr.length()) {
                                val s = setsArr.getJSONObject(j)
                                workoutDao.upsertWorkoutSet(
                                    WorkoutSet(
                                        workoutId = wid,
                                        workoutExerciseId = firstWeId,
                                        exerciseId = s.optLong("exerciseId", 0),
                                        exerciseName = s.getString("exerciseName"),
                                        setNumber = s.optInt("setNumber", j + 1),
                                        reps = s.optInt("reps", 10),
                                        weightKg = s.optDouble("weightKg", 20.0),
                                        isCompleted = s.optBoolean("isCompleted", true),
                                        timestamp = s.optLong("timestamp", System.currentTimeMillis())
                                    )
                                )
                            }
                        }
                    }
                }
            }
            true
        }.getOrDefault(false)
    }

    suspend fun getLatestLocalBackupFile(): File? {
        val file = File(appContext.filesDir, "backups/irontrack_backup_latest.json")
        return if (file.exists()) file else null
    }

    private suspend fun clearUserRecordsOnly() {
        nutritionDao.deleteAllFoodEntries()
        nutritionDao.deleteAllMeals()
        workoutDao.deleteAllWorkoutSets()
        workoutDao.deleteAllWorkoutExercises()
        workoutDao.deleteAllWorkouts()
        bodyDao.deleteAllWeightEntries()
        bodyDao.deleteAllBodyMeasurements()
        bodyDao.deleteAllWaterEntries()
        bodyDao.deleteAllSleepEntries()
        bodyDao.deleteAllProgressPhotos()
    }

    suspend fun resetAllApplicationData() {
        db.withTransaction {
            clearUserRecordsOnly()
            profileDao.deleteAll()
            nutritionDao.deleteCustomFoodItems()
            workoutDao.deleteCustomExercises()
            workoutDao.deleteCustomCategories()
            bodyDao.deleteAllFitnessGoals()
            settingsDao.upsertSettings(UserSettings())
            SeedData.defaultGoals().forEach { bodyDao.upsertFitnessGoal(it) }
        }
        withContext(Dispatchers.IO) {
            File(appContext.filesDir, "progress_photos").deleteRecursively()
        }
    }
}
