package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.IronTrackApp
import com.example.data.local.entity.BodyMeasurement
import com.example.data.local.entity.Exercise
import com.example.data.local.entity.FitnessGoal
import com.example.data.local.entity.FoodEntry
import com.example.data.local.entity.FoodItem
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
import com.example.domain.ActivityLevel
import com.example.domain.CalendarSystem
import com.example.domain.EthiopianCalendarConverter
import com.example.domain.ExerciseOverloadComparison
import com.example.domain.FitnessCalculator
import com.example.domain.FitnessGoalType
import com.example.domain.FitnessInsight
import com.example.domain.Gender
import com.example.domain.InsightsEngine
import com.example.domain.MeasurementUnit
import com.example.domain.MetabolicTargets
import com.example.domain.MuscleGainPace
import com.example.domain.PhotoCategory
import com.example.domain.TimeRangeFilter
import com.example.notifications.ReminderScheduler
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

data class NutritionState(
    val foodItems: List<FoodItem> = emptyList(),
    val allEntries: List<FoodEntry> = emptyList(),
    val selectedDateEntries: List<FoodEntry> = emptyList(),
    val selectedCalories: Int = 0,
    val selectedProtein: Double = 0.0,
    val selectedCarbs: Double = 0.0,
    val selectedFat: Double = 0.0,
    val weeklyCalorieAvg: Int = 0,
    val proteinConsistencyPct: Int = 0
)

data class WorkoutState(
    val categories: List<WorkoutCategory> = emptyList(),
    val exercises: List<Exercise> = emptyList(),
    val workouts: List<Workout> = emptyList(),
    val allSets: List<WorkoutSet> = emptyList(),
    val activeWorkout: Workout? = null,
    val activeExercises: List<WorkoutExercise> = emptyList(),
    val activeSets: List<WorkoutSet> = emptyList(),
    val personalRecords: Map<String, WorkoutSet> = emptyMap(),
    val activeOverloadMap: Map<String, ExerciseOverloadComparison> = emptyMap(),
    val completedThisWeek: Int = 0,
    val totalTrainingMinutes: Int = 0,
    val totalCompletedSets: Int = 0
)

data class BodyState(
    val weightEntries: List<WeightEntry> = emptyList(),
    val measurements: List<BodyMeasurement> = emptyList(),
    val allWaterEntries: List<WaterEntry> = emptyList(),
    val selectedDateWaterMl: Int = 0,
    val sleepEntries: List<SleepEntry> = emptyList(),
    val photos: List<ProgressPhoto> = emptyList(),
    val goals: List<FitnessGoal> = emptyList(),
    val weeklyWeightAvgKg: Double? = null,
    val previousWeeklyWeightAvgKg: Double? = null,
    val monthlyWeightAvgKg: Double? = null,
    val muscleGainPace: MuscleGainPace = MuscleGainPace.INSUFFICIENT_DATA,
    val weeklySleepAvgHrs: Double? = null,
    val sleepConsistencyPct: Int = 0
)

data class IronTrackUiState(
    val isLoaded: Boolean = false,
    val profile: UserProfile? = null,
    val settings: UserSettings = UserSettings(),
    val targets: MetabolicTargets? = null,
    val selectedDateKey: String = EthiopianCalendarConverter.todayKey(),
    val todayKey: String = EthiopianCalendarConverter.todayKey(),
    val timeRange: TimeRangeFilter = TimeRangeFilter.DAYS_30,
    val nutrition: NutritionState = NutritionState(),
    val workout: WorkoutState = WorkoutState(),
    val body: BodyState = BodyState(),
    val insights: List<FitnessInsight> = emptyList(),
    val calendarSystem: CalendarSystem = CalendarSystem.ETHIOPIAN,
    val unitSystem: MeasurementUnit = MeasurementUnit.METRIC
)

sealed class UiEvent {
    data class Message(val text: String) : UiEvent()
    data class ShareFile(val file: File, val mimeType: String, val title: String) : UiEvent()
}

