package com.example.domain

import com.example.data.local.entity.FoodEntry
import com.example.data.local.entity.SleepEntry
import com.example.data.local.entity.UserProfile
import com.example.data.local.entity.WaterEntry
import com.example.data.local.entity.WeightEntry
import com.example.data.local.entity.Workout
import com.example.data.local.entity.WorkoutSet
import kotlin.math.roundToInt

enum class InsightCategory(val label: String) {
    NUTRITION("Nutrition"),
    WORKOUT("Workout"),
    WEIGHT("Weight Trend"),
    RECOVERY("Recovery"),
    CONSISTENCY("Consistency")
}

data class FitnessInsight(
    val id: String,
    val category: InsightCategory,
    val title: String,
    val message: String,
    val isPositive: Boolean
)

data class ExerciseOverloadComparison(
    val exerciseName: String,
    val previousWeightKg: Double?,
    val previousReps: Int?,
    val previousVolumeKg: Double?,
    val currentWeightKg: Double,
    val currentReps: Int,
    val currentVolumeKg: Double,
    val summary: String,
    val isImproved: Boolean
)

object InsightsEngine {

    fun generateInsights(
        profile: UserProfile?,
        targets: MetabolicTargets?,
        foodEntries: List<FoodEntry>,
        workouts: List<Workout>,
        workoutSets: List<WorkoutSet>,
        weightEntries: List<WeightEntry>,
        sleepEntries: List<SleepEntry>,
        waterEntries: List<WaterEntry>,
        todayKey: String = EthiopianCalendarConverter.todayKey()
    ): List<FitnessInsight> {
        val insights = mutableListOf<FitnessInsight>()
        val last7Keys = (0..6).map { EthiopianCalendarConverter.dateKeyDaysAgo(it, todayKey) }.toSet()
        val prev7Keys = (7..13).map { EthiopianCalendarConverter.dateKeyDaysAgo(it, todayKey) }.toSet()

        val proteinTarget = profile?.dailyProteinTargetOverride ?: targets?.proteinGrams ?: 120
        val calorieTarget = profile?.dailyCalorieTargetOverride ?: targets?.dailyCalorieTarget ?: 2200
        val waterTarget = profile?.dailyWaterTargetMlOverride ?: targets?.recommendedWaterMl ?: 2600
        val sleepTarget = profile?.sleepTargetHours ?: 8.0
        val plannedWorkouts = profile?.workoutsPerWeek ?: 4

        // 1. Nutrition insight (7-day logged days)
        val recentFoodByDay = foodEntries.filter { it.dateKey in last7Keys }.groupBy { it.dateKey }
        if (recentFoodByDay.isNotEmpty()) {
            val avgProtein = recentFoodByDay.values.map { day -> day.sumOf { it.proteinGrams } }.average()
            val avgCalories = recentFoodByDay.values.map { day -> day.sumOf { it.calories } }.average()
            if (avgProtein < proteinTarget * 0.85) {
                insights += FitnessInsight(
                    id = "nut_prot_low",
                    category = InsightCategory.NUTRITION,
                    title = "Protein Below Target",
                    message = "Your average protein intake (${avgProtein.roundToInt()} g/day) was below your ${proteinTarget} g target across logged days this week.",
                    isPositive = false
                )
            } else {
                insights += FitnessInsight(
                    id = "nut_prot_good",
                    category = InsightCategory.NUTRITION,
                    title = "Strong Protein Consistency",
                    message = "You averaged ${avgProtein.roundToInt()} g of protein and ${avgCalories.roundToInt()} kcal per logged day this week.",
                    isPositive = true
                )
            }
        }

        // 2. Workout progressive overload insight
        val completedWorkouts = workouts.filter { it.isCompleted }.sortedByDescending { it.startTimeMillis }
        val recentWorkouts = completedWorkouts.filter { it.dateKey in last7Keys }
        val previousWeekWorkouts = completedWorkouts.filter { it.dateKey in prev7Keys }

        if (recentWorkouts.isNotEmpty()) {
            val recentWorkoutIds = recentWorkouts.map { it.id }.toSet()
            val prevWorkoutIds = previousWeekWorkouts.map { it.id }.toSet()
            val recentSetsByEx = workoutSets.filter { it.workoutId in recentWorkoutIds && it.isCompleted }
                .groupBy { it.exerciseName }
            val prevSetsByEx = workoutSets.filter { it.workoutId in prevWorkoutIds && it.isCompleted }
                .groupBy { it.exerciseName }

            var improvedExerciseMsg: String? = null
            for ((exName, curSets) in recentSetsByEx) {
                val oldSets = prevSetsByEx[exName] ?: continue
                val curBest = curSets.maxByOrNull { it.weightKg * it.reps } ?: continue
                val oldBest = oldSets.maxByOrNull { it.weightKg * it.reps } ?: continue
                if (curBest.weightKg > oldBest.weightKg || (curBest.weightKg == oldBest.weightKg && curBest.reps > oldBest.reps)) {
                    improvedExerciseMsg = "You improved your $exName performance (${oldBest.weightKg} kg × ${oldBest.reps} → ${curBest.weightKg} kg × ${curBest.reps}) compared with last week."
                    break
                }
            }
            if (improvedExerciseMsg != null) {
                insights += FitnessInsight(
                    id = "wo_overload",
                    category = InsightCategory.WORKOUT,
                    title = "Progressive Overload Detected",
                    message = improvedExerciseMsg,
                    isPositive = true
                )
            }

            // 3. Weekly workout consistency
            if (recentWorkouts.size >= plannedWorkouts) {
                insights += FitnessInsight(
                    id = "wo_consistency",
                    category = InsightCategory.CONSISTENCY,
                    title = "Weekly Training Target Met",
                    message = "You completed ${recentWorkouts.size} of your $plannedWorkouts planned workouts this week.",
                    isPositive = true
                )
            } else {
                val remaining = plannedWorkouts - recentWorkouts.size
                insights += FitnessInsight(
                    id = "wo_consistency_rem",
                    category = InsightCategory.CONSISTENCY,
                    title = "Weekly Training Progress",
                    message = "You completed ${recentWorkouts.size} of $plannedWorkouts planned workouts this week ($remaining remaining).",
                    isPositive = false
                )
            }
        }

        // 4. Weight trend insight (2-week average comparison)
        val week1Weights = weightEntries.filter { it.dateKey in last7Keys }.map { it.weightKg }
        val week2Weights = weightEntries.filter { it.dateKey in prev7Keys }.map { it.weightKg }
        if (week1Weights.isNotEmpty() && week2Weights.isNotEmpty()) {
            val avg1 = week1Weights.average()
            val avg2 = week2Weights.average()
            val diff = avg1 - avg2
            val diffRounded = (diff * 10.0).roundToInt() / 10.0
            val direction = when {
                diff > 0.1 -> "increased by +$diffRounded kg"
                diff < -0.1 -> "decreased by $diffRounded kg"
                else -> "remained steady"
            }
            insights += FitnessInsight(
                id = "wt_trend",
                category = InsightCategory.WEIGHT,
                title = "2-Week Weight Average",
                message = "Your weekly average body weight has $direction over the past two weeks (${((avg2 * 10).roundToInt() / 10.0)} kg → ${((avg1 * 10).roundToInt() / 10.0)} kg).",
                isPositive = true
            )
        }

        // 5. Recovery / Sleep insight
        val recentSleep = sleepEntries.filter { it.dateKey in last7Keys }
        if (recentSleep.isNotEmpty()) {
            val avgSleep = recentSleep.map { it.durationHours }.average()
            val avgRounded = (avgSleep * 10.0).roundToInt() / 10.0
            if (avgSleep < sleepTarget - 0.5) {
                insights += FitnessInsight(
                    id = "sleep_low",
                    category = InsightCategory.RECOVERY,
                    title = "Recovery Sleep Below Target",
                    message = "Your recorded sleep averaged $avgRounded hrs/night this week, below your ${sleepTarget} hr target.",
                    isPositive = false
                )
            } else {
                insights += FitnessInsight(
                    id = "sleep_good",
                    category = InsightCategory.RECOVERY,
                    title = "Solid Sleep Recovery",
                    message = "Your recorded sleep averaged $avgRounded hrs/night this week, supporting muscle recovery.",
                    isPositive = true
                )
            }
        }

        // 6. Water insight
        val todayWater = waterEntries.filter { it.dateKey == todayKey }.sumOf { it.amountMl }
        if (todayWater > 0 && todayWater < waterTarget / 2) {
            insights += FitnessInsight(
                id = "water_midday",
                category = InsightCategory.RECOVERY,
                title = "Hydration Reminder",
                message = "You have logged $todayWater ml of your $waterTarget ml daily hydration target today.",
                isPositive = false
            )
        }

        if (insights.isEmpty()) {
            insights += FitnessInsight(
                id = "getting_started",
                category = InsightCategory.CONSISTENCY,
                title = "Start Logging to Unlock Insights",
                message = "Log meals, sets, body weight, water, and sleep to see rule-based trends computed from your real records.",
                isPositive = true
            )
        }

        return insights
    }

