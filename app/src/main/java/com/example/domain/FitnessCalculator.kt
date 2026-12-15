package com.example.domain

import kotlin.math.pow
import kotlin.math.roundToInt

data class BmiResult(
    val bmi: Double,
    val category: String,
    val healthyRange: String = "18.5 – 24.9",
    val disclaimer: String = "BMI is a general screening measure based on height and weight, not a direct measurement of muscle mass or body fat."
)

data class MetabolicTargets(
    val bmiResult: BmiResult,
    val bmrEstimate: Int,
    val tdeeEstimate: Int,
    val dailyCalorieTarget: Int,
    val proteinGrams: Int,
    val carbsGrams: Int,
    val fatGrams: Int,
    val recommendedWaterMl: Int,
    val calorieDeltaUsed: Int
)

object FitnessCalculator {

    fun calculateBmi(weightKg: Double, heightCm: Double): BmiResult {
        val safeHeightM = (heightCm / 100.0).coerceAtLeast(0.5)
        val safeWeight = weightKg.coerceAtLeast(20.0)
        val bmi = safeWeight / safeHeightM.pow(2)
        val rounded = (bmi * 10.0).roundToInt() / 10.0
        val category = when {
            rounded < 18.5 -> "Underweight"
            rounded < 25.0 -> "Healthy Range"
            rounded < 30.0 -> "Overweight"
            else -> "Obesity Range"
        }
        return BmiResult(bmi = rounded, category = category)
    }

    /**
     * Mifflin-St Jeor Equation:
     * Male: (10 * weightKg) + (6.25 * heightCm) - (5 * age) + 5
     * Female: (10 * weightKg) + (6.25 * heightCm) - (5 * age) - 161
     */
    fun calculateBmr(
        weightKg: Double,
        heightCm: Double,
        age: Int,
        gender: Gender
    ): Int {
        val base = (10.0 * weightKg) + (6.25 * heightCm) - (5.0 * age)
        val adjusted = when (gender) {
            Gender.MALE -> base + 5.0
            Gender.FEMALE -> base - 161.0
        }
        return adjusted.roundToInt().coerceAtLeast(800)
    }

    fun calculateTdee(bmr: Int, activityLevel: ActivityLevel): Int {
        return (bmr * activityLevel.multiplier).roundToInt()
    }

    fun calculateAllTargets(
        weightKg: Double,
        heightCm: Double,
        age: Int,
        gender: Gender,
        activityLevel: ActivityLevel,
        goalType: FitnessGoalType,
        customSurplusKcal: Int = 225,
        customDeficitKcal: Int = 400
    ): MetabolicTargets {
        val bmi = calculateBmi(weightKg, heightCm)
        val bmr = calculateBmr(weightKg, heightCm, age, gender)
        val tdee = calculateTdee(bmr, activityLevel)

        val minSafeCalories = if (gender == Gender.MALE) 1500 else 1200

        val (targetCalories, delta) = when (goalType) {
            FitnessGoalType.MUSCLE_GAIN -> {
                val surplus = customSurplusKcal.coerceIn(100, 600)
                (tdee + surplus) to surplus
            }
            FitnessGoalType.FAT_LOSS -> {
                val deficit = customDeficitKcal.coerceIn(200, 750)
                val target = (tdee - deficit).coerceAtLeast(minSafeCalories)
                target to -(tdee - target)
            }
            FitnessGoalType.MAINTAIN, FitnessGoalType.GENERAL_FITNESS -> tdee to 0
        }

        // Evidence-based macro split:
        // Protein: ~1.8-2.0 g/kg for muscle gain/fat loss, ~1.6 g/kg for maintenance
        val proteinFactor = when (goalType) {
            FitnessGoalType.MUSCLE_GAIN -> 1.9
            FitnessGoalType.FAT_LOSS -> 2.0
            FitnessGoalType.MAINTAIN, FitnessGoalType.GENERAL_FITNESS -> 1.6
        }
        val proteinGrams = (weightKg * proteinFactor).roundToInt().coerceIn(50, 320)
        val proteinKcal = proteinGrams * 4

        // Fat: ~25% of target calories (minimum ~0.65 g/kg for hormone health)
        val fatFromPercent = ((targetCalories * 0.25) / 9.0).roundToInt()
        val minFat = (weightKg * 0.65).roundToInt()
        val fatGrams = fatFromPercent.coerceAtLeast(minFat).coerceAtMost((targetCalories * 0.40 / 9.0).roundToInt())
        val fatKcal = fatGrams * 9

        // Remaining calories to carbohydrates
        val remainingKcal = (targetCalories - proteinKcal - fatKcal).coerceAtLeast(200)
        val carbsGrams = (remainingKcal / 4.0).roundToInt()

        // Recommended daily water: ~35 ml per kg + activity buffer
        val activityWaterBonus = when (activityLevel) {
            ActivityLevel.SEDENTARY -> 0
            ActivityLevel.LIGHTLY_ACTIVE -> 250
            ActivityLevel.MODERATELY_ACTIVE -> 450
            ActivityLevel.VERY_ACTIVE -> 650
            ActivityLevel.EXTREMELY_ACTIVE -> 850
        }
        val waterMl = ((weightKg * 35.0).roundToInt() + activityWaterBonus)
            .coerceIn(1800, 5000)

        return MetabolicTargets(
            bmiResult = bmi,
            bmrEstimate = bmr,
            tdeeEstimate = tdee,
            dailyCalorieTarget = targetCalories,
            proteinGrams = proteinGrams,
            carbsGrams = carbsGrams,
            fatGrams = fatGrams,
            recommendedWaterMl = waterMl,
            calorieDeltaUsed = delta
        )
    }

    fun evaluateMuscleGainPace(
        weeklyChangeKg: Double?,
        targetWeeklyGainKg: Double = 0.25
    ): MuscleGainPace {
        if (weeklyChangeKg == null) return MuscleGainPace.INSUFFICIENT_DATA
        val lowerBound = targetWeeklyGainKg * 0.5
        val upperBound = targetWeeklyGainKg * 1.6
        return when {
            weeklyChangeKg < lowerBound -> MuscleGainPace.TOO_SLOW
            weeklyChangeKg > upperBound -> MuscleGainPace.TOO_FAST
            else -> MuscleGainPace.ON_TARGET
        }
    }

    fun kgToLbs(kg: Double): Double = kg * 2.20462
    fun lbsToKg(lbs: Double): Double = lbs / 2.20462
    fun cmToInches(cm: Double): Double = cm / 2.54
    fun inchesToCm(inches: Double): Double = inches * 2.54
    fun mlToOz(ml: Int): Double = ml * 0.033814
}