@OptIn(ExperimentalCoroutinesApi::class)
class IronTrackViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = (application as IronTrackApp).repository

    private val _selectedDateKey = MutableStateFlow(EthiopianCalendarConverter.todayKey())
    private val _timeRange = MutableStateFlow(TimeRangeFilter.DAYS_30)

    private val _restRemainingSeconds = MutableStateFlow(0)
    val restRemainingSeconds: StateFlow<Int> = _restRemainingSeconds.asStateFlow()

    private val _restTotalSeconds = MutableStateFlow(90)
    val restTotalSeconds: StateFlow<Int> = _restTotalSeconds.asStateFlow()

    private val _isRestRunning = MutableStateFlow(false)
    val isRestRunning: StateFlow<Boolean> = _isRestRunning.asStateFlow()

    private val _workoutElapsedSeconds = MutableStateFlow(0)
    val workoutElapsedSeconds: StateFlow<Int> = _workoutElapsedSeconds.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>()
    val events = _events.asSharedFlow()

    private var restTimerJob: Job? = null
    private var elapsedTimerJob: Job? = null

    private val activeExercisesFlow = repo.activeWorkoutFlow.flatMapLatest { w ->
        if (w == null) flowOf(emptyList()) else repo.observeWorkoutExercises(w.id)
    }

    private val activeSetsFlow = repo.activeWorkoutFlow.flatMapLatest { w ->
        if (w == null) flowOf(emptyList()) else repo.observeSetsForWorkout(w.id)
    }

    private val nutritionStateFlow = combine(
        repo.foodItemsFlow,
        repo.allFoodEntriesFlow,
        _selectedDateKey,
        repo.profileFlow
    ) { items, allEntries, selectedDate, profile ->
        val today = EthiopianCalendarConverter.todayKey()
        val selectedEntries = allEntries.filter { it.dateKey == selectedDate }
        val last7 = (0..6).map { EthiopianCalendarConverter.dateKeyDaysAgo(it, today) }.toSet()
        val weekGrouped = allEntries.filter { it.dateKey in last7 }.groupBy { it.dateKey }
        val weekCalAvg = if (weekGrouped.isEmpty()) 0 else {
            weekGrouped.values.map { day -> day.sumOf { it.calories } }.average().toInt()
        }
        val targets = profile?.let { computeTargets(it) }
        val protTarget = profile?.dailyProteinTargetOverride ?: targets?.proteinGrams ?: 120
        val protHitDays = weekGrouped.values.count { day -> day.sumOf { it.proteinGrams } >= protTarget * 0.85 }
        val protConsistency = if (weekGrouped.isEmpty()) 0 else ((protHitDays.toDouble() / weekGrouped.size) * 100).toInt()

        NutritionState(
            foodItems = items,
            allEntries = allEntries,
            selectedDateEntries = selectedEntries,
            selectedCalories = selectedEntries.sumOf { it.calories },
            selectedProtein = selectedEntries.sumOf { it.proteinGrams },
            selectedCarbs = selectedEntries.sumOf { it.carbsGrams },
            selectedFat = selectedEntries.sumOf { it.fatGrams },
            weeklyCalorieAvg = weekCalAvg,
            proteinConsistencyPct = protConsistency
        )
    }

    private val workoutRawFlow = combine(
        repo.workoutCategoriesFlow,
        repo.exercisesFlow,
        repo.workoutsFlow,
        repo.allWorkoutSetsFlow
    ) { categories, exercises, workouts, allSets ->
        Quad(categories, exercises, workouts, allSets)
    }

    private val workoutStateFlow = combine(
        workoutRawFlow,
        repo.activeWorkoutFlow,
        activeExercisesFlow,
        activeSetsFlow
    ) { raw, activeWorkout, activeExercises, activeSets ->
        val (categories, exercises, workouts, allSets) = raw
        val today = EthiopianCalendarConverter.todayKey()
        val last7 = (0..6).map { EthiopianCalendarConverter.dateKeyDaysAgo(it, today) }.toSet()
        val completed = workouts.filter { it.isCompleted }
        val completedWeek = completed.count { it.dateKey in last7 }
        val totalMinutes = completed.sumOf { it.durationSeconds } / 60
        val totalSets = completed.sumOf { it.totalSets }

        val prs = allSets.filter { it.isCompleted }
            .groupBy { it.exerciseName }
            .mapValues { (_, list) -> list.maxBy { it.weightKg * it.reps } }

        val overloadMap = if (activeWorkout != null) {
            val byExName = activeSets.groupBy { it.exerciseName }
            activeExercises.mapNotNull { we ->
                val curSets = byExName[we.exerciseName] ?: emptyList()
                val hist = allSets.filter { it.exerciseName == we.exerciseName }
                val comp = InsightsEngine.compareExercisePerformance(
                    exerciseName = we.exerciseName,
                    currentSets = curSets,
                    historicalSets = hist,
                    currentWorkoutId = activeWorkout.id
                )
                comp?.let { we.exerciseName to it }
            }.toMap()
        } else {
            emptyMap()
        }

        WorkoutState(
            categories = categories,
            exercises = exercises,
            workouts = workouts,
            allSets = allSets,
            activeWorkout = activeWorkout,
            activeExercises = activeExercises,
            activeSets = activeSets,
            personalRecords = prs,
            activeOverloadMap = overloadMap,
            completedThisWeek = completedWeek,
            totalTrainingMinutes = totalMinutes,
            totalCompletedSets = totalSets
        )
    }

    private val bodyPrimaryFlow = combine(
        repo.weightEntriesFlow,
        repo.bodyMeasurementsFlow,
        repo.allWaterEntriesFlow,
        repo.sleepEntriesFlow,
        _selectedDateKey
    ) { weights, measurements, waters, sleeps, selectedDate ->
        BodyPrimary(weights, measurements, waters, sleeps, selectedDate)
    }

    private val bodyStateFlow = combine(
        bodyPrimaryFlow,
        repo.progressPhotosFlow,
        repo.fitnessGoalsFlow,
        repo.profileFlow
    ) { primary, photos, goals, profile ->
        val today = EthiopianCalendarConverter.todayKey()
        val last7 = (0..6).map { EthiopianCalendarConverter.dateKeyDaysAgo(it, today) }.toSet()
        val prev7 = (7..13).map { EthiopianCalendarConverter.dateKeyDaysAgo(it, today) }.toSet()
        val last30 = (0..29).map { EthiopianCalendarConverter.dateKeyDaysAgo(it, today) }.toSet()

        val w7 = primary.weights.filter { it.dateKey in last7 }.map { it.weightKg }
        val wPrev7 = primary.weights.filter { it.dateKey in prev7 }.map { it.weightKg }
        val w30 = primary.weights.filter { it.dateKey in last30 }.map { it.weightKg }

        val avg7 = w7.takeIf { it.isNotEmpty() }?.average()
        val avgPrev7 = wPrev7.takeIf { it.isNotEmpty() }?.average()
        val avg30 = w30.takeIf { it.isNotEmpty() }?.average()
        val weeklyChange = if (avg7 != null && avgPrev7 != null) avg7 - avgPrev7 else null
        val pace = FitnessCalculator.evaluateMuscleGainPace(
            weeklyChangeKg = weeklyChange,
            targetWeeklyGainKg = profile?.targetWeeklyGainKg ?: 0.25
        )

        val recentSleeps = primary.sleeps.filter { it.dateKey in last7 }
        val sleepAvg = recentSleeps.takeIf { it.isNotEmpty() }?.map { it.durationHours }?.average()
        val sleepTarget = profile?.sleepTargetHours ?: 8.0
        val consistentNights = recentSleeps.count { it.durationHours >= (sleepTarget - 1.0).coerceAtLeast(6.5) }
        val sleepConsistency = if (recentSleeps.isEmpty()) 0 else ((consistentNights.toDouble() / recentSleeps.size) * 100).toInt()

        BodyState(
            weightEntries = primary.weights,
            measurements = primary.measurements,
            allWaterEntries = primary.waters,
            selectedDateWaterMl = primary.waters.filter { it.dateKey == primary.selectedDate }.sumOf { it.amountMl },
            sleepEntries = primary.sleeps,
            photos = photos,
            goals = goals,
            weeklyWeightAvgKg = avg7,
            previousWeeklyWeightAvgKg = avgPrev7,
            monthlyWeightAvgKg = avg30,
            muscleGainPace = pace,
            weeklySleepAvgHrs = sleepAvg,
            sleepConsistencyPct = sleepConsistency
        )
    }

    val uiState: StateFlow<IronTrackUiState> = combine(
        repo.profileFlow,
        repo.settingsFlow,
        _selectedDateKey,
        _timeRange,
        combine(nutritionStateFlow, workoutStateFlow, bodyStateFlow) { n, w, b -> Triple(n, w, b) }
    ) { profile, settings, selectedDate, timeRange, triple ->
        val (nutrition, workout, body) = triple
        val targets = profile?.let { computeTargets(it) }
        val today = EthiopianCalendarConverter.todayKey()
        val calSys = runCatching { CalendarSystem.valueOf(settings.calendarSystem) }.getOrDefault(CalendarSystem.ETHIOPIAN)
        val unitSys = runCatching { MeasurementUnit.valueOf(settings.measurementUnit) }.getOrDefault(MeasurementUnit.METRIC)

        val insights = InsightsEngine.generateInsights(
            profile = profile,
            targets = targets,
            foodEntries = nutrition.allEntries,
            workouts = workout.workouts,
            workoutSets = workout.allSets,
            weightEntries = body.weightEntries,
            sleepEntries = body.sleepEntries,
            waterEntries = body.allWaterEntries,
            todayKey = today
        )

        IronTrackUiState(
            isLoaded = true,
            profile = profile,
            settings = settings,
            targets = targets,
            selectedDateKey = selectedDate,
            todayKey = today,
            timeRange = timeRange,
            nutrition = nutrition,
            workout = workout,
            body = body,
            insights = insights,
            calendarSystem = calSys,
            unitSystem = unitSys
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = IronTrackUiState(isLoaded = false)
    )

    init {
        viewModelScope.launch {
            repo.ensureSeeded()
        }
        viewModelScope.launch {
            repo.activeWorkoutFlow.collect { active ->
                elapsedTimerJob?.cancel()
                if (active != null) {
                    elapsedTimerJob = launch {
                        while (true) {
                            val secs = ((System.currentTimeMillis() - active.startTimeMillis) / 1000L).toInt().coerceAtLeast(0)
                            _workoutElapsedSeconds.value = secs
                            delay(1000)
                        }
                    }
                } else {
                    _workoutElapsedSeconds.value = 0
                }
            }
        }
    }

    private fun computeTargets(profile: UserProfile): MetabolicTargets {
        val gender = runCatching { Gender.valueOf(profile.gender) }.getOrDefault(Gender.MALE)
        val activity = runCatching { ActivityLevel.valueOf(profile.activityLevel) }.getOrDefault(ActivityLevel.MODERATELY_ACTIVE)
        val goal = runCatching { FitnessGoalType.valueOf(profile.mainGoal) }.getOrDefault(FitnessGoalType.MUSCLE_GAIN)
        val base = FitnessCalculator.calculateAllTargets(
            weightKg = profile.currentWeightKg,
            heightCm = profile.heightCm,
            age = profile.age,
            gender = gender,
            activityLevel = activity,
            goalType = goal,
            customSurplusKcal = profile.customSurplusKcal,
            customDeficitKcal = profile.customDeficitKcal
        )
        return base.copy(
            dailyCalorieTarget = profile.dailyCalorieTargetOverride ?: base.dailyCalorieTarget,
            proteinGrams = profile.dailyProteinTargetOverride ?: base.proteinGrams,
            carbsGrams = profile.dailyCarbsTargetOverride ?: base.carbsGrams,
            fatGrams = profile.dailyFatTargetOverride ?: base.fatGrams,
            recommendedWaterMl = profile.dailyWaterTargetMlOverride ?: base.recommendedWaterMl
        )
    }

    fun selectDate(dateKey: String) {
        _selectedDateKey.value = dateKey
    }

    fun setTimeRange(filter: TimeRangeFilter) {
        _timeRange.value = filter
    }

    fun saveProfile(profile: UserProfile, syncWeight: Boolean = false) {
        viewModelScope.launch {
            repo.saveProfile(profile, syncWeightEntry = syncWeight)
            val currentSettings = uiState.value.settings
            if (currentSettings.measurementUnit != profile.preferredUnit) {
                repo.saveSettings(currentSettings.copy(measurementUnit = profile.preferredUnit))
            }
        }
    }

    fun updateSettings(newSettings: UserSettings) {
        viewModelScope.launch {
            repo.saveSettings(newSettings)
            ReminderScheduler.syncReminders(getApplication(), newSettings)
        }
    }

    // Nutrition actions
    fun addFoodEntry(
        foodItem: FoodItem?,
        customName: String,
        mealType: String,
        quantityAmount: Double,
        servingSizeGrams: Double,
        calories: Int,
        protein: Double,
        carbs: Double,
        fat: Double,
        dateKey: String = _selectedDateKey.value
    ) {
        viewModelScope.launch {
            repo.logFoodEntry(
                FoodEntry(
                    foodItemId = foodItem?.id,
                    dateKey = dateKey,
                    mealType = mealType,
                    foodName = customName.ifBlank { foodItem?.name ?: "Quick Entry" },
                    servingSizeGrams = servingSizeGrams,
                    quantityAmount = quantityAmount,
                    calories = calories,
                    proteinGrams = protein,
                    carbsGrams = carbs,
                    fatGrams = fat,
                    imagePath = foodItem?.imagePath
                )
            )
            _events.emit(UiEvent.Message("Meal entry saved"))
        }
    }

    fun saveFoodItem(item: FoodItem, photoUri: Uri? = null) {
        viewModelScope.launch {
            val savedPath = if (photoUri != null) repo.saveCustomImageFromUri(photoUri, "food_images") else item.imagePath
            repo.upsertFoodItem(item.copy(imagePath = savedPath))
            _events.emit(UiEvent.Message("${item.name} saved to food database"))
        }
    }

    fun deleteFoodEntry(entry: FoodEntry) {
        viewModelScope.launch {
            repo.deleteFoodEntry(entry)
        }
    }

    // Workout actions
    fun addWorkoutCategory(name: String) {
        viewModelScope.launch {
            repo.addWorkoutCategory(name)
        }
    }

    fun saveExercise(exercise: Exercise, photoUri: Uri? = null) {
        viewModelScope.launch {
            val savedPath = if (photoUri != null) repo.saveCustomImageFromUri(photoUri, "workout_images") else exercise.imagePath
            repo.upsertExercise(exercise.copy(imagePath = savedPath))
            _events.emit(UiEvent.Message("${exercise.name} saved"))
        }
    }

    fun startWorkout(title: String, selectedExercises: List<Exercise>) {
        viewModelScope.launch {
            repo.startWorkout(title, _selectedDateKey.value, selectedExercises)
        }
    }

    fun addExerciseToActiveWorkout(exercise: Exercise, sets: Int, reps: Int, weightKg: Double) {
        val active = uiState.value.workout.activeWorkout ?: return
        viewModelScope.launch {
            repo.addExerciseToWorkout(active.id, exercise, sets, reps, weightKg)
        }
    }

    fun updateWorkoutExercise(we: WorkoutExercise) {
        viewModelScope.launch {
            repo.updateWorkoutExerciseTargets(we)
        }
    }

    fun removeWorkoutExercise(we: WorkoutExercise) {
        viewModelScope.launch {
            repo.removeExerciseFromWorkout(we)
        }
    }

    fun logCompletedSet(
        workoutExercise: WorkoutExercise,
        setNumber: Int,
        reps: Int,
        weightKg: Double
    ) {
        val active = uiState.value.workout.activeWorkout ?: return
        viewModelScope.launch {
            repo.logWorkoutSet(
                WorkoutSet(
                    workoutId = active.id,
                    workoutExerciseId = workoutExercise.id,
                    exerciseId = workoutExercise.exerciseId,
                    exerciseName = workoutExercise.exerciseName,
                    setNumber = setNumber,
                    reps = reps,
                    weightKg = weightKg,
                    isCompleted = true
                )
            )
            startRestTimer(workoutExercise.restSeconds)
        }
    }

    fun deleteWorkoutSet(set: WorkoutSet) {
        viewModelScope.launch {
            repo.deleteWorkoutSet(set)
        }
    }

    fun finishActiveWorkout(notes: String = "") {
        val active = uiState.value.workout.activeWorkout ?: return
        val duration = _workoutElapsedSeconds.value
        viewModelScope.launch {
            repo.finishWorkout(active.id, duration, notes)
            skipRestTimer()
            _events.emit(UiEvent.Message("Workout saved to history"))
        }
    }

    fun deleteWorkout(workout: Workout) {
        viewModelScope.launch {
            repo.deleteWorkout(workout)
        }
    }

    // Rest timer
    fun startRestTimer(seconds: Int) {
        val safe = seconds.coerceAtLeast(15)
        _restTotalSeconds.value = safe
        _restRemainingSeconds.value = safe
        _isRestRunning.value = true
        launchRestLoop()
    }

    fun toggleRestTimer() {
        if (_restRemainingSeconds.value <= 0) return
        _isRestRunning.value = !_isRestRunning.value
        if (_isRestRunning.value) {
            launchRestLoop()
        } else {
            restTimerJob?.cancel()
        }
    }

    fun adjustRestTimer(deltaSeconds: Int) {
        val updated = (_restRemainingSeconds.value + deltaSeconds).coerceAtLeast(0)
        _restRemainingSeconds.value = updated
        if (updated > _restTotalSeconds.value) _restTotalSeconds.value = updated
        if (updated == 0) {
            _isRestRunning.value = false
            restTimerJob?.cancel()
        }
    }

    fun skipRestTimer() {
        restTimerJob?.cancel()
        _isRestRunning.value = false
        _restRemainingSeconds.value = 0
    }

    private fun launchRestLoop() {
        restTimerJob?.cancel()
        restTimerJob = viewModelScope.launch {
            while (_isRestRunning.value && _restRemainingSeconds.value > 0) {
                delay(1000)
                if (_isRestRunning.value && _restRemainingSeconds.value > 0) {
                    _restRemainingSeconds.value -= 1
                }
            }
            if (_restRemainingSeconds.value == 0) {
                _isRestRunning.value = false
            }
        }
    }

    // Weight, Body Measurements, Water, Sleep, Goals, Photos
    fun logWeight(weightKg: Double, note: String = "", dateKey: String = _selectedDateKey.value) {
        viewModelScope.launch {
            repo.saveWeightEntry(dateKey, weightKg, note)
            _events.emit(UiEvent.Message("Weight logged"))
        }
    }

    fun updateWeightEntry(entry: WeightEntry) {
        viewModelScope.launch { repo.updateWeightEntry(entry) }
    }

    fun deleteWeightEntry(entry: WeightEntry) {
        viewModelScope.launch { repo.deleteWeightEntry(entry) }
    }

    fun saveBodyMeasurement(entry: BodyMeasurement) {
        viewModelScope.launch {
            repo.saveBodyMeasurement(entry)
            _events.emit(UiEvent.Message("Body measurements saved"))
        }
    }

    fun deleteBodyMeasurement(entry: BodyMeasurement) {
        viewModelScope.launch { repo.deleteBodyMeasurement(entry) }
    }

    fun addWater(amountMl: Int, dateKey: String = _selectedDateKey.value) {
        viewModelScope.launch {
            repo.addWaterEntry(dateKey, amountMl)
        }
    }

    fun deleteWaterEntry(entry: WaterEntry) {
        viewModelScope.launch { repo.deleteWaterEntry(entry) }
    }

    fun saveSleep(entry: SleepEntry) {
        viewModelScope.launch {
            repo.saveSleepEntry(entry)
            _events.emit(UiEvent.Message("Sleep record saved"))
        }
    }

    fun deleteSleepEntry(entry: SleepEntry) {
        viewModelScope.launch { repo.deleteSleepEntry(entry) }
    }

    fun saveGoal(goal: FitnessGoal) {
        viewModelScope.launch {
            repo.saveFitnessGoal(goal)
            _events.emit(UiEvent.Message("Goal updated"))
        }
    }

    fun saveProgressPhoto(uri: Uri, category: PhotoCategory, note: String, dateKey: String = _selectedDateKey.value) {
        viewModelScope.launch {
            val saved = repo.saveProgressPhotoFromUri(uri, dateKey, category, note)
            if (saved != null) {
                _events.emit(UiEvent.Message("Progress photo saved privately on device"))
            } else {
                _events.emit(UiEvent.Message("Could not read selected image"))
            }
        }
    }

    fun deleteProgressPhoto(photo: ProgressPhoto) {
        viewModelScope.launch { repo.deleteProgressPhoto(photo) }
    }

    // Export, Backup, Restore, Demo Mode, Reset
    fun exportCsv() {
        viewModelScope.launch {
            val file = repo.exportHistoryCsv()
            _events.emit(UiEvent.ShareFile(file, "text/csv", "Export IronTrack History (CSV)"))
        }
    }

    fun backupLocally() {
        viewModelScope.launch {
            val file = repo.createLocalBackupJson()
            _events.emit(UiEvent.Message("Local backup saved: ${file.name}"))
        }
    }

    fun exportBackupJson() {
        viewModelScope.launch {
            val file = repo.createLocalBackupJson()
            _events.emit(UiEvent.ShareFile(file, "application/json", "Export IronTrack Backup (JSON)"))
        }
    }

    fun restoreLatestLocalBackup() {
        viewModelScope.launch {
            val file = repo.getLatestLocalBackupFile()
            if (file == null) {
                _events.emit(UiEvent.Message("No local backup file found yet. Create a backup first."))
                return@launch
            }
            val ok = repo.restoreFromBackupJson(file.readText())
            _events.emit(UiEvent.Message(if (ok) "Backup restored successfully" else "Backup restore failed"))
        }
    }

    fun restoreBackupFromUri(uri: Uri) {
        viewModelScope.launch {
            val text = getApplication<Application>().contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            if (text.isNullOrBlank()) {
                _events.emit(UiEvent.Message("Selected backup file is empty"))
                return@launch
            }
            val ok = repo.restoreFromBackupJson(text)
            _events.emit(UiEvent.Message(if (ok) "Backup restored from file" else "Invalid backup file"))
        }
    }

    fun toggleDemoMode(enabled: Boolean) {
        viewModelScope.launch {
            repo.enableDemoData(enabled)
            _events.emit(UiEvent.Message(if (enabled) "Optional demo data loaded" else "Demo mode flag turned off"))
        }
    }

    fun resetAllData() {
        viewModelScope.launch {
            repo.resetAllApplicationData()
            _events.emit(UiEvent.Message("All application data has been reset"))
        }
    }

    private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)
    private data class BodyPrimary(
        val weights: List<WeightEntry>,
        val measurements: List<BodyMeasurement>,
        val waters: List<WaterEntry>,
        val sleeps: List<SleepEntry>,
        val selectedDate: String
    )
}
