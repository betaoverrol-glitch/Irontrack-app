package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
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
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun observeProfile(): Flow<UserProfile?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getProfileOnce(): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfile)

    @Query("DELETE FROM user_profile")
    suspend fun deleteAll()
}

@Dao
interface UserSettingsDao {
    @Query("SELECT * FROM user_settings WHERE id = 1")
    fun observeSettings(): Flow<UserSettings?>

    @Query("SELECT * FROM user_settings WHERE id = 1")
    suspend fun getSettingsOnce(): UserSettings?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: UserSettings)

    @Query("DELETE FROM user_settings")
    suspend fun deleteAll()
}

@Dao
interface NutritionDao {
    @Query("SELECT * FROM food_items ORDER BY isCustom DESC, category ASC, name ASC")
    fun observeAllFoodItems(): Flow<List<FoodItem>>

    @Query("SELECT COUNT(*) FROM food_items")
    suspend fun getFoodItemCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoodItems(items: List<FoodItem>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFoodItem(item: FoodItem): Long

    @Update
    suspend fun updateFoodItem(item: FoodItem)

    @Delete
    suspend fun deleteFoodItem(item: FoodItem)

    @Query("SELECT * FROM meals WHERE dateKey = :dateKey")
    fun observeMealsForDate(dateKey: String): Flow<List<Meal>>

    @Query("SELECT * FROM meals WHERE dateKey = :dateKey AND mealType = :mealType LIMIT 1")
    suspend fun getMealForDateAndType(dateKey: String, mealType: String): Meal?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeal(meal: Meal): Long

    @Query("SELECT * FROM food_entries WHERE dateKey = :dateKey ORDER BY timestamp DESC")
    fun observeFoodEntriesForDate(dateKey: String): Flow<List<FoodEntry>>

    @Query("SELECT * FROM food_entries ORDER BY dateKey DESC, timestamp DESC")
    fun observeAllFoodEntries(): Flow<List<FoodEntry>>

    @Query("SELECT * FROM food_entries ORDER BY dateKey DESC, timestamp DESC")
    suspend fun getAllFoodEntriesOnce(): List<FoodEntry>

    @Query("SELECT * FROM meals ORDER BY dateKey DESC")
    suspend fun getAllMealsOnce(): List<Meal>

    @Query("SELECT * FROM food_items")
    suspend fun getAllFoodItemsOnce(): List<FoodItem>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFoodEntry(entry: FoodEntry): Long

    @Delete
    suspend fun deleteFoodEntry(entry: FoodEntry)

    @Query("DELETE FROM food_entries")
    suspend fun deleteAllFoodEntries()

    @Query("DELETE FROM meals")
    suspend fun deleteAllMeals()

    @Query("DELETE FROM food_items WHERE isCustom = 1")
    suspend fun deleteCustomFoodItems()

    @Query("DELETE FROM food_items")
    suspend fun deleteAllFoodItems()
}

@Dao
interface WorkoutDao {
    @Query("SELECT * FROM workout_categories ORDER BY isCustom ASC, id ASC")
    fun observeCategories(): Flow<List<WorkoutCategory>>

    @Query("SELECT COUNT(*) FROM workout_categories")
    suspend fun getCategoryCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategories(categories: List<WorkoutCategory>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: WorkoutCategory): Long

    @Query("SELECT * FROM exercises ORDER BY isCustom DESC, category ASC, name ASC")
    fun observeExercises(): Flow<List<Exercise>>

    @Query("SELECT COUNT(*) FROM exercises")
    suspend fun getExerciseCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercises(exercises: List<Exercise>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExercise(exercise: Exercise): Long

    @Delete
    suspend fun deleteExercise(exercise: Exercise)

    @Query("SELECT * FROM workouts ORDER BY startTimeMillis DESC")
    fun observeWorkouts(): Flow<List<Workout>>

    @Query("SELECT * FROM workouts WHERE dateKey = :dateKey ORDER BY startTimeMillis DESC")
    fun observeWorkoutsForDate(dateKey: String): Flow<List<Workout>>

    @Query("SELECT * FROM workouts WHERE isCompleted = 0 ORDER BY startTimeMillis DESC LIMIT 1")
    fun observeActiveWorkout(): Flow<Workout?>

    @Query("SELECT * FROM workouts WHERE id = :workoutId")
    suspend fun getWorkoutById(workoutId: Long): Workout?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWorkout(workout: Workout): Long

    @Delete
    suspend fun deleteWorkout(workout: Workout)

    @Query("SELECT * FROM workout_exercises WHERE workoutId = :workoutId ORDER BY orderIndex ASC")
    fun observeWorkoutExercises(workoutId: Long): Flow<List<WorkoutExercise>>

    @Query("SELECT * FROM workout_exercises WHERE workoutId = :workoutId ORDER BY orderIndex ASC")
    suspend fun getWorkoutExercisesOnce(workoutId: Long): List<WorkoutExercise>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWorkoutExercise(we: WorkoutExercise): Long

    @Delete
    suspend fun deleteWorkoutExercise(we: WorkoutExercise)

    @Query("SELECT * FROM workout_sets WHERE workoutId = :workoutId ORDER BY setNumber ASC, timestamp ASC")
    fun observeSetsForWorkout(workoutId: Long): Flow<List<WorkoutSet>>

    @Query("SELECT * FROM workout_sets ORDER BY timestamp DESC")
    fun observeAllSets(): Flow<List<WorkoutSet>>

    @Query("SELECT * FROM workout_sets WHERE exerciseId = :exerciseId ORDER BY timestamp DESC")
    suspend fun getSetsForExerciseOnce(exerciseId: Long): List<WorkoutSet>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWorkoutSet(set: WorkoutSet): Long

    @Delete
    suspend fun deleteWorkoutSet(set: WorkoutSet)

    @Query("DELETE FROM workout_sets WHERE workoutId = :workoutId")
    suspend fun deleteSetsByWorkout(workoutId: Long)

    @Query("DELETE FROM workout_exercises WHERE workoutId = :workoutId")
    suspend fun deleteExercisesByWorkout(workoutId: Long)

    @Query("SELECT * FROM workouts ORDER BY startTimeMillis DESC")
    suspend fun getAllWorkoutsOnce(): List<Workout>

    @Query("SELECT * FROM workout_exercises")
    suspend fun getAllWorkoutExercisesOnce(): List<WorkoutExercise>

    @Query("SELECT * FROM workout_sets")
    suspend fun getAllWorkoutSetsOnce(): List<WorkoutSet>

    @Query("SELECT * FROM exercises")
    suspend fun getAllExercisesOnce(): List<Exercise>

    @Query("SELECT * FROM workout_categories")
    suspend fun getAllCategoriesOnce(): List<WorkoutCategory>

    @Query("DELETE FROM workout_sets")
    suspend fun deleteAllWorkoutSets()

    @Query("DELETE FROM workout_exercises")
    suspend fun deleteAllWorkoutExercises()

    @Query("DELETE FROM workouts")
    suspend fun deleteAllWorkouts()

    @Query("DELETE FROM exercises WHERE isCustom = 1")
    suspend fun deleteCustomExercises()

    @Query("DELETE FROM workout_categories WHERE isCustom = 1")
    suspend fun deleteCustomCategories()
}

@Dao
interface BodyTrackingDao {
    @Query("SELECT * FROM weight_entries ORDER BY dateKey DESC, timestamp DESC")
    fun observeWeightEntries(): Flow<List<WeightEntry>>

