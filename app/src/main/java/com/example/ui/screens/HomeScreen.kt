package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.Image
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.entity.SleepEntry
import com.example.domain.CalendarSystem
import com.example.domain.EthiopianCalendarConverter
import com.example.domain.FitnessCalculator
import com.example.domain.MeasurementUnit
import com.example.domain.SleepQuality
import com.example.ui.IronTrackUiState
import com.example.ui.components.CalorieRing
import com.example.ui.components.ChartPoint
import com.example.ui.components.IronBarChart
import com.example.ui.components.IronCard
import com.example.ui.components.MacroProgressBar
import com.example.ui.components.SectionTitle
import com.example.ui.theme.CarbsColor
import com.example.ui.theme.DangerColor
import com.example.ui.theme.FatColor
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ProteinColor
import com.example.ui.theme.SleepColor
import com.example.ui.theme.WaterColor
import java.util.Calendar
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    state: IronTrackUiState,
    onNavigateNutrition: () -> Unit,
    onNavigateWorkout: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenCalculator: () -> Unit,
    onAddWater: (Int) -> Unit,
    onLogWeight: (Double, String) -> Unit,
    onSaveSleep: (SleepEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = state.profile
    val targets = state.targets
    val isImperial = state.unitSystem == MeasurementUnit.IMPERIAL

    var showWeightDialog by remember { mutableStateOf(false) }
    var showWaterDialog by remember { mutableStateOf(false) }
    var showSleepDialog by remember { mutableStateOf(false) }

    val greeting = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when {
            hour < 12 -> "Good morning"
            hour < 17 -> "Good afternoon"
            else -> "Good evening"
        }
    }

    val formattedDate = remember(state.selectedDateKey, state.calendarSystem) {
        EthiopianCalendarConverter.formatDateKey(state.selectedDateKey, state.calendarSystem)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Greeting and current date
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$greeting, ${profile?.fullName?.ifBlank { "Athlete" } ?: "Athlete"}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = formattedDate,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (state.selectedDateKey != state.todayKey) {
                        Text(
                            text = "Viewing historical date",
                            style = MaterialTheme.typography.labelSmall,
                            color = FatColor
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(
                        onClick = onOpenCalculator,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface)
                            .testTag("home_calculator_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Calculate,
                            contentDescription = "Fitness Calculator",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = onOpenCalendar,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface)
                            .testTag("home_calendar_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CalendarMonth,
                            contentDescription = "Fitness Calendar",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Quick Actions Bar (5 required quick actions)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionChip("Add Food", Icons.Filled.Restaurant, "quick_add_food", onNavigateNutrition)
                QuickActionChip("Log Weight", Icons.Filled.MonitorWeight, "quick_log_weight") { showWeightDialog = true }
                QuickActionChip("Start Workout", Icons.Filled.FitnessCenter, "quick_start_workout", onNavigateWorkout)
                QuickActionChip("Add Water", Icons.Filled.WaterDrop, "quick_add_water") { showWaterDialog = true }
                QuickActionChip("Record Sleep", Icons.Filled.Bedtime, "quick_record_sleep") { showSleepDialog = true }
            }
        }

        // 2. Current body weight
        item {
            val latestWeightKg = state.body.weightEntries.firstOrNull()?.weightKg ?: profile?.currentWeightKg ?: 0.0
            val targetWeightKg = profile?.targetWeightKg ?: latestWeightKg
            val displayWeight = if (isImperial) "${((FitnessCalculator.kgToLbs(latestWeightKg) * 10).roundToInt() / 10.0)} lbs"
            else "${((latestWeightKg * 10).roundToInt() / 10.0)} kg"
            val displayTarget = if (isImperial) "${((FitnessCalculator.kgToLbs(targetWeightKg) * 10).roundToInt() / 10.0)} lbs"
            else "${((targetWeightKg * 10).roundToInt() / 10.0)} kg"

            IronCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showWeightDialog = true }
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "CURRENT BODY WEIGHT",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = displayWeight,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 28.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        val weeklyAvg = state.body.weeklyWeightAvgKg
                        Text(
                            text = if (weeklyAvg != null) {
                                val avgText = if (isImperial) "${((FitnessCalculator.kgToLbs(weeklyAvg) * 10).roundToInt() / 10.0)} lbs"
                                else "${((weeklyAvg * 10).roundToInt() / 10.0)} kg"
                                "Target: $displayTarget • 7d avg: $avgText"
                            } else {
                                "Target: $displayTarget • Tap to log"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    FilledTonalButton(onClick = { showWeightDialog = true }) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Log")
                    }
                }
            }
        }

        // 3. Daily calorie progress & 4. Protein, carbs and fat progress
        item {
            val calTarget = targets?.dailyCalorieTarget ?: 2200
            val pTarget = targets?.proteinGrams ?: 120
            val cTarget = targets?.carbsGrams ?: 260
            val fTarget = targets?.fatGrams ?: 65
            val remainingCal = calTarget - state.nutrition.selectedCalories

            IronCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    SectionTitle(
                        title = "Daily Nutrition",
                        subtitle = if (remainingCal >= 0) "$remainingCal kcal remaining" else "${-remainingCal} kcal over target",
                        trailing = {
                            TextButton(onClick = onNavigateNutrition) {
                                Text("Food Diary")
                            }
                        }
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        CalorieRing(
                            consumed = state.nutrition.selectedCalories,
                            target = calTarget,
                            size = 122.dp
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MacroProgressBar(
                                label = "Protein",
                                consumed = state.nutrition.selectedProtein,
                                target = pTarget,
                                color = ProteinColor
                            )
                            MacroProgressBar(
                                label = "Carbs",
                                consumed = state.nutrition.selectedCarbs,
                                target = cTarget,
                                color = CarbsColor
                            )
                            MacroProgressBar(
                                label = "Fat",
                                consumed = state.nutrition.selectedFat,
                                target = fTarget,
                                color = FatColor
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HomeVisualMiniTile(
                            resId = R.drawable.img_food_ethiopian,
                            title = "Ethiopian Staples",
                            contentDescription = "Ethiopian meal platter",
                            onClick = onNavigateNutrition,
                            modifier = Modifier.weight(1f)
                        )
                        HomeVisualMiniTile(
                            resId = R.drawable.img_food_healthy,
                            title = "High-Protein Prep",
                            contentDescription = "High-protein healthy meal",
                            onClick = onNavigateNutrition,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 5. Today's workout
        item {
            val activeWorkout = state.workout.activeWorkout
            val dateWorkouts = state.workout.workouts.filter { it.dateKey == state.selectedDateKey && it.isCompleted }

            IronCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onNavigateWorkout)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionTitle(
                        title = "Today's Workout",
                        subtitle = "${state.workout.completedThisWeek} / ${profile?.workoutsPerWeek ?: 4} planned this week",
                        trailing = {
                            Icon(
                                Icons.Filled.FitnessCenter,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(116.dp)
                            .clip(RoundedCornerShape(14.dp))
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_workout_banner),
                            contentDescription = "Gym workout banner",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f))
                                    )
                                )
                                .padding(12.dp),
                            contentAlignment = Alignment.BottomStart
                        ) {
                            Text(
                                text = "Strength & Muscle Growth • Progressive Overload",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White
                            )
                        }
                    }
                    if (activeWorkout != null) {
                        Text(
                            text = "In progress: ${activeWorkout.title}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Button(
                            onClick = onNavigateWorkout,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Resume Active Session")
                        }
                    } else if (dateWorkouts.isNotEmpty()) {
                        val latest = dateWorkouts.first()
                        Text(
                            text = "Completed: ${latest.title} • ${latest.totalSets} sets • ${latest.totalVolumeKg.roundToInt()} kg volume",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        OutlinedButton(onClick = onNavigateWorkout, modifier = Modifier.fillMaxWidth()) {
                            Text("Start Another Session")
                        }
                    } else {
                        Text(
                            text = "No session logged for this date yet. Build a workout and track progressive overload.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = onNavigateWorkout,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Start Workout")
                        }
                    }
                }
            }
        }

        // 6. Water intake
        item {
            val waterTarget = targets?.recommendedWaterMl ?: 2600
            val waterMl = state.body.selectedDateWaterMl
            val waterProgress = (waterMl.toFloat() / waterTarget.coerceAtLeast(1)).coerceIn(0f, 1f)

            IronCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.WaterDrop, contentDescription = null, tint = WaterColor)
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text("Water Intake", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "$waterMl / $waterTarget ml",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 13.sp,
                                    color = WaterColor
                                )
                            }
                        }
                        TextButton(onClick = { showWaterDialog = true }) {
                            Text("Custom")
                        }
                    }
                    LinearProgressIndicator(
                        progress = { waterProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        color = WaterColor,
                        trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(100, 250, 500).forEach { ml ->
                            FilledTonalButton(
                                onClick = { onAddWater(ml) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("water_add_$ml")
                            ) {
                                Text("+${ml}ml", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        // 7. Sleep summary
        item {
            val dateSleep = state.body.sleepEntries.firstOrNull { it.dateKey == state.selectedDateKey }
            val avgSleep = state.body.weeklySleepAvgHrs
            val sleepTarget = profile?.sleepTargetHours ?: 8.0

            IronCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showSleepDialog = true }
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.Bedtime, contentDescription = null, tint = SleepColor)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("Sleep & Recovery", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = if (dateSleep != null) {
                                    "${((dateSleep.durationHours * 10).roundToInt() / 10.0)} hrs (${dateSleep.sleepTimeLabel}–${dateSleep.wakeTimeLabel}) • ${dateSleep.quality}"
                                } else {
                                    "Goal: $sleepTarget hrs (7–9 hrs reference)"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (avgSleep != null) {
                                Text(
                                    text = "7d avg: ${((avgSleep * 10).roundToInt() / 10.0)} hrs",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    color = SleepColor
                                )
                            }
                        }
                    }
                    FilledTonalButton(onClick = { showSleepDialog = true }) {
                        Text(if (dateSleep == null) "Log" else "Update")
                    }
                }
            }
        }

        // 8. Weekly progress chart
        item {
            val weekBars = remember(state.nutrition.allEntries, state.todayKey, state.calendarSystem) {
                (6 downTo 0).map { daysAgo ->
                    val dk = EthiopianCalendarConverter.dateKeyDaysAgo(daysAgo, state.todayKey)
                    val kcal = state.nutrition.allEntries.filter { it.dateKey == dk }.sumOf { it.calories }.toFloat()
                    val label = EthiopianCalendarConverter.formatDateKey(dk, state.calendarSystem, short = true).substringBefore(",")
                    ChartPoint(label = label, value = kcal)
                }
            }
            IronCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionTitle(
                        title = "7-Day Calorie Trend",
                        subtitle = "Average ${state.nutrition.weeklyCalorieAvg} kcal/logged day"
                    )
                    IronBarChart(
                        bars = weekBars,
                        barColor = MaterialTheme.colorScheme.primary,
                        unitLabel = "kcal",
                        emptyMessage = "Log meals to see your 7-day calorie intake."
                    )
                }
            }
        }

        // 9. Latest fitness insights
        item {
            IronCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionTitle(
                        title = "Smart Fitness Insights",
                        subtitle = "Generated offline from your recorded logs"
                    )
                    state.insights.take(4).forEach { insight ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Lightbulb,
                                contentDescription = null,
                                tint = if (insight.isPositive) MaterialTheme.colorScheme.primary else FatColor,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "${insight.category.label}: ${insight.title}",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = insight.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showWeightDialog) {
        LogWeightDialog(
            initialKg = state.body.weightEntries.firstOrNull()?.weightKg ?: profile?.currentWeightKg ?: 70.0,
            isImperial = isImperial,
            onDismiss = { showWeightDialog = false },
            onSave = { kg, note ->
                onLogWeight(kg, note)
                showWeightDialog = false
            }
        )
    }

    if (showWaterDialog) {
        CustomWaterDialog(
            onDismiss = { showWaterDialog = false },
            onSave = { ml ->
                onAddWater(ml)
                showWaterDialog = false
            }
        )
    }

    if (showSleepDialog) {
        LogSleepDialog(
            dateKey = state.selectedDateKey,
            onDismiss = { showSleepDialog = false },
            onSave = { entry ->
                onSaveSleep(entry)
                showSleepDialog = false
            }
        )
    }
}