    fun compareExercisePerformance(
        exerciseName: String,
        currentSets: List<WorkoutSet>,
        historicalSets: List<WorkoutSet>,
        currentWorkoutId: Long
    ): ExerciseOverloadComparison? {
        val completedCurrent = currentSets.filter { it.isCompleted }
        if (completedCurrent.isEmpty()) return null

        val curBest = completedCurrent.maxByOrNull { it.weightKg * it.reps } ?: return null
        val curVolume = completedCurrent.sumOf { it.weightKg * it.reps }

        val prevWorkoutSets = historicalSets
            .filter { it.workoutId != currentWorkoutId && it.isCompleted }
        if (prevWorkoutSets.isEmpty()) {
            return ExerciseOverloadComparison(
                exerciseName = exerciseName,
                previousWeightKg = null,
                previousReps = null,
                previousVolumeKg = null,
                currentWeightKg = curBest.weightKg,
                currentReps = curBest.reps,
                currentVolumeKg = curVolume,
                summary = "Baseline recorded: ${curBest.weightKg} kg × ${curBest.reps} reps",
                isImproved = true
            )
        }

        val lastWorkoutId = prevWorkoutSets.maxByOrNull { it.timestamp }?.workoutId
        val lastSessionSets = prevWorkoutSets.filter { it.workoutId == lastWorkoutId }
        val prevBest = lastSessionSets.maxByOrNull { it.weightKg * it.reps }
        val prevVolume = lastSessionSets.sumOf { it.weightKg * it.reps }

        if (prevBest == null) return null

        val improved = curBest.weightKg > prevBest.weightKg ||
            (curBest.weightKg == prevBest.weightKg && curBest.reps > prevBest.reps) ||
            curVolume > prevVolume

        val deltaWeight = ((curBest.weightKg - prevBest.weightKg) * 10.0).roundToInt() / 10.0
        val deltaVol = (curVolume - prevVolume).roundToInt()

        val summary = when {
            deltaWeight > 0 -> "+$deltaWeight kg vs last (${prevBest.weightKg} kg × ${prevBest.reps} → ${curBest.weightKg} kg × ${curBest.reps})"
            curBest.weightKg == prevBest.weightKg && curBest.reps > prevBest.reps ->
                "+${curBest.reps - prevBest.reps} reps at ${curBest.weightKg} kg"
            deltaVol > 0 -> "+$deltaVol kg total volume vs previous session"
            deltaWeight < 0 -> "$deltaWeight kg vs previous (${prevBest.weightKg} kg × ${prevBest.reps})"
            else -> "Matched previous session (${curBest.weightKg} kg × ${curBest.reps})"
        }

        return ExerciseOverloadComparison(
            exerciseName = exerciseName,
            previousWeightKg = prevBest.weightKg,
            previousReps = prevBest.reps,
            previousVolumeKg = prevVolume,
            currentWeightKg = curBest.weightKg,
            currentReps = curBest.reps,
            currentVolumeKg = curVolume,
            summary = summary,
            isImproved = improved
        )
    }
}