    @Query("SELECT * FROM weight_entries ORDER BY dateKey DESC, timestamp DESC")
    suspend fun getAllWeightEntriesOnce(): List<WeightEntry>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWeightEntry(entry: WeightEntry): Long

    @Delete
    suspend fun deleteWeightEntry(entry: WeightEntry)

    @Query("SELECT * FROM body_measurements ORDER BY dateKey DESC, timestamp DESC")
    fun observeBodyMeasurements(): Flow<List<BodyMeasurement>>

    @Query("SELECT * FROM body_measurements ORDER BY dateKey DESC, timestamp DESC")
    suspend fun getAllBodyMeasurementsOnce(): List<BodyMeasurement>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBodyMeasurement(entry: BodyMeasurement): Long

    @Delete
    suspend fun deleteBodyMeasurement(entry: BodyMeasurement)

    @Query("SELECT * FROM water_entries WHERE dateKey = :dateKey ORDER BY timestamp DESC")
    fun observeWaterForDate(dateKey: String): Flow<List<WaterEntry>>

    @Query("SELECT * FROM water_entries ORDER BY dateKey DESC, timestamp DESC")
    fun observeAllWaterEntries(): Flow<List<WaterEntry>>

    @Query("SELECT * FROM water_entries ORDER BY dateKey DESC, timestamp DESC")
    suspend fun getAllWaterEntriesOnce(): List<WaterEntry>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWaterEntry(entry: WaterEntry): Long

    @Delete
    suspend fun deleteWaterEntry(entry: WaterEntry)

    @Query("SELECT * FROM sleep_entries ORDER BY dateKey DESC, timestamp DESC")
    fun observeSleepEntries(): Flow<List<SleepEntry>>

    @Query("SELECT * FROM sleep_entries ORDER BY dateKey DESC, timestamp DESC")
    suspend fun getAllSleepEntriesOnce(): List<SleepEntry>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSleepEntry(entry: SleepEntry): Long

    @Delete
    suspend fun deleteSleepEntry(entry: SleepEntry)

    @Query("SELECT * FROM progress_photos ORDER BY dateKey DESC, timestamp DESC")
    fun observeProgressPhotos(): Flow<List<ProgressPhoto>>

    @Query("SELECT * FROM progress_photos ORDER BY dateKey DESC, timestamp DESC")
    suspend fun getAllProgressPhotosOnce(): List<ProgressPhoto>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgressPhoto(photo: ProgressPhoto): Long

    @Delete
    suspend fun deleteProgressPhoto(photo: ProgressPhoto)

    @Query("SELECT * FROM fitness_goals ORDER BY id ASC")
    fun observeFitnessGoals(): Flow<List<FitnessGoal>>

    @Query("SELECT * FROM fitness_goals ORDER BY id ASC")
    suspend fun getAllFitnessGoalsOnce(): List<FitnessGoal>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFitnessGoal(goal: FitnessGoal): Long

    @Delete
    suspend fun deleteFitnessGoal(goal: FitnessGoal)

    @Query("DELETE FROM weight_entries")
    suspend fun deleteAllWeightEntries()

    @Query("DELETE FROM body_measurements")
    suspend fun deleteAllBodyMeasurements()

    @Query("DELETE FROM water_entries")
    suspend fun deleteAllWaterEntries()

    @Query("DELETE FROM sleep_entries")
    suspend fun deleteAllSleepEntries()

    @Query("DELETE FROM progress_photos")
    suspend fun deleteAllProgressPhotos()

    @Query("DELETE FROM fitness_goals")
    suspend fun deleteAllFitnessGoals()
}
