package com.example.ui.screens

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.BodyMeasurement
import com.example.data.local.entity.FitnessGoal
import com.example.data.local.entity.ProgressPhoto
import com.example.data.local.entity.SleepEntry
import com.example.data.local.entity.WeightEntry
import com.example.domain.EthiopianCalendarConverter
import com.example.domain.FitnessCalculator
import com.example.domain.MeasurementUnit
import com.example.domain.PhotoCategory
import com.example.domain.TimeRangeFilter
import com.example.ui.IronTrackUiState
import com.example.ui.components.ChartPoint
import com.example.ui.components.IronBarChart
import com.example.ui.components.IronCard
import com.example.ui.components.IronLineChart
import com.example.ui.components.SectionTitle
import com.example.ui.theme.CarbsColor
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ProteinColor
import com.example.ui.theme.SleepColor
import com.example.ui.theme.WaterColor
import kotlin.math.roundToInt

@Composable
fun ProgressScreen(
    state: IronTrackUiState,
    onSetTimeRange: (TimeRangeFilter) -> Unit,
    onLogWeight: (Double, String) -> Unit,
    onDeleteWeight: (WeightEntry) -> Unit,
    onAddWater: (Int) -> Unit,
    onSaveSleep: (SleepEntry) -> Unit,
    onDeleteSleep: (SleepEntry) -> Unit,
    onSaveBodyMeasurement: (BodyMeasurement) -> Unit,
    onDeleteBodyMeasurement: (BodyMeasurement) -> Unit,
    onSaveProgressPhoto: (Uri, PhotoCategory, String) -> Unit,
    onDeleteProgressPhoto: (ProgressPhoto) -> Unit,
    onSaveGoal: (FitnessGoal) -> Unit,
    onUpdateWeeklyGainTarget: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Analytics") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Weight & Recovery") })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Body & Photos") })
            Tab(selected = selectedTab == 3, onClick = { selectedTab = 3 }, text = { Text("Goals") })
        }

        when (selectedTab) {
            0 -> AnalyticsTabContent(state = state, onSetTimeRange = onSetTimeRange)
            1 -> WeightWaterSleepTabContent(
                state = state,
                onLogWeight = onLogWeight,
                onDeleteWeight = onDeleteWeight,
                onAddWater = onAddWater,
                onSaveSleep = onSaveSleep,
                onDeleteSleep = onDeleteSleep,
                onUpdateWeeklyGainTarget = onUpdateWeeklyGainTarget
            )
            2 -> BodyAndPhotosTabContent(
                state = state,
                onSaveMeasurement = onSaveBodyMeasurement,
                onDeleteMeasurement = onDeleteBodyMeasurement,
                onSavePhoto = onSaveProgressPhoto,
                onDeletePhoto = onDeleteProgressPhoto
            )
            else -> GoalsTabContent(state = state, onSaveGoal = onSaveGoal)
        }
    }
}

