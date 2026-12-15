package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.ActivityLevel
import com.example.domain.CalendarSystem
import com.example.domain.ExperienceLevel
import com.example.domain.FitnessGoalType
import com.example.domain.Gender
import com.example.domain.MealType
import com.example.domain.MeasurementUnit
import com.example.domain.PhotoCategory
import com.example.domain.SleepQuality

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val fullName: String = "",
    val gender: String = Gender.MALE.name,
    val age: Int = 25,
    val heightCm: Double = 175.0,
    val currentWeightKg: Double = 70.0,
    val targetWeightKg: Double = 75.0,
    val experienceLevel: String = ExperienceLevel.BEGINNER.name,
    val mainGoal: String = FitnessGoalType.MUSCLE_GAIN.name,
    val workoutsPerWeek: Int = 4,
    val activityLevel: String = ActivityLevel.MODERATELY_ACTIVE.name,
    val preferredWorkoutMinutes: Int = 60,
    val preferredUnit: String = MeasurementUnit.METRIC.name,
    val customSurplusKcal: Int = 225,
    val customDeficitKcal: Int = 400,
    val dailyCalorieTargetOverride: Int? = null,
    val dailyProteinTargetOverride: Int? = null,
    val dailyCarbsTargetOverride: Int? = null,
    val dailyFatTargetOverride: Int? = null,
    val dailyWaterTargetMlOverride: Int? = null,
    val targetWeeklyGainKg: Double = 0.25,
    val sleepTargetHours: Double = 8.0,
    val onboardingCompleted: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "food_items")
data class FoodItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String, // Ethiopian, Affordable, General, Custom
    val servingSizeGrams: Double = 100.0,
    val servingLabel: String = "100 g",
    val caloriesPerServing: Double,
    val proteinPerServing: Double,
    val carbsPerServing: Double,
    val fatPerServing: Double,
    val isCustom: Boolean = false,
    val isReferenceEstimate: Boolean = true,
    val imagePath: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "meals")
data class Meal(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateKey: String,
    val mealType: String = MealType.BREAKFAST.name,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "food_entries")
data class FoodEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mealId: Long = 0,
    val foodItemId: Long? = null,
    val dateKey: String,
    val mealType: String = MealType.BREAKFAST.name,
    val foodName: String,
    val servingSizeGrams: Double,
    val quantityAmount: Double, // grams if unit-based or servings multiplier
    val isServingBased: Boolean = false,
    val calories: Int,
    val proteinGrams: Double,
    val carbsGrams: Double,
    val fatGrams: Double,
    val imagePath: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "workout_categories")
data class WorkoutCategory(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val isCustom: Boolean = false
)

@Entity(tableName = "exercises")
data class Exercise(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String,
    val targetMuscle: String,
    val equipment: String,
    val instructions: String,
    val defaultSets: Int = 3,
    val defaultReps: Int = 10,
    val defaultWeightKg: Double = 20.0,
    val defaultRestSeconds: Int = 90,
    val isCustom: Boolean = false,
    val imagePath: String? = null
)

@Entity(tableName = "workouts")
data class Workout(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val dateKey: String,
    val startTimeMillis: Long,
    val endTimeMillis: Long? = null,
    val durationSeconds: Int = 0,
    val totalSets: Int = 0,
    val totalVolumeKg: Double = 0.0,
    val isCompleted: Boolean = false,
    val notes: String = ""
)

@Entity(tableName = "workout_exercises")
data class WorkoutExercise(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val workoutId: Long,
    val exerciseId: Long,
    val exerciseName: String,
    val category: String,
    val targetSets: Int,
    val targetReps: Int,
    val targetWeightKg: Double,
    val restSeconds: Int,
    val orderIndex: Int = 0
)

@Entity(tableName = "workout_sets")
data class WorkoutSet(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val workoutId: Long,
    val workoutExerciseId: Long,
    val exerciseId: Long,
    val exerciseName: String,
    val setNumber: Int,
    val reps: Int,
    val weightKg: Double,
    val isCompleted: Boolean = true,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "body_measurements")
data class BodyMeasurement(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateKey: String,
    val bodyWeightKg: Double? = null,
    val chestCm: Double? = null,
    val waistCm: Double? = null,
    val shouldersCm: Double? = null,
    val leftBicepsCm: Double? = null,
    val rightBicepsCm: Double? = null,
    val leftForearmCm: Double? = null,
    val rightForearmCm: Double? = null,
    val thighsCm: Double? = null,
    val neckCm: Double? = null,
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "weight_entries")
data class WeightEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateKey: String,
    val weightKg: Double,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "water_entries")
data class WaterEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateKey: String,
    val amountMl: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "sleep_entries")
data class SleepEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateKey: String,
    val sleepTimeLabel: String, // e.g., "22:30"
    val wakeTimeLabel: String,  // e.g., "06:30"
    val durationHours: Double,
    val quality: String = SleepQuality.GOOD.name,
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "fitness_goals")
data class FitnessGoal(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val goalKey: String, // TARGET_WEIGHT, DAILY_CALORIES, DAILY_PROTEIN, DAILY_WATER, WEEKLY_WORKOUTS, SLEEP_DURATION, EXERCISE_STRENGTH
    val title: String,
    val targetValue: Double,
    val unit: String,
    val exerciseName: String? = null,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "progress_photos")
data class ProgressPhoto(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateKey: String,
    val category: String = PhotoCategory.FRONT.name,
    val localFilePath: String,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_settings")
data class UserSettings(
    @PrimaryKey val id: Int = 1,
    val darkTheme: Boolean = true,
    val calendarSystem: String = CalendarSystem.ETHIOPIAN.name,
    val measurementUnit: String = MeasurementUnit.METRIC.name,
    val workoutReminderEnabled: Boolean = false,
    val workoutReminderHour: Int = 17,
    val workoutReminderMinute: Int = 30,
    val mealReminderEnabled: Boolean = false,
    val mealReminderHour: Int = 12,
    val mealReminderMinute: Int = 30,
    val waterReminderEnabled: Boolean = false,
    val waterReminderHour: Int = 14,
    val waterReminderMinute: Int = 0,
    val weightReminderEnabled: Boolean = false,
    val weightReminderHour: Int = 7,
    val weightReminderMinute: Int = 30,
    val sleepReminderEnabled: Boolean = false,
    val sleepReminderHour: Int = 22,
    val sleepReminderMinute: Int = 0,
    val demoModeEnabled: Boolean = false
)
