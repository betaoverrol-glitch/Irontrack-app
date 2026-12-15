package com.example

import com.example.data.local.entity.FoodEntry
import com.example.data.local.entity.SleepEntry
import com.example.data.local.entity.UserProfile
import com.example.data.local.entity.WeightEntry
import com.example.data.local.entity.Workout
import com.example.data.local.entity.WorkoutSet
import com.example.domain.ActivityLevel
import com.example.domain.EthiopianCalendarConverter
import com.example.domain.EthiopianDate
import com.example.domain.FitnessCalculator
import com.example.domain.FitnessGoalType
import com.example.domain.Gender
import com.example.domain.GregorianDate
import com.example.domain.InsightsEngine
import com.example.domain.MuscleGainPace
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IronTrackLogicTest {

    @Test
    fun `bmi calculation and category are accurate`() {
        val result = FitnessCalculator.calculateBmi(weightKg = 70.0, heightCm = 175.0)
        assertEquals(22.9, result.bmi, 0.1)
        assertEquals("Healthy Range", result.category)
    }

    @Test
    fun `mifflin st jeor bmr and tdee calculations match specification`() {
        val maleBmr = FitnessCalculator.calculateBmr(weightKg = 75.0, heightCm = 180.0, age = 25, gender = Gender.MALE)
        // (10*75) + (6.25*180) - (5*25) + 5 = 750 + 1125 - 125 + 5 = 1755
        assertEquals(1755, maleBmr)

        val femaleBmr = FitnessCalculator.calculateBmr(weightKg = 60.0, heightCm = 165.0, age = 28, gender = Gender.FEMALE)
        // (10*60) + (6.25*165) - (5*28) - 161 = 600 + 1031.25 - 140 - 161 = 1330.25 -> 1330
        assertEquals(1330, femaleBmr)

        val tdee = FitnessCalculator.calculateTdee(maleBmr, ActivityLevel.MODERATELY_ACTIVE)
        assertEquals(2720, tdee)
    }

    @Test
    fun `goal calories apply surplus for muscle gain and safe floor for fat loss`() {
        val gainTargets = FitnessCalculator.calculateAllTargets(
            weightKg = 70.0,
            heightCm = 175.0,
            age = 24,
            gender = Gender.MALE,
            activityLevel = ActivityLevel.MODERATELY_ACTIVE,
            goalType = FitnessGoalType.MUSCLE_GAIN,
            customSurplusKcal = 250
        )
        assertEquals(gainTargets.tdeeEstimate + 250, gainTargets.dailyCalorieTarget)

        val smallFemaleCut = FitnessCalculator.calculateAllTargets(
            weightKg = 46.0,
            heightCm = 155.0,
            age = 35,
            gender = Gender.FEMALE,
            activityLevel = ActivityLevel.SEDENTARY,
            goalType = FitnessGoalType.FAT_LOSS,
            customDeficitKcal = 500
        )
        assertTrue(smallFemaleCut.dailyCalorieTarget >= 1200)
    }

    @Test
    fun `ethiopian calendar conversion round trips accurately including pagume`() {
        // 2024-09-11 == Meskerem 1, 2017 E.C.
        val meskerem1 = EthiopianCalendarConverter.gregorianToEthiopian(GregorianDate(2024, 9, 11))
        assertEquals(EthiopianDate(2017, 1, 1), meskerem1)
        assertEquals(GregorianDate(2024, 9, 11), EthiopianCalendarConverter.ethiopianToGregorian(meskerem1))

        // 2023-09-11 == Pagume 6, 2015 E.C. (Ethiopian leap year)
        val pagume6 = EthiopianCalendarConverter.gregorianToEthiopian(GregorianDate(2023, 9, 11))
        assertEquals(EthiopianDate(2015, 13, 6), pagume6)
        assertEquals(GregorianDate(2023, 9, 11), EthiopianCalendarConverter.ethiopianToGregorian(pagume6))
    }

    @Test
    fun `muscle gain pace evaluates weekly averages properly`() {
        assertEquals(MuscleGainPace.ON_TARGET, FitnessCalculator.evaluateMuscleGainPace(0.25, 0.25))
        assertEquals(MuscleGainPace.TOO_SLOW, FitnessCalculator.evaluateMuscleGainPace(0.05, 0.25))
        assertEquals(MuscleGainPace.TOO_FAST, FitnessCalculator.evaluateMuscleGainPace(0.75, 0.25))
        assertEquals(MuscleGainPace.INSUFFICIENT_DATA, FitnessCalculator.evaluateMuscleGainPace(null, 0.25))
    }

    @Test
    fun `insights engine detects overload and low protein from real records`() {
        val today = "2026-12-14"
        val lastWeekDay = EthiopianCalendarConverter.dateKeyDaysAgo(9, today)
        val profile = UserProfile(fullName = "Test", currentWeightKg = 75.0, workoutsPerWeek = 3)
        val targets = FitnessCalculator.calculateAllTargets(75.0, 178.0, 25, Gender.MALE, ActivityLevel.MODERATELY_ACTIVE, FitnessGoalType.MUSCLE_GAIN)

        val foods = listOf(
            FoodEntry(dateKey = today, foodName = "Injera", servingSizeGrams = 100.0, quantityAmount = 200.0, calories = 1200, proteinGrams = 40.0, carbsGrams = 200.0, fatGrams = 20.0)
        )
        val workouts = listOf(
            Workout(id = 1, title = "Push", dateKey = lastWeekDay, startTimeMillis = 1000L, isCompleted = true),
            Workout(id = 2, title = "Push", dateKey = today, startTimeMillis = 2000L, isCompleted = true)
        )
        val sets = listOf(
            WorkoutSet(workoutId = 1, workoutExerciseId = 1, exerciseId = 1, exerciseName = "Bench Press", setNumber = 1, reps = 10, weightKg = 20.0),
            WorkoutSet(workoutId = 2, workoutExerciseId = 2, exerciseId = 1, exerciseName = "Bench Press", setNumber = 1, reps = 10, weightKg = 22.5)
        )
        val weights = listOf(
            WeightEntry(dateKey = lastWeekDay, weightKg = 74.5),
            WeightEntry(dateKey = today, weightKg = 75.0)
        )
        val sleeps = listOf(
            SleepEntry(dateKey = today, sleepTimeLabel = "23:30", wakeTimeLabel = "05:30", durationHours = 6.0)
        )

        val insights = InsightsEngine.generateInsights(profile, targets, foods, workouts, sets, weights, sleeps, emptyList(), today)
        assertTrue(insights.any { it.id == "nut_prot_low" })
        assertTrue(insights.any { it.id == "wo_overload" && it.message.contains("Bench Press") })
        assertTrue(insights.any { it.id == "sleep_low" })
    }
}