@Composable
private fun AnalyticsTabContent(
    state: IronTrackUiState,
    onSetTimeRange: (TimeRangeFilter) -> Unit
) {
    val isImperial = state.unitSystem == MeasurementUnit.IMPERIAL
    val cutoffKey = remember(state.timeRange, state.todayKey) {
        state.timeRange.days?.let { EthiopianCalendarConverter.dateKeyDaysAgo(it - 1, state.todayKey) }
    }
    fun inRange(dateKey: String): Boolean = cutoffKey == null || dateKey >= cutoffKey

    val weightPoints = remember(state.body.weightEntries, cutoffKey, isImperial, state.calendarSystem) {
        state.body.weightEntries
            .filter { inRange(it.dateKey) }
            .sortedBy { it.dateKey }
            .map {
                val v = if (isImperial) FitnessCalculator.kgToLbs(it.weightKg).toFloat() else it.weightKg.toFloat()
                ChartPoint(EthiopianCalendarConverter.formatDateKey(it.dateKey, state.calendarSystem, short = true).substringBefore(","), v)
            }
    }

    val calorieBars = remember(state.nutrition.allEntries, cutoffKey, state.calendarSystem) {
        state.nutrition.allEntries
            .filter { inRange(it.dateKey) }
            .groupBy { it.dateKey }
            .toSortedMap()
            .entries
            .toList()
            .takeLast(14)
            .map { (dk, list) ->
                ChartPoint(EthiopianCalendarConverter.formatDateKey(dk, state.calendarSystem, short = true).substringBefore(","), list.sumOf { it.calories }.toFloat())
            }
    }

    val proteinBars = remember(state.nutrition.allEntries, cutoffKey, state.calendarSystem) {
        state.nutrition.allEntries
            .filter { inRange(it.dateKey) }
            .groupBy { it.dateKey }
            .toSortedMap()
            .entries
            .toList()
            .takeLast(14)
            .map { (dk, list) ->
                ChartPoint(EthiopianCalendarConverter.formatDateKey(dk, state.calendarSystem, short = true).substringBefore(","), list.sumOf { it.proteinGrams }.toFloat())
            }
    }

    val workoutFreqBars = remember(state.workout.workouts, cutoffKey, state.calendarSystem) {
        state.workout.workouts
            .filter { it.isCompleted && inRange(it.dateKey) }
            .groupBy { it.dateKey }
            .toSortedMap()
            .entries
            .toList()
            .takeLast(14)
            .map { (dk, list) ->
                ChartPoint(EthiopianCalendarConverter.formatDateKey(dk, state.calendarSystem, short = true).substringBefore(","), list.sumOf { it.totalVolumeKg }.toFloat())
            }
    }

    val availableStrengthExercises = remember(state.workout.allSets) {
        state.workout.allSets.filter { it.isCompleted }.map { it.exerciseName }.distinct().sorted()
    }
    var selectedStrengthEx by remember(availableStrengthExercises) {
        mutableStateOf(availableStrengthExercises.firstOrNull() ?: "Bench Press")
    }
    val strengthPoints = remember(state.workout.allSets, selectedStrengthEx, cutoffKey, state.calendarSystem) {
        val workoutsById = state.workout.workouts.associateBy { it.id }
        state.workout.allSets
            .filter { it.isCompleted && it.exerciseName == selectedStrengthEx }
            .groupBy { it.workoutId }
            .mapNotNull { (wid, sets) ->
                val dk = workoutsById[wid]?.dateKey ?: EthiopianCalendarConverter.dateKeyFromMillis(sets.first().timestamp)
                if (!inRange(dk)) null
                else dk to sets.maxOf { it.weightKg }.toFloat()
            }
            .sortedBy { it.first }
            .map { (dk, maxW) ->
                ChartPoint(EthiopianCalendarConverter.formatDateKey(dk, state.calendarSystem, short = true).substringBefore(","), maxW)
            }
    }

    var selectedMeasurementMetric by remember { mutableStateOf("Waist") }
    val measurementPoints = remember(state.body.measurements, selectedMeasurementMetric, cutoffKey, state.calendarSystem) {
        state.body.measurements
            .filter { inRange(it.dateKey) }
            .sortedBy { it.dateKey }
            .mapNotNull { m ->
                val v = when (selectedMeasurementMetric) {
                    "Chest" -> m.chestCm
                    "Waist" -> m.waistCm
                    "Shoulders" -> m.shouldersCm
                    "R. Biceps" -> m.rightBicepsCm
                    "Thighs" -> m.thighsCm
                    else -> m.waistCm
                } ?: return@mapNotNull null
                ChartPoint(EthiopianCalendarConverter.formatDateKey(m.dateKey, state.calendarSystem, short = true).substringBefore(","), v.toFloat())
            }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Time Range Filters
        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TimeRangeFilter.entries.forEach { range ->
                    FilterChip(
                        selected = state.timeRange == range,
                        onClick = { onSetTimeRange(range) },
                        label = { Text(range.label) },
                        modifier = Modifier.testTag("filter_${range.name.lowercase()}")
                    )
                }
            }
        }

        // Daily / Weekly / Monthly Snapshot
        item {
            val workoutsInRange = state.workout.workouts.filter { it.isCompleted && inRange(it.dateKey) }
            val totalVol = workoutsInRange.sumOf { it.totalVolumeKg }.roundToInt()
            IronCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionTitle("Performance Summary", "Computed from real local database records")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatBadge("Workouts", "${workoutsInRange.size}", Modifier.weight(1f))
                        StatBadge("Volume", "${totalVol} kg", Modifier.weight(1f))
                        StatBadge("Weekly Avg Cal", "${state.nutrition.weeklyCalorieAvg}", Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatBadge("Protein Cons.", "${state.nutrition.proteinConsistencyPct}%", Modifier.weight(1f))
                        StatBadge("7d Sleep Avg", state.body.weeklySleepAvgHrs?.let { "${((it * 10).roundToInt() / 10.0)}h" } ?: "-", Modifier.weight(1f))
                        StatBadge("Today Water", "${state.body.selectedDateWaterMl}ml", Modifier.weight(1f))
                    }
                }
            }
        }

        item {
            IronCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionTitle("Weight Progression", if (isImperial) "lbs" else "kg")
                    IronLineChart(weightPoints, MaterialTheme.colorScheme.primary, if (isImperial) "lbs" else "kg")
                }
            }
        }

        item {
            IronCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionTitle("Calories Consumed", "Daily totals")
                    IronBarChart(calorieBars, MaterialTheme.colorScheme.primary, "kcal")
                }
            }
        }

        item {
            IronCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionTitle("Protein Intake", "Daily grams")
                    IronBarChart(proteinBars, ProteinColor, "g")
                }
            }
        }

        item {
            IronCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionTitle("Training Volume & Sessions", "Sets × Reps × Weight")
                    IronBarChart(workoutFreqBars, CarbsColor, "kg")
                }
            }
        }

        item {
            IronCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionTitle("Strength Progression", "Max weight per session")
                    if (availableStrengthExercises.isNotEmpty()) {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            availableStrengthExercises.forEach { ex ->
                                FilterChip(
                                    selected = selectedStrengthEx == ex,
                                    onClick = { selectedStrengthEx = ex },
                                    label = { Text(ex) }
                                )
                            }
                        }
                    }
                    IronLineChart(strengthPoints, CarbsColor, "kg", "Log sets in workouts to plot strength progression.")
                }
            }
        }

        item {
            IronCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionTitle("Body Measurement Trend", "Centimeters")
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Waist", "Chest", "Shoulders", "R. Biceps", "Thighs").forEach { m ->
                            FilterChip(
                                selected = selectedMeasurementMetric == m,
                                onClick = { selectedMeasurementMetric = m },
                                label = { Text(m) }
                            )
                        }
                    }
                    IronLineChart(measurementPoints, SleepColor, "cm", "Record body measurements to view trends.")
                }
            }
        }
    }
}

