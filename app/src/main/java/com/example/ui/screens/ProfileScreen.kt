package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.local.entity.UserProfile
import com.example.data.local.entity.UserSettings
import com.example.domain.ActivityLevel
import com.example.domain.CalendarSystem
import com.example.domain.FitnessGoalType
import com.example.domain.MeasurementUnit
import com.example.ui.IronTrackUiState
import com.example.ui.components.IronCard
import com.example.ui.components.SectionTitle
import com.example.ui.theme.DangerColor
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun ProfileScreen(
    state: IronTrackUiState,
    onSaveProfile: (UserProfile, Boolean) -> Unit,
    onUpdateSettings: (UserSettings) -> Unit,
    onOpenCalculator: () -> Unit,
    onOpenCalendar: () -> Unit,
    onExportCsv: () -> Unit,
    onBackupLocally: () -> Unit,
    onExportBackupJson: () -> Unit,
    onRestoreLatestBackup: () -> Unit,
    onRestoreFromUri: (Uri) -> Unit,
    onToggleDemoMode: (Boolean) -> Unit,
    onResetAllData: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val profile = state.profile
    val settings = state.settings
    val targets = state.targets

    var showEditProfile by remember { mutableStateOf(false) }
    var showMacroOverrides by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var pendingNotificationAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            pendingNotificationAction?.invoke()
        }
        pendingNotificationAction = null
    }

    val restoreFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let { onRestoreFromUri(it) }
    }

    fun withNotificationPermission(action: () -> Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
                action()
            } else {
                pendingNotificationAction = action
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            action()
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Profile Overview
        item {
            IronCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(profile?.fullName?.ifBlank { "Athlete" } ?: "Athlete", style = MaterialTheme.typography.headlineMedium)
                            val goalLabel = runCatching { FitnessGoalType.valueOf(profile?.mainGoal ?: "") }.getOrNull()?.label ?: "Muscle Gain"
                            Text(
                                text = "$goalLabel • ${profile?.currentWeightKg ?: 70.0} kg → ${profile?.targetWeightKg ?: 75.0} kg",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        OutlinedButton(
                            onClick = { showEditProfile = true },
                            modifier = Modifier.testTag("edit_profile_button")
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Edit")
                        }
                    }

                    if (targets != null) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatBadge("BMI", "${targets.bmiResult.bmi}", Modifier.weight(1f))
                            StatBadge("BMR", "${targets.bmrEstimate}", Modifier.weight(1f))
                            StatBadge("TDEE", "${targets.tdeeEstimate}", Modifier.weight(1f))
                            StatBadge("Target", "${targets.dailyCalorieTarget}", Modifier.weight(1f))
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onOpenCalculator, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.Calculate, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Calculator")
                        }
                        OutlinedButton(onClick = onOpenCalendar, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.CalendarMonth, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Calendar")
                        }
                    }
                    OutlinedButton(onClick = { showMacroOverrides = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("Customize Calorie, Macro & Water Targets")
                    }
                }
            }
        }

        // App Preferences
        item {
            IronCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionTitle("Preferences", "Instant local UI & unit settings")

                    SettingSwitchRow(
                        title = "Dark Theme",
                        subtitle = "Default deep black & electric green theme",
                        checked = settings.darkTheme,
                        onCheckedChange = { onUpdateSettings(settings.copy(darkTheme = it)) }
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Calendar Display", style = MaterialTheme.typography.titleSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CalendarSystem.entries.forEach { cal ->
                                FilterChip(
                                    selected = settings.calendarSystem == cal.name,
                                    onClick = { onUpdateSettings(settings.copy(calendarSystem = cal.name)) },
                                    label = { Text(cal.label) }
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Measurement Units", style = MaterialTheme.typography.titleSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MeasurementUnit.entries.forEach { unit ->
                                FilterChip(
                                    selected = settings.measurementUnit == unit.name,
                                    onClick = { onUpdateSettings(settings.copy(measurementUnit = unit.name)) },
                                    label = { Text(unit.label) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Notifications & Reminders
        item {
            IronCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionTitle("Local Notifications & Reminders", "Optional offline device alerts")
                    ReminderToggleRow(
                        label = "Workout Time",
                        hour = settings.workoutReminderHour,
                        minute = settings.workoutReminderMinute,
                        enabled = settings.workoutReminderEnabled,
                        onToggle = { enable ->
                            if (enable) withNotificationPermission { onUpdateSettings(settings.copy(workoutReminderEnabled = true)) }
                            else onUpdateSettings(settings.copy(workoutReminderEnabled = false))
                        },
                        onTimeChange = { h, m -> onUpdateSettings(settings.copy(workoutReminderHour = h, workoutReminderMinute = m)) }
                    )
                    ReminderToggleRow(
                        label = "Meal Tracking",
                        hour = settings.mealReminderHour,
                        minute = settings.mealReminderMinute,
                        enabled = settings.mealReminderEnabled,
                        onToggle = { enable ->
                            if (enable) withNotificationPermission { onUpdateSettings(settings.copy(mealReminderEnabled = true)) }
                            else onUpdateSettings(settings.copy(mealReminderEnabled = false))
                        },
                        onTimeChange = { h, m -> onUpdateSettings(settings.copy(mealReminderHour = h, mealReminderMinute = m)) }
                    )
                    ReminderToggleRow(
                        label = "Water Intake",
                        hour = settings.waterReminderHour,
                        minute = settings.waterReminderMinute,
                        enabled = settings.waterReminderEnabled,
                        onToggle = { enable ->
                            if (enable) withNotificationPermission { onUpdateSettings(settings.copy(waterReminderEnabled = true)) }
                            else onUpdateSettings(settings.copy(waterReminderEnabled = false))
                        },
                        onTimeChange = { h, m -> onUpdateSettings(settings.copy(waterReminderHour = h, waterReminderMinute = m)) }
                    )
                    ReminderToggleRow(
                        label = "Weight Measurement",
                        hour = settings.weightReminderHour,
                        minute = settings.weightReminderMinute,
                        enabled = settings.weightReminderEnabled,
                        onToggle = { enable ->
                            if (enable) withNotificationPermission { onUpdateSettings(settings.copy(weightReminderEnabled = true)) }
                            else onUpdateSettings(settings.copy(weightReminderEnabled = false))
                        },
                        onTimeChange = { h, m -> onUpdateSettings(settings.copy(weightReminderHour = h, weightReminderMinute = m)) }
                    )
                    ReminderToggleRow(
                        label = "Sleep Schedule",
                        hour = settings.sleepReminderHour,
                        minute = settings.sleepReminderMinute,
                        enabled = settings.sleepReminderEnabled,
                        onToggle = { enable ->
                            if (enable) withNotificationPermission { onUpdateSettings(settings.copy(sleepReminderEnabled = true)) }
                            else onUpdateSettings(settings.copy(sleepReminderEnabled = false))
                        },
                        onTimeChange = { h, m -> onUpdateSettings(settings.copy(sleepReminderHour = h, sleepReminderMinute = m)) }
                    )
                }
            }
        }

        // Data Management & Demo Mode
        item {
            IronCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionTitle("Data Management", "100% local exports, backup & restore")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onExportCsv, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.Download, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Export CSV")
                        }
                        OutlinedButton(onClick = onBackupLocally, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.Backup, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Save Backup")
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onExportBackupJson, modifier = Modifier.weight(1f)) {
                            Text("Share JSON")
                        }
                        OutlinedButton(onClick = onRestoreLatestBackup, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.Restore, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Restore Local")
                        }
                    }
                    OutlinedButton(
                        onClick = { restoreFileLauncher.launch(arrayOf("application/json", "*/*")) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Restore Backup from File...")
                    }

                    SettingSwitchRow(
                        title = "Optional Demo Mode",
                        subtitle = "Populate sample 2-week training & food logs to explore charts",
                        checked = settings.demoModeEnabled,
                        onCheckedChange = onToggleDemoMode
                    )

                    Button(
                        onClick = { showResetConfirm = true },
                        colors = ButtonDefaults.buttonColors(containerColor = DangerColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reset_all_data_button")
                    ) {
                        Icon(Icons.Filled.DeleteForever, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Reset All Application Data")
                    }
                }
            }
        }
    }

    if (showEditProfile && profile != null) {
        EditProfileDialog(
            profile = profile,
            onDismiss = { showEditProfile = false },
            onSave = { updated ->
                onSaveProfile(updated, updated.currentWeightKg != profile.currentWeightKg)
                showEditProfile = false
            }
        )
    }

    if (showMacroOverrides && profile != null) {
        MacroOverrideDialog(
            profile = profile,
            targets = targets,
            onDismiss = { showMacroOverrides = false },
            onSave = { updated ->
                onSaveProfile(updated, false)
                showMacroOverrides = false
            }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset All Data?") },
            text = { Text("This permanently deletes all local workouts, food logs, body measurements, weight history, progress photos, and profile settings.") },
            confirmButton = {
                Button(
                    onClick = {
                        onResetAllData()
                        showResetConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerColor)
                ) { Text("Confirm Reset") }
            },
            dismissButton = { TextButton(onClick = { showResetConfirm = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun ReminderToggleRow(
    label: String,
    hour: Int,
    minute: Int,
    enabled: Boolean,
    onToggle: (Boolean) -> Unit,
    onTimeChange: (Int, Int) -> Unit
) {
    var showTimeDialog by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).clickable { showTimeDialog = true }) {
            Text(label, style = MaterialTheme.typography.titleSmall)
            Text(
                text = String.format("%02d:%02d (tap to change)", hour, minute),
                fontFamily = JetBrainsMonoFontFamily,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Switch(checked = enabled, onCheckedChange = onToggle)
    }

    if (showTimeDialog) {
        var hText by remember { mutableStateOf(hour.toString()) }
        var mText by remember { mutableStateOf(minute.toString()) }
        AlertDialog(
            onDismissRequest = { showTimeDialog = false },
            title = { Text("$label Time") },
            text = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = hText,
                        onValueChange = { hText = it.filter { c -> c.isDigit() } },
                        label = { Text("Hour (0-23)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = mText,
                        onValueChange = { mText = it.filter { c -> c.isDigit() } },
                        label = { Text("Min (0-59)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val h = (hText.toIntOrNull() ?: hour).coerceIn(0, 23)
                    val m = (mText.toIntOrNull() ?: minute).coerceIn(0, 59)
                    onTimeChange(h, m)
                    showTimeDialog = false
                }) { Text("Set") }
            },
            dismissButton = { TextButton(onClick = { showTimeDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun EditProfileDialog(
    profile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (UserProfile) -> Unit
) {
    var name by remember { mutableStateOf(profile.fullName) }
    var age by remember { mutableStateOf(profile.age.toString()) }
    var height by remember { mutableStateOf(profile.heightCm.toString()) }
    var weight by remember { mutableStateOf(profile.currentWeightKg.toString()) }
    var targetWeight by remember { mutableStateOf(profile.targetWeightKg.toString()) }
    var workoutsPerWeek by remember { mutableStateOf(profile.workoutsPerWeek.toString()) }
    var goal by remember { mutableStateOf(runCatching { FitnessGoalType.valueOf(profile.mainGoal) }.getOrDefault(FitnessGoalType.MUSCLE_GAIN)) }
    var activity by remember { mutableStateOf(runCatching { ActivityLevel.valueOf(profile.activityLevel) }.getOrDefault(ActivityLevel.MODERATELY_ACTIVE)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Profile") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = age, onValueChange = { age = it.filter { c -> c.isDigit() } }, label = { Text("Age") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = height, onValueChange = { height = it }, label = { Text("Height (cm)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = weight, onValueChange = { weight = it }, label = { Text("Weight (kg)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = targetWeight, onValueChange = { targetWeight = it }, label = { Text("Target (kg)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = workoutsPerWeek, onValueChange = { workoutsPerWeek = it.filter { c -> c.isDigit() } }, label = { Text("Workouts / week") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                Text("Fitness Goal", style = MaterialTheme.typography.labelMedium)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FitnessGoalType.entries.forEach { g ->
                        FilterChip(selected = goal == g, onClick = { goal = g }, label = { Text(g.label) })
                    }
                }
                Text("Activity Level", style = MaterialTheme.typography.labelMedium)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ActivityLevel.entries.forEach { a ->
                        FilterChip(selected = activity == a, onClick = { activity = a }, label = { Text(a.label) })
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(
                    profile.copy(
                        fullName = name.trim().ifBlank { profile.fullName },
                        age = age.toIntOrNull()?.coerceIn(14, 95) ?: profile.age,
                        heightCm = height.toDoubleOrNull()?.coerceIn(100.0, 240.0) ?: profile.heightCm,
                        currentWeightKg = weight.toDoubleOrNull()?.coerceIn(25.0, 260.0) ?: profile.currentWeightKg,
                        targetWeightKg = targetWeight.toDoubleOrNull()?.coerceIn(25.0, 260.0) ?: profile.targetWeightKg,
                        workoutsPerWeek = workoutsPerWeek.toIntOrNull()?.coerceIn(1, 7) ?: profile.workoutsPerWeek,
                        mainGoal = goal.name,
                        activityLevel = activity.name
                    )
                )
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun MacroOverrideDialog(
    profile: UserProfile,
    targets: com.example.domain.MetabolicTargets?,
    onDismiss: () -> Unit,
    onSave: (UserProfile) -> Unit
) {
    var cal by remember { mutableStateOf((profile.dailyCalorieTargetOverride ?: targets?.dailyCalorieTarget ?: 2200).toString()) }
    var prot by remember { mutableStateOf((profile.dailyProteinTargetOverride ?: targets?.proteinGrams ?: 130).toString()) }
    var carb by remember { mutableStateOf((profile.dailyCarbsTargetOverride ?: targets?.carbsGrams ?: 260).toString()) }
    var fat by remember { mutableStateOf((profile.dailyFatTargetOverride ?: targets?.fatGrams ?: 65).toString()) }
    var water by remember { mutableStateOf((profile.dailyWaterTargetMlOverride ?: targets?.recommendedWaterMl ?: 2600).toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Customize Daily Targets") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = cal, onValueChange = { cal = it.filter { c -> c.isDigit() } }, label = { Text("Daily Calories (kcal)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = prot, onValueChange = { prot = it.filter { c -> c.isDigit() } }, label = { Text("Protein (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = carb, onValueChange = { carb = it.filter { c -> c.isDigit() } }, label = { Text("Carbs (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = fat, onValueChange = { fat = it.filter { c -> c.isDigit() } }, label = { Text("Fat (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = water, onValueChange = { water = it.filter { c -> c.isDigit() } }, label = { Text("Water Target (ml)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(
                    profile.copy(
                        dailyCalorieTargetOverride = cal.toIntOrNull(),
                        dailyProteinTargetOverride = prot.toIntOrNull(),
                        dailyCarbsTargetOverride = carb.toIntOrNull(),
                        dailyFatTargetOverride = fat.toIntOrNull(),
                        dailyWaterTargetMlOverride = water.toIntOrNull()
                    )
                )
            }) { Text("Save") }
        },
        dismissButton = {
            Row {
                TextButton(onClick = {
                    onSave(
                        profile.copy(
                            dailyCalorieTargetOverride = null,
                            dailyProteinTargetOverride = null,
                            dailyCarbsTargetOverride = null,
                            dailyFatTargetOverride = null,
                            dailyWaterTargetMlOverride = null
                        )
                    )
                }) { Text("Auto") }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        }
    )
}