@Composable
private fun HomeVisualMiniTile(
    resId: Int,
    title: String,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(68.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Image(
            painter = painterResource(id = resId),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f))
                    )
                )
                .padding(8.dp),
            contentAlignment = Alignment.BottomStart
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun QuickActionChip(
    label: String,
    icon: ImageVector,
    tag: String,
    onClick: () -> Unit
) {
    FilledTonalButton(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .height(48.dp)
            .testTag(tag)
    ) {
        Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun LogWeightDialog(
    initialKg: Double,
    isImperial: Boolean,
    onDismiss: () -> Unit,
    onSave: (Double, String) -> Unit
) {
    val startVal = if (isImperial) ((FitnessCalculator.kgToLbs(initialKg) * 10).roundToInt() / 10.0) else initialKg
    var weightText by remember { mutableStateOf(startVal.toString()) }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Body Weight") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = weightText,
                    onValueChange = { weightText = it },
                    label = { Text(if (isImperial) "Weight (lbs)" else "Weight (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val raw = weightText.toDoubleOrNull() ?: return@Button
                    val kg = if (isImperial) FitnessCalculator.lbsToKg(raw) else raw
                    if (kg in 25.0..300.0) {
                        onSave(((kg * 10).roundToInt() / 10.0), note.trim())
                    }
                }
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun CustomWaterDialog(
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit
) {
    var mlText by remember { mutableStateOf("350") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Water Intake") },
        text = {
            OutlinedTextField(
                value = mlText,
                onValueChange = { mlText = it.filter { ch -> ch.isDigit() } },
                label = { Text("Amount (ml)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    val ml = mlText.toIntOrNull() ?: return@Button
                    if (ml > 0) onSave(ml)
                }
            ) { Text("Add") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun LogSleepDialog(
    dateKey: String,
    onDismiss: () -> Unit,
    onSave: (SleepEntry) -> Unit
) {
    var sleepTime by remember { mutableStateOf("22:30") }
    var wakeTime by remember { mutableStateOf("06:30") }
    var durationText by remember { mutableStateOf("8.0") }
    var quality by remember { mutableStateOf(SleepQuality.GOOD) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Record Sleep & Recovery") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = sleepTime,
                        onValueChange = { sleepTime = it },
                        label = { Text("Bedtime") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = wakeTime,
                        onValueChange = { wakeTime = it },
                        label = { Text("Wake-up") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = durationText,
                    onValueChange = { durationText = it },
                    label = { Text("Total Sleep Duration (hours)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Sleep Quality", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SleepQuality.entries.forEach { q ->
                        FilterChip(
                            selected = quality == q,
                            onClick = { quality = q },
                            label = { Text(q.label) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val hrs = durationText.toDoubleOrNull()?.coerceIn(0.5, 20.0) ?: return@Button
                    onSave(
                        SleepEntry(
                            dateKey = dateKey,
                            sleepTimeLabel = sleepTime.trim().ifBlank { "22:30" },
                            wakeTimeLabel = wakeTime.trim().ifBlank { "06:30" },
                            durationHours = hrs,
                            quality = quality.name
                        )
                    )
                }
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