@Composable
private fun WeightWaterSleepTabContent(
    state: IronTrackUiState,
    onLogWeight: (Double, String) -> Unit,
    onDeleteWeight: (WeightEntry) -> Unit,
    onAddWater: (Int) -> Unit,
    onSaveSleep: (SleepEntry) -> Unit,
    onDeleteSleep: (SleepEntry) -> Unit,
    onUpdateWeeklyGainTarget: (Double) -> Unit
) {
    var showWeightDialog by remember { mutableStateOf(false) }
    var showSleepDialog by remember { mutableStateOf(false) }
    var showGainTargetDialog by remember { mutableStateOf(false) }

    val isImperial = state.unitSystem == MeasurementUnit.IMPERIAL
    val waterTarget = state.targets?.recommendedWaterMl ?: 2600

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Weight Management Section
        item {
            val latest = state.body.weightEntries.firstOrNull()?.weightKg ?: state.profile?.currentWeightKg ?: 0.0
            val earliest = state.body.weightEntries.lastOrNull()?.weightKg ?: latest
            val change = ((latest - earliest) * 10.0).roundToInt() / 10.0

            IronCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionTitle(
                        title = "Weight Tracker",
                        subtitle = "Evaluated via weekly averages, not single-day fluctuations",
                        trailing = {
                            FilledTonalButton(onClick = { showWeightDialog = true }) {
                                Text("+ Log")
                            }
                        }
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatBadge("7d Avg", state.body.weeklyWeightAvgKg?.let { "${((it * 10).roundToInt() / 10.0)}kg" } ?: "-", Modifier.weight(1f))
                        StatBadge("30d Avg", state.body.monthlyWeightAvgKg?.let { "${((it * 10).roundToInt() / 10.0)}kg" } ?: "-", Modifier.weight(1f))
                        StatBadge("Net Change", "${if (change >= 0) "+" else ""}${change}kg", Modifier.weight(1f))
                    }

                    // Muscle gain gradual pace evaluation
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { showGainTargetDialog = true }
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Gain Pace: ${state.body.muscleGainPace.label}",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "${state.body.muscleGainPace.guidance} (Target: ${state.profile?.targetWeeklyGainKg ?: 0.25} kg/wk)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.Filled.Edit, contentDescription = "Edit gain target", tint = MaterialTheme.colorScheme.primary)
                    }

                    state.body.weightEntries.take(8).forEach { entry ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(EthiopianCalendarConverter.formatDateKey(entry.dateKey, state.calendarSystem), style = MaterialTheme.typography.bodySmall)
                                if (entry.note.isNotBlank()) {
                                    Text(entry.note, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                val text = if (isImperial) "${((FitnessCalculator.kgToLbs(entry.weightKg) * 10).roundToInt() / 10.0)} lbs" else "${entry.weightKg} kg"
                                Text(text, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold)
                                IconButton(onClick = { onDeleteWeight(entry) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete weight")
                                }
                            }
                        }
                    }
                }
            }
        }

        // Water Tracker History
        item {
            val waterBars = remember(state.body.allWaterEntries, state.todayKey, state.calendarSystem) {
                (6 downTo 0).map { daysAgo ->
                    val dk = EthiopianCalendarConverter.dateKeyDaysAgo(daysAgo, state.todayKey)
                    val ml = state.body.allWaterEntries.filter { it.dateKey == dk }.sumOf { it.amountMl }.toFloat()
                    ChartPoint(EthiopianCalendarConverter.formatDateKey(dk, state.calendarSystem, short = true).substringBefore(","), ml)
                }
            }
            IronCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionTitle("Hydration Tracker", "Target: $waterTarget ml/day")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(100, 250, 500).forEach { ml ->
                            FilledTonalButton(onClick = { onAddWater(ml) }, modifier = Modifier.weight(1f)) {
                                Text("+${ml}ml")
                            }
                        }
                    }
                    IronBarChart(waterBars, WaterColor, "ml")
                }
            }
        }

        // Sleep & Recovery Section
        item {
            IronCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionTitle(
                        title = "Sleep & Recovery",
                        subtitle = "7–9 hrs general adult reference • Consistency ${state.body.sleepConsistencyPct}%",
                        trailing = {
                            FilledTonalButton(onClick = { showSleepDialog = true }) { Text("+ Record") }
                        }
                    )
                    state.body.sleepEntries.take(7).forEach { s ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(EthiopianCalendarConverter.formatDateKey(s.dateKey, state.calendarSystem), style = MaterialTheme.typography.titleSmall)
                                Text("${s.sleepTimeLabel} → ${s.wakeTimeLabel} • ${s.quality}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("${((s.durationHours * 10).roundToInt() / 10.0)}h", fontFamily = JetBrainsMonoFontFamily, color = SleepColor, fontWeight = FontWeight.Bold)
                                IconButton(onClick = { onDeleteSleep(s) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete sleep")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showWeightDialog) {
        LogWeightDialog(
            initialKg = state.body.weightEntries.firstOrNull()?.weightKg ?: state.profile?.currentWeightKg ?: 70.0,
            isImperial = isImperial,
            onDismiss = { showWeightDialog = false },
            onSave = { kg, note ->
                onLogWeight(kg, note)
                showWeightDialog = false
            }
        )
    }

    if (showSleepDialog) {
        LogSleepDialog(
            dateKey = state.selectedDateKey,
            onDismiss = { showSleepDialog = false },
            onSave = {
                onSaveSleep(it)
                showSleepDialog = false
            }
        )
    }

    if (showGainTargetDialog) {
        var gainText by remember { mutableStateOf((state.profile?.targetWeeklyGainKg ?: 0.25).toString()) }
        AlertDialog(
            onDismissRequest = { showGainTargetDialog = false },
            title = { Text("Gradual Weight-Gain Target") },
            text = {
                OutlinedTextField(
                    value = gainText,
                    onValueChange = { gainText = it },
                    label = { Text("Target weekly gain (kg/week, e.g. 0.25)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    val v = gainText.toDoubleOrNull()?.coerceIn(0.05, 1.0) ?: return@Button
                    onUpdateWeeklyGainTarget(v)
                    showGainTargetDialog = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showGainTargetDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun GoalsTabContent(
    state: IronTrackUiState,
    onSaveGoal: (FitnessGoal) -> Unit
) {
    var editingGoal by remember { mutableStateOf<FitnessGoal?>(null) }

    val latestWeight = state.body.weightEntries.firstOrNull()?.weightKg ?: state.profile?.currentWeightKg ?: 0.0
    val bestBench = state.workout.personalRecords["Bench Press"]?.weightKg ?: 0.0
    val latestSleep = state.body.sleepEntries.firstOrNull()?.durationHours ?: 0.0

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(state.body.goals, key = { it.id }) { goal ->
            val currentVal: Double = when (goal.goalKey) {
                "TARGET_WEIGHT" -> latestWeight
                "DAILY_CALORIES" -> state.nutrition.selectedCalories.toDouble()
                "DAILY_PROTEIN" -> state.nutrition.selectedProtein
                "DAILY_WATER" -> state.body.selectedDateWaterMl.toDouble()
                "WEEKLY_WORKOUTS" -> state.workout.completedThisWeek.toDouble()
                "SLEEP_DURATION" -> latestSleep
                "EXERCISE_STRENGTH" -> state.workout.personalRecords[goal.exerciseName ?: "Bench Press"]?.weightKg ?: bestBench
                else -> 0.0
            }
            val pct = if (goal.goalKey == "TARGET_WEIGHT") {
                val diff = kotlin.math.abs(goal.targetValue - currentVal)
                ((1.0 - (diff / goal.targetValue.coerceAtLeast(1.0))).coerceIn(0.0, 1.0) * 100).roundToInt()
            } else {
                ((currentVal / goal.targetValue.coerceAtLeast(1.0)).coerceIn(0.0, 1.0) * 100).roundToInt()
            }
            val remaining = (goal.targetValue - currentVal)

            IronCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(goal.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Current: ${((currentVal * 10).roundToInt() / 10.0)} / ${goal.targetValue} ${goal.unit}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = { editingGoal = goal }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit goal")
                        }
                    }
                    LinearProgressIndicator(
                        progress = { pct / 100f },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(8.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("$pct% complete", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = if (remaining > 0) "${((remaining * 10).roundToInt() / 10.0)} ${goal.unit} remaining" else "Target reached",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    editingGoal?.let { goal ->
        var targetText by remember { mutableStateOf(goal.targetValue.toString()) }
        var titleText by remember { mutableStateOf(goal.title) }
        AlertDialog(
            onDismissRequest = { editingGoal = null },
            title = { Text("Edit Fitness Goal") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = titleText, onValueChange = { titleText = it }, label = { Text("Goal Name") }, singleLine = true)
                    OutlinedTextField(
                        value = targetText,
                        onValueChange = { targetText = it },
                        label = { Text("Target (${goal.unit})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val t = targetText.toDoubleOrNull() ?: return@Button
                    onSaveGoal(goal.copy(title = titleText.trim().ifBlank { goal.title }, targetValue = t, updatedAt = System.currentTimeMillis()))
                    editingGoal = null
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { editingGoal = null }) { Text("Cancel") } }
        )
    }
}
