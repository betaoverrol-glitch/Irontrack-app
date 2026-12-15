package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.entity.UserProfile
import com.example.domain.ActivityLevel
import com.example.domain.ExperienceLevel
import com.example.domain.FitnessCalculator
import com.example.domain.FitnessGoalType
import com.example.domain.Gender
import com.example.domain.MeasurementUnit
import com.example.ui.components.IronCard
import com.example.ui.theme.CarbsColor
import com.example.ui.theme.FatColor
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ProteinColor
import com.example.ui.theme.WaterColor

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    initialProfile: UserProfile?,
    onComplete: (UserProfile) -> Unit,
    onLoadDemoMode: () -> Unit
) {
    var step by remember { mutableIntStateOf(0) }

    var fullName by remember { mutableStateOf(initialProfile?.fullName ?: "") }
    var gender by remember { mutableStateOf(runCatching { Gender.valueOf(initialProfile?.gender ?: "") }.getOrDefault(Gender.MALE)) }
    var ageText by remember { mutableStateOf((initialProfile?.age ?: 24).toString()) }
    var heightText by remember { mutableStateOf((initialProfile?.heightCm ?: 175.0).toString()) }
    var currentWeightText by remember { mutableStateOf((initialProfile?.currentWeightKg ?: 70.0).toString()) }
    var targetWeightText by remember { mutableStateOf((initialProfile?.targetWeightKg ?: 75.0).toString()) }

    var experience by remember { mutableStateOf(runCatching { ExperienceLevel.valueOf(initialProfile?.experienceLevel ?: "") }.getOrDefault(ExperienceLevel.BEGINNER)) }
    var mainGoal by remember { mutableStateOf(runCatching { FitnessGoalType.valueOf(initialProfile?.mainGoal ?: "") }.getOrDefault(FitnessGoalType.MUSCLE_GAIN)) }
    var workoutsPerWeek by remember { mutableIntStateOf(initialProfile?.workoutsPerWeek ?: 4) }
    var activityLevel by remember { mutableStateOf(runCatching { ActivityLevel.valueOf(initialProfile?.activityLevel ?: "") }.getOrDefault(ActivityLevel.MODERATELY_ACTIVE)) }
    var preferredMinutes by remember { mutableIntStateOf(initialProfile?.preferredWorkoutMinutes ?: 60) }
    var preferredUnit by remember { mutableStateOf(runCatching { MeasurementUnit.valueOf(initialProfile?.preferredUnit ?: "") }.getOrDefault(MeasurementUnit.METRIC)) }

    val age = ageText.toIntOrNull()?.coerceIn(14, 95) ?: 24
    val heightCm = heightText.toDoubleOrNull()?.coerceIn(110.0, 230.0) ?: 175.0
    val weightKg = currentWeightText.toDoubleOrNull()?.coerceIn(30.0, 250.0) ?: 70.0
    val targetWeightKg = targetWeightText.toDoubleOrNull()?.coerceIn(30.0, 250.0) ?: 75.0

    val previewTargets = remember(weightKg, heightCm, age, gender, activityLevel, mainGoal) {
        FitnessCalculator.calculateAllTargets(
            weightKg = weightKg,
            heightCm = heightCm,
            age = age,
            gender = gender,
            activityLevel = activityLevel,
            goalType = mainGoal
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .clip(RoundedCornerShape(22.dp))
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_strength),
                contentDescription = "IronTrack strength banner",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.25f),
                                Color(0xFF0B0D10).copy(alpha = 0.92f)
                            )
                        )
                    )
                    .padding(18.dp),
                contentAlignment = Alignment.BottomStart
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.FitnessCenter,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "IRONTRACK",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text = "Track Your Progress. Build Your Strength.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
        }

        // Step Progress
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = when (step) {
                        0 -> "Step 1 of 4 • Identity & Body Metrics"
                        1 -> "Step 2 of 4 • Experience & Goal"
                        2 -> "Step 3 of 4 • Activity & Schedule"
                        else -> "Step 4 of 4 • Your Calculated Blueprint"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "100% Offline",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            LinearProgressIndicator(
                progress = { (step + 1) / 4f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(6.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
            )
        }

        AnimatedContent(targetState = step, label = "onboarding_steps") { currentStep ->
            when (currentStep) {
                0 -> {
                    IronCard {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text("Personal Details", style = MaterialTheme.typography.titleLarge)
                            OutlinedTextField(
                                value = fullName,
                                onValueChange = { fullName = it },
                                label = { Text("Full Name or Nickname") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("onboarding_name_input")
                            )

                            Text("Gender", style = MaterialTheme.typography.labelLarge)
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Gender.entries.forEach { g ->
                                    FilterChip(
                                        selected = gender == g,
                                        onClick = { gender = g },
                                        label = { Text(g.label) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                        )
                                    )
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                OutlinedTextField(
                                    value = ageText,
                                    onValueChange = { ageText = it.filter { ch -> ch.isDigit() } },
                                    label = { Text("Age") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = heightText,
                                    onValueChange = { heightText = it },
                                    label = { Text("Height (cm)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                OutlinedTextField(
                                    value = currentWeightText,
                                    onValueChange = { currentWeightText = it },
                                    label = { Text("Current Weight (kg)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = targetWeightText,
                                    onValueChange = { targetWeightText = it },
                                    label = { Text("Target Weight (kg)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                1 -> {
                    IronCard {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text("Fitness Experience", style = MaterialTheme.typography.titleLarge)
                            ExperienceLevel.entries.forEach { exp ->
                                val selected = experience == exp
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                            else MaterialTheme.colorScheme.surfaceVariant
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                        .clickable { experience = exp }
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(exp.label, style = MaterialTheme.typography.titleMedium)
                                        Text(exp.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    if (selected) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = "Selected", tint = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }

                            Spacer(Modifier.height(4.dp))
                            Text("Main Fitness Goal", style = MaterialTheme.typography.titleLarge)
                            FitnessGoalType.entries.forEach { goal ->
                                val selected = mainGoal == goal
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                            else MaterialTheme.colorScheme.surfaceVariant
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                        .clickable { mainGoal = goal }
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(goal.label, style = MaterialTheme.typography.titleMedium)
                                        Text(goal.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    if (selected) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = "Selected", tint = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    IronCard {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text("Weekly Schedule & Activity", style = MaterialTheme.typography.titleLarge)

                            Text("Workouts per week: $workoutsPerWeek days", style = MaterialTheme.typography.titleSmall)
                            Slider(
                                value = workoutsPerWeek.toFloat(),
                                onValueChange = { workoutsPerWeek = it.toInt() },
                                valueRange = 1f..7f,
                                steps = 5
                            )

                            Text("Preferred workout duration: $preferredMinutes min", style = MaterialTheme.typography.titleSmall)
                            Slider(
                                value = preferredMinutes.toFloat(),
                                onValueChange = { preferredMinutes = (it.toInt() / 5) * 5 },
                                valueRange = 20f..120f
                            )

                            Text("Daily Activity Level", style = MaterialTheme.typography.titleSmall)
                            ActivityLevel.entries.forEach { lvl ->
                                val selected = activityLevel == lvl
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                            else MaterialTheme.colorScheme.surfaceVariant
                                        )
                                        .border(
                                            1.dp,
                                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                            RoundedCornerShape(12.dp)
                                        )
                                        .clickable { activityLevel = lvl }
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${lvl.label} (${lvl.multiplier}×)", style = MaterialTheme.typography.titleSmall)
                                        Text(lvl.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    if (selected) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = "Selected", tint = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }

                            Text("Preferred Units", style = MaterialTheme.typography.titleSmall)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MeasurementUnit.entries.forEach { unit ->
                                    FilterChip(
                                        selected = preferredUnit == unit,
                                        onClick = { preferredUnit = unit },
                                        label = { Text(unit.label) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                else -> {
                    IronCard {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("Initial Estimated Targets", style = MaterialTheme.typography.titleLarge)
                            Text(
                                "All metabolic numbers below are scientific reference estimates based on your inputs and can be adjusted anytime.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            MetricSummaryRow("BMI", "${previewTargets.bmiResult.bmi} (${previewTargets.bmiResult.category})", "Screening range 18.5–24.9; does not measure muscle mass directly.")
                            MetricSummaryRow("BMR (Mifflin-St Jeor)", "${previewTargets.bmrEstimate} kcal/day", "Estimated resting energy burn at complete rest.")
                            MetricSummaryRow("TDEE Estimate", "${previewTargets.tdeeEstimate} kcal/day", "BMR × ${activityLevel.multiplier} (${activityLevel.label}).")
                            MetricSummaryRow("Daily Calorie Target", "${previewTargets.dailyCalorieTarget} kcal", "Includes ${if (previewTargets.calorieDeltaUsed >= 0) "+${previewTargets.calorieDeltaUsed}" else previewTargets.calorieDeltaUsed} kcal goal adjustment.")

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MacroPill("Protein", "${previewTargets.proteinGrams} g", ProteinColor, Modifier.weight(1f))
                                MacroPill("Carbs", "${previewTargets.carbsGrams} g", CarbsColor, Modifier.weight(1f))
                                MacroPill("Fat", "${previewTargets.fatGrams} g", FatColor, Modifier.weight(1f))
                                MacroPill("Water", "${previewTargets.recommendedWaterMl} ml", WaterColor, Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // Navigation Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (step > 0) {
                OutlinedButton(
                    onClick = { step -= 1 },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Back")
                }
            } else {
                OutlinedButton(
                    onClick = onLoadDemoMode,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("onboarding_demo_button")
                ) {
                    Text("Demo Mode")
                }
            }

            Button(
                onClick = {
                    if (step < 3) {
                        step += 1
                    } else {
                        onComplete(
                            UserProfile(
                                id = 1,
                                fullName = fullName.trim().ifBlank { "Athlete" },
                                gender = gender.name,
                                age = age,
                                heightCm = heightCm,
                                currentWeightKg = weightKg,
                                targetWeightKg = targetWeightKg,
                                experienceLevel = experience.name,
                                mainGoal = mainGoal.name,
                                workoutsPerWeek = workoutsPerWeek,
                                activityLevel = activityLevel.name,
                                preferredWorkoutMinutes = preferredMinutes,
                                preferredUnit = preferredUnit.name,
                                onboardingCompleted = true
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .weight(1.3f)
                    .height(52.dp)
                    .testTag("onboarding_next_button")
            ) {
                Text(if (step < 3) "Continue" else "Start IronTrack")
                Spacer(Modifier.width(6.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
            }
        }
    }
}

@Composable
private fun MetricSummaryRow(title: String, value: String, explanation: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(
                text = value,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(explanation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun MacroPill(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.14f))
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = color)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
