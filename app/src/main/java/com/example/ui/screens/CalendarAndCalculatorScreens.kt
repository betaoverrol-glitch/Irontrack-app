package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.UserProfile
import com.example.domain.ActivityLevel
import com.example.domain.CalendarSystem
import com.example.domain.EthiopianCalendarConverter
import com.example.domain.EthiopianDate
import com.example.domain.FitnessCalculator
import com.example.domain.FitnessGoalType
import com.example.domain.Gender
import com.example.domain.GregorianDate
import com.example.ui.IronTrackUiState
import com.example.ui.components.IronCard
import com.example.ui.components.SectionTitle
import com.example.ui.theme.CarbsColor
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ProteinColor
import com.example.ui.theme.SleepColor
import com.example.ui.theme.WaterColor
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    state: IronTrackUiState,
    onSelectDate: (String) -> Unit,
    onToggleCalendarSystem: (CalendarSystem) -> Unit,
    onBack: () -> Unit
) {
    val todayGreg = remember(state.todayKey) { GregorianDate.parseKey(state.todayKey) ?: GregorianDate(2026, 1, 1) }
    val todayEth = remember(todayGreg) { EthiopianCalendarConverter.gregorianToEthiopian(todayGreg) }

    var ethYear by remember { mutableIntStateOf(todayEth.year) }
    var ethMonth by remember { mutableIntStateOf(todayEth.month) }
    var gregYear by remember { mutableIntStateOf(todayGreg.year) }
    var gregMonth by remember { mutableIntStateOf(todayGreg.month) }

    val workoutDates = remember(state.workout.workouts) { state.workout.workouts.filter { it.isCompleted }.map { it.dateKey }.toSet() }
    val nutritionDates = remember(state.nutrition.allEntries) { state.nutrition.allEntries.map { it.dateKey }.toSet() }
    val waterDates = remember(state.body.allWaterEntries) { state.body.allWaterEntries.map { it.dateKey }.toSet() }
    val weightDates = remember(state.body.weightEntries) { state.body.weightEntries.map { it.dateKey }.toSet() }
    val sleepDates = remember(state.body.sleepEntries) { state.body.sleepEntries.map { it.dateKey }.toSet() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Fitness Calendar") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    FilterChip(
                        selected = state.calendarSystem == CalendarSystem.ETHIOPIAN,
                        onClick = {
                            val next = if (state.calendarSystem == CalendarSystem.ETHIOPIAN) CalendarSystem.GREGORIAN else CalendarSystem.ETHIOPIAN
                            onToggleCalendarSystem(next)
                        },
                        label = { Text(state.calendarSystem.label) },
                        modifier = Modifier.padding(end = 12.dp)
                    )
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                IronCard {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        // Month Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = {
                                if (state.calendarSystem == CalendarSystem.ETHIOPIAN) {
                                    if (ethMonth == 1) { ethMonth = 13; ethYear -= 1 } else ethMonth -= 1
                                } else {
                                    if (gregMonth == 1) { gregMonth = 12; gregYear -= 1 } else gregMonth -= 1
                                }
                            }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Previous month")
                            }

                            val headerTitle = if (state.calendarSystem == CalendarSystem.ETHIOPIAN) {
                                "${EthiopianDate.ETHIOPIAN_MONTHS[ethMonth - 1]} $ethYear E.C."
                            } else {
                                "${GregorianDate.GREGORIAN_MONTHS[gregMonth - 1]} $gregYear"
                            }
                            Text(headerTitle, style = MaterialTheme.typography.titleLarge)

                            IconButton(onClick = {
                                if (state.calendarSystem == CalendarSystem.ETHIOPIAN) {
                                    if (ethMonth == 13) { ethMonth = 1; ethYear += 1 } else ethMonth += 1
                                } else {
                                    if (gregMonth == 12) { gregMonth = 1; gregYear += 1 } else gregMonth += 1
                                }
                            }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Next month")
                            }
                        }

                        // Weekday headers (Mon .. Sun)
                        Row(modifier = Modifier.fillMaxWidth()) {
                            listOf("Mo", "Tu", "We", "Th", "Fr", "Sa", "Su").forEach { d ->
                                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                    Text(d, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }

                        val daysInMonth = if (state.calendarSystem == CalendarSystem.ETHIOPIAN) {
                            EthiopianCalendarConverter.daysInEthiopianMonth(ethYear, ethMonth)
                        } else {
                            EthiopianCalendarConverter.daysInGregorianMonth(gregYear, gregMonth)
                        }

                        val firstDayJdn = if (state.calendarSystem == CalendarSystem.ETHIOPIAN) {
                            EthiopianCalendarConverter.ethiopianToJdn(EthiopianDate(ethYear, ethMonth, 1))
                        } else {
                            EthiopianCalendarConverter.gregorianToJdn(gregYear, gregMonth, 1)
                        }
                        val leadingEmpty = EthiopianCalendarConverter.dayOfWeekFromJdn(firstDayJdn)

                        val cells = buildList<Int?> {
                            repeat(leadingEmpty) { add(null) }
                            for (d in 1..daysInMonth) add(d)
                            while (size % 7 != 0) add(null)
                        }

                        cells.chunked(7).forEach { week ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                week.forEach { dayNum ->
                                    if (dayNum == null) {
                                        Spacer(Modifier.weight(1f).height(50.dp))
                                    } else {
                                        val dateKey = if (state.calendarSystem == CalendarSystem.ETHIOPIAN) {
                                            EthiopianCalendarConverter.ethiopianToGregorian(EthiopianDate(ethYear, ethMonth, dayNum)).toDateKey()
                                        } else {
                                            GregorianDate(gregYear, gregMonth, dayNum).toDateKey()
                                        }
                                        val isSelected = dateKey == state.selectedDateKey
                                        val isToday = dateKey == state.todayKey

                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(50.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(
                                                    when {
                                                        isSelected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                                                        isToday -> MaterialTheme.colorScheme.surfaceVariant
                                                        else -> Color.Transparent
                                                    }
                                                )
                                                .border(
                                                    1.dp,
                                                    if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                    RoundedCornerShape(10.dp)
                                                )
                                                .clickable { onSelectDate(dateKey) }
                                                .padding(vertical = 4.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "$dayNum",
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontSize = 13.sp,
                                                fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                            )
                                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                                if (dateKey in workoutDates) StatusDot(ProteinColor)
                                                if (dateKey in nutritionDates) StatusDot(CarbsColor)
                                                if (dateKey in waterDates) StatusDot(WaterColor)
                                                if (dateKey in sleepDates) StatusDot(SleepColor)
                                                if (dateKey in weightDates) StatusDot(Color.White)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Legend
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            LegendItem("Workout", ProteinColor)
                            LegendItem("Food", CarbsColor)
                            LegendItem("Water", WaterColor)
                            LegendItem("Sleep", SleepColor)
                            LegendItem("Weight", Color.White)
                        }
                    }
                }
            }

            // Historical Record Summary for Selected Date
            item {
                val dk = state.selectedDateKey
                val ethLabel = EthiopianCalendarConverter.formatDateKey(dk, CalendarSystem.ETHIOPIAN)
                val gregLabel = EthiopianCalendarConverter.formatDateKey(dk, CalendarSystem.GREGORIAN)
                val dayFoods = state.nutrition.allEntries.filter { it.dateKey == dk }
                val dayWorkouts = state.workout.workouts.filter { it.dateKey == dk && it.isCompleted }
                val dayWater = state.body.allWaterEntries.filter { it.dateKey == dk }.sumOf { it.amountMl }
                val dayWeight = state.body.weightEntries.firstOrNull { it.dateKey == dk }
                val daySleep = state.body.sleepEntries.firstOrNull { it.dateKey == dk }

                IronCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionTitle("Selected Date Records", "$ethLabel • $gregLabel")
                        Text("Workout: ${if (dayWorkouts.isEmpty()) "None logged" else dayWorkouts.joinToString { "${it.title} (${it.totalSets} sets)" }}", style = MaterialTheme.typography.bodyMedium)
                        Text("Nutrition: ${dayFoods.sumOf { it.calories }} kcal (${dayFoods.size} items) • ${dayFoods.sumOf { it.proteinGrams }.roundToInt()}g protein", style = MaterialTheme.typography.bodyMedium)
                        Text("Water: $dayWater ml", style = MaterialTheme.typography.bodyMedium)
                        Text("Weight: ${dayWeight?.let { "${it.weightKg} kg" } ?: "Not logged"}", style = MaterialTheme.typography.bodyMedium)
                        Text("Sleep: ${daySleep?.let { "${it.durationHours} hrs (${it.quality})" } ?: "Not logged"}", style = MaterialTheme.typography.bodyMedium)

                        Spacer(Modifier.height(4.dp))
                        Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                            Text("View & Edit This Date on Dashboard")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusDot(color: Color) {
    Box(
        modifier = Modifier
            .size(5.dp)
            .clip(CircleShape)
            .background(color)
    )
}

@Composable
private fun LegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        StatusDot(color)
        Spacer(Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
    profile: UserProfile?,
    onApplyToProfile: (UserProfile) -> Unit,
    onBack: () -> Unit
) {
    var weightText by remember { mutableStateOf((profile?.currentWeightKg ?: 70.0).toString()) }
    var heightText by remember { mutableStateOf((profile?.heightCm ?: 175.0).toString()) }
    var ageText by remember { mutableStateOf((profile?.age ?: 25).toString()) }
    var gender by remember { mutableStateOf(runCatching { Gender.valueOf(profile?.gender ?: "") }.getOrDefault(Gender.MALE)) }
    var activity by remember { mutableStateOf(runCatching { ActivityLevel.valueOf(profile?.activityLevel ?: "") }.getOrDefault(ActivityLevel.MODERATELY_ACTIVE)) }
    var goal by remember { mutableStateOf(runCatching { FitnessGoalType.valueOf(profile?.mainGoal ?: "") }.getOrDefault(FitnessGoalType.MUSCLE_GAIN)) }
    var surplusText by remember { mutableStateOf((profile?.customSurplusKcal ?: 225).toString()) }
    var deficitText by remember { mutableStateOf((profile?.customDeficitKcal ?: 400).toString()) }

    val w = weightText.toDoubleOrNull()?.coerceIn(25.0, 260.0) ?: 70.0
    val h = heightText.toDoubleOrNull()?.coerceIn(100.0, 240.0) ?: 175.0
    val a = ageText.toIntOrNull()?.coerceIn(14, 95) ?: 25
    val surplus = surplusText.toIntOrNull()?.coerceIn(100, 600) ?: 225
    val deficit = deficitText.toIntOrNull()?.coerceIn(200, 750) ?: 400

    val result = remember(w, h, a, gender, activity, goal, surplus, deficit) {
        FitnessCalculator.calculateAllTargets(w, h, a, gender, activity, goal, surplus, deficit)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Smart Fitness Calculator") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                IronCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Inputs", style = MaterialTheme.typography.titleLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = weightText, onValueChange = { weightText = it }, label = { Text("Weight (kg)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                            OutlinedTextField(value = heightText, onValueChange = { heightText = it }, label = { Text("Height (cm)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                            OutlinedTextField(value = ageText, onValueChange = { ageText = it.filter { c -> c.isDigit() } }, label = { Text("Age") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(0.8f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Gender.entries.forEach { g ->
                                FilterChip(selected = gender == g, onClick = { gender = g }, label = { Text(g.label) })
                            }
                        }
                        Text("Activity Multiplier", style = MaterialTheme.typography.labelLarge)
                        ActivityLevel.entries.forEach { act ->
                            FilterChip(
                                selected = activity == act,
                                onClick = { activity = act },
                                label = { Text("${act.label} (${act.multiplier}×)") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Text("Goal", style = MaterialTheme.typography.labelLarge)
                        FitnessGoalType.entries.forEach { g ->
                            FilterChip(
                                selected = goal == g,
                                onClick = { goal = g },
                                label = { Text(g.label) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (goal == FitnessGoalType.MUSCLE_GAIN) {
                            OutlinedTextField(
                                value = surplusText,
                                onValueChange = { surplusText = it.filter { c -> c.isDigit() } },
                                label = { Text("Custom Surplus (150–300 kcal recommended)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else if (goal == FitnessGoalType.FAT_LOSS) {
                            OutlinedTextField(
                                value = deficitText,
                                onValueChange = { deficitText = it.filter { c -> c.isDigit() } },
                                label = { Text("Custom Deficit (300–500 kcal recommended)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            item {
                IronCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionTitle("Calculated Estimates", "All values are reference estimates")
                        Text("BMI: ${result.bmiResult.bmi} (${result.bmiResult.category})", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Text("Healthy reference range: ${result.bmiResult.healthyRange}. ${result.bmiResult.disclaimer}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("BMR Estimate (Mifflin-St Jeor): ${result.bmrEstimate} kcal/day", style = MaterialTheme.typography.bodyMedium)
                        Text("TDEE Estimate: ${result.tdeeEstimate} kcal/day", style = MaterialTheme.typography.bodyMedium)
                        Text("Daily Calorie Target: ${result.dailyCalorieTarget} kcal/day", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Text("Macros: ${result.proteinGrams}g Protein • ${result.carbsGrams}g Carbs • ${result.fatGrams}g Fat", fontFamily = JetBrainsMonoFontFamily, fontSize = 13.sp)
                        Text("Recommended Water: ${result.recommendedWaterMl} ml/day", style = MaterialTheme.typography.bodyMedium, color = WaterColor)

                        if (profile != null) {
                            Button(
                                onClick = {
                                    onApplyToProfile(
                                        profile.copy(
                                            currentWeightKg = w,
                                            heightCm = h,
                                            age = a,
                                            gender = gender.name,
                                            activityLevel = activity.name,
                                            mainGoal = goal.name,
                                            customSurplusKcal = surplus,
                                            customDeficitKcal = deficit
                                        )
                                    )
                                    onBack()
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Apply Estimates to My Profile")
                            }
                        }
                    }
                }
            }
        }
    }
}
