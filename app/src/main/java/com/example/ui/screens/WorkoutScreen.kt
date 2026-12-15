package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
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
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.entity.Exercise
import com.example.data.local.entity.Workout
import com.example.data.local.entity.WorkoutExercise
import com.example.data.local.entity.WorkoutSet
import com.example.domain.EthiopianCalendarConverter
import com.example.ui.IronTrackUiState
import com.example.ui.components.IronCard
import com.example.ui.components.SectionTitle
import com.example.ui.components.WorkoutImageThumbnail
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ProteinColor
import java.io.File
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutScreen(
    state: IronTrackUiState,
    elapsedSeconds: Int,
    restRemainingSeconds: Int,
    isRestRunning: Boolean,
    onStartWorkout: (String, List<Exercise>) -> Unit,
    onAddExerciseToActive: (Exercise, Int, Int, Double) -> Unit,
    onLogSet: (WorkoutExercise, Int, Int, Double) -> Unit,
    onDeleteSet: (WorkoutSet) -> Unit,
    onFinishWorkout: (String) -> Unit,
    onDeleteWorkout: (Workout) -> Unit,
    onToggleRest: () -> Unit,
    onAdjustRest: (Int) -> Unit,
    onSkipRest: () -> Unit,
    onAddCategory: (String) -> Unit,
    onSaveExercise: (Exercise, Uri?) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSubTab by remember { mutableIntStateOf(0) }
    var showBuilderSheet by remember { mutableStateOf(false) }
    var showAddExerciseToActive by remember { mutableStateOf(false) }
    var showCreateExerciseDialog by remember { mutableStateOf(false) }
    var showCreateCategoryDialog by remember { mutableStateOf(false) }
    var selectedExerciseDetail by remember { mutableStateOf<Exercise?>(null) }

    val activeWorkout = state.workout.activeWorkout

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TabRow(
            selectedTabIndex = selectedSubTab,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Tab(
                selected = selectedSubTab == 0,
                onClick = { selectedSubTab = 0 },
                text = { Text(if (activeWorkout != null) "Active" else "Train") }
            )
            Tab(
                selected = selectedSubTab == 1,
                onClick = { selectedSubTab = 1 },
                text = { Text("Library") }
            )
            Tab(
                selected = selectedSubTab == 2,
                onClick = { selectedSubTab = 2 },
                text = { Text("History") }
            )
        }

        when (selectedSubTab) {
            0 -> {
                if (activeWorkout != null) {
                    ActiveWorkoutView(
                        state = state,
                        activeWorkout = activeWorkout,
                        elapsedSeconds = elapsedSeconds,
                        restRemainingSeconds = restRemainingSeconds,
                        isRestRunning = isRestRunning,
                        onLogSet = onLogSet,
                        onDeleteSet = onDeleteSet,
                        onAddExercise = { showAddExerciseToActive = true },
                        onFinishWorkout = onFinishWorkout,
                        onToggleRest = onToggleRest,
                        onAdjustRest = onAdjustRest,
                        onSkipRest = onSkipRest
                    )
                } else {
                    WorkoutDashboardView(
                        state = state,
                        onOpenBuilder = { showBuilderSheet = true },
                        onQuickStartSplit = { title, catFilter ->
                            val picks = state.workout.exercises.filter { it.category in catFilter }.take(4)
                            onStartWorkout(title, picks)
                        }
                    )
                }
            }

            1 -> {
                ExerciseLibraryView(
                    state = state,
                    onSelectExercise = { selectedExerciseDetail = it },
                    onAddCategory = { showCreateCategoryDialog = true },
                    onAddExercise = { showCreateExerciseDialog = true }
                )
            }

            else -> {
                WorkoutHistoryView(
                    state = state,
                    onDeleteWorkout = onDeleteWorkout
                )
            }
        }
    }

    if (showBuilderSheet) {
        ModalBottomSheet(
            onDismissRequest = { showBuilderSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            CreateWorkoutSheetContent(
                exercises = state.workout.exercises,
                categories = state.workout.categories.map { it.name },
                onStart = { title, selected ->
                    onStartWorkout(title, selected)
                    showBuilderSheet = false
                }
            )
        }
    }

    if (showAddExerciseToActive) {
        ModalBottomSheet(
            onDismissRequest = { showAddExerciseToActive = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            AddSingleExerciseSheet(
                exercises = state.workout.exercises,
                onPick = { ex ->
                    onAddExerciseToActive(ex, ex.defaultSets, ex.defaultReps, ex.defaultWeightKg)
                    showAddExerciseToActive = false
                }
            )
        }
    }

    if (showCreateCategoryDialog) {
        var catName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateCategoryDialog = false },
            title = { Text("Create Workout Category") },
            text = {
                OutlinedTextField(
                    value = catName,
                    onValueChange = { catName = it },
                    label = { Text("Category Name (e.g. Kettlebells)") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (catName.isNotBlank()) {
                        onAddCategory(catName)
                        showCreateCategoryDialog = false
                    }
                }) { Text("Create") }
            },
            dismissButton = { TextButton(onClick = { showCreateCategoryDialog = false }) { Text("Cancel") } }
        )
    }

    if (showCreateExerciseDialog) {
        CreateExerciseDialog(
            categories = state.workout.categories.map { it.name },
            onDismiss = { showCreateExerciseDialog = false },
            onSave = { ex, photoUri ->
                onSaveExercise(ex, photoUri)
                showCreateExerciseDialog = false
            }
        )
    }

    selectedExerciseDetail?.let { ex ->
        val pr = state.workout.personalRecords[ex.name]
        val customFile = remember(ex.imagePath) { ex.imagePath?.let(::File)?.takeIf { it.exists() } }
        val fallbackBanner = when (ex.category.lowercase()) {
            "chest", "back", "legs", "shoulders" -> R.drawable.img_workout_banner
            "biceps", "triceps", "forearms" -> R.drawable.img_hero_strength
            else -> R.drawable.img_empty_workout
        }
        AlertDialog(
            onDismissRequest = { selectedExerciseDetail = null },
            title = { Text(ex.name) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (customFile != null) {
                        AsyncImage(
                            model = customFile,
                            contentDescription = "${ex.name} photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                    } else {
                        Image(
                            painter = painterResource(id = fallbackBanner),
                            contentDescription = "${ex.name} illustration",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                    }
                    Text("Category: ${ex.category}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Text("Target Muscle: ${ex.targetMuscle}", style = MaterialTheme.typography.bodyMedium)
                    Text("Equipment: ${ex.equipment}", style = MaterialTheme.typography.bodyMedium)
                    Text("Defaults: ${ex.defaultSets} sets × ${ex.defaultReps} reps @ ${ex.defaultWeightKg} kg • Rest ${ex.defaultRestSeconds}s", style = MaterialTheme.typography.bodySmall)
                    Text(ex.instructions, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (pr != null) {
                        Text(
                            text = "Personal Record: ${pr.weightKg} kg × ${pr.reps} reps",
                            fontFamily = JetBrainsMonoFontFamily,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedExerciseDetail = null }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun WorkoutDashboardView(
    state: IronTrackUiState,
    onOpenBuilder: () -> Unit,
    onQuickStartSplit: (String, Set<String>) -> Unit
) {
    val completed = state.workout.workouts.filter { it.isCompleted }
    val planned = state.profile?.workoutsPerWeek ?: 4

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            IronCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(144.dp)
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
                                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.82f))
                                    )
                                )
                                .padding(12.dp),
                            contentAlignment = Alignment.BottomStart
                        ) {
                            Column {
                                Text(
                                    text = "STRENGTH & HYPERTROPHY",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Track Sets, Progressive Overload & PRs",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Workout Command", style = MaterialTheme.typography.headlineSmall)
                            Text(
                                text = "${state.workout.completedThisWeek} of $planned weekly workouts completed",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Button(
                            onClick = onOpenBuilder,
                            modifier = Modifier.testTag("build_workout_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("New Workout")
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatBadge("Completed", "${completed.size}", Modifier.weight(1f))
                        StatBadge("Total Time", "${state.workout.totalTrainingMinutes}m", Modifier.weight(1f))
                        StatBadge("Total Sets", "${state.workout.totalCompletedSets}", Modifier.weight(1f))
                    }
                }
            }
        }

        // Quick-Start Templates
        item {
            IronCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionTitle("Quick-Start Splits", "Tap to launch a ready session")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledTonalButton(
                            onClick = { onQuickStartSplit("Push (Chest & Shoulders)", setOf("Chest", "Shoulders", "Triceps")) },
                            modifier = Modifier.weight(1f)
                        ) { Text("Push Day") }
                        FilledTonalButton(
                            onClick = { onQuickStartSplit("Pull (Back & Biceps)", setOf("Back", "Biceps", "Forearms")) },
                            modifier = Modifier.weight(1f)
                        ) { Text("Pull Day") }
                        FilledTonalButton(
                            onClick = { onQuickStartSplit("Legs & Core", setOf("Legs", "Abs")) },
                            modifier = Modifier.weight(1f)
                        ) { Text("Legs & Abs") }
                    }
                }
            }
        }

        // Personal Records
        item {
            IronCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionTitle("Personal Records", "Best logged set per movement")
                    if (state.workout.personalRecords.isEmpty()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_empty_workout),
                            contentDescription = "Empty workout illustration",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Text(
                            text = "Complete sets in a workout to automatically record your PRs and progressive overload.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        state.workout.personalRecords.entries.take(6).forEach { (name, set) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(name, style = MaterialTheme.typography.titleSmall)
                                }
                                Text(
                                    text = "${set.weightKg} kg × ${set.reps}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveWorkoutView(
    state: IronTrackUiState,
    activeWorkout: Workout,
    elapsedSeconds: Int,
    restRemainingSeconds: Int,
    isRestRunning: Boolean,
    onLogSet: (WorkoutExercise, Int, Int, Double) -> Unit,
    onDeleteSet: (WorkoutSet) -> Unit,
    onAddExercise: () -> Unit,
    onFinishWorkout: (String) -> Unit,
    onToggleRest: () -> Unit,
    onAdjustRest: (Int) -> Unit,
    onSkipRest: () -> Unit
) {
    var workoutNotes by remember { mutableStateOf("") }
    var showFinishConfirm by remember { mutableStateOf(false) }

    val mins = elapsedSeconds / 60
    val secs = elapsedSeconds % 60
    val elapsedFormatted = String.format("%02d:%02d", mins, secs)

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Active Session Header + Rest Timer
        item {
            IronCard(borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(activeWorkout.title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                            Text("Elapsed: $elapsedFormatted • ${state.workout.activeSets.size} sets logged", fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp)
                        }
                        Button(
                            onClick = { showFinishConfirm = true },
                            modifier = Modifier.testTag("finish_workout_button")
                        ) {
                            Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Finish")
                        }
                    }

                    // Rest Timer Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            val rMin = restRemainingSeconds / 60
                            val rSec = restRemainingSeconds % 60
                            Text(
                                text = "Rest: ${String.format("%02d:%02d", rMin, rSec)}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = if (restRemainingSeconds > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            IconButton(onClick = onToggleRest) {
                                Icon(if (isRestRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow, contentDescription = "Toggle rest")
                            }
                            TextButton(onClick = { onAdjustRest(15) }) { Text("+15s") }
                            IconButton(onClick = onSkipRest) {
                                Icon(Icons.Filled.SkipNext, contentDescription = "Skip rest")
                            }
                        }
                    }
                }
            }
        }

        // Exercise Cards
        items(state.workout.activeExercises, key = { it.id }) { we ->
            val setsForEx = state.workout.activeSets.filter { it.workoutExerciseId == we.id }
            val overload = state.workout.activeOverloadMap[we.exerciseName]
            val libraryExercise = state.workout.exercises.firstOrNull { it.id == we.exerciseId }

            var weightInput by remember(we.id, setsForEx.size) {
                mutableStateOf((setsForEx.lastOrNull()?.weightKg ?: we.targetWeightKg).toString())
            }
            var repsInput by remember(we.id, setsForEx.size) {
                mutableStateOf((setsForEx.lastOrNull()?.reps ?: we.targetReps).toString())
            }

            IronCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        WorkoutImageThumbnail(
                            imagePath = libraryExercise?.imagePath,
                            category = libraryExercise?.category ?: "Strength",
                            contentDescription = "${we.exerciseName} image",
                            size = 48.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(we.exerciseName, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Target: ${we.targetSets} × ${we.targetReps} @ ${we.targetWeightKg} kg • Rest ${we.restSeconds}s",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (overload != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.TrendingUp, contentDescription = null, tint = ProteinColor, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(overload.summary, style = MaterialTheme.typography.bodySmall, color = ProteinColor)
                        }
                    }

                    setsForEx.forEach { set ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Set ${set.setNumber}: ${set.weightKg} kg × ${set.reps} reps",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 13.sp
                            )
                            IconButton(onClick = { onDeleteSet(set) }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete set", modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = weightInput,
                            onValueChange = { weightInput = it },
                            label = { Text("kg") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = repsInput,
                            onValueChange = { repsInput = it.filter { c -> c.isDigit() } },
                            label = { Text("Reps") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                val w = weightInput.toDoubleOrNull() ?: 0.0
                                val r = repsInput.toIntOrNull() ?: we.targetReps
                                onLogSet(we, setsForEx.size + 1, r, w)
                            },
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("log_set_${we.id}")
                        ) {
                            Text("Log Set")
                        }
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onAddExercise,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Add Exercise to Session")
            }
        }
    }

    if (showFinishConfirm) {
        AlertDialog(
            onDismissRequest = { showFinishConfirm = false },
            title = { Text("Finish & Save Workout?") },
            text = {
                OutlinedTextField(
                    value = workoutNotes,
                    onValueChange = { workoutNotes = it },
                    label = { Text("Session notes (optional)") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onFinishWorkout(workoutNotes)
                    showFinishConfirm = false
                }) { Text("Save Workout") }
            },
            dismissButton = { TextButton(onClick = { showFinishConfirm = false }) { Text("Keep Training") } }
        )
    }
}

@Composable
private fun ExerciseLibraryView(
    state: IronTrackUiState,
    onSelectExercise: (Exercise) -> Unit,
    onAddCategory: () -> Unit,
    onAddExercise: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }

    val categories = listOf("All") + state.workout.categories.map { it.name }
    val filtered = remember(state.workout.exercises, query, selectedCategory) {
        state.workout.exercises.filter { ex ->
            (selectedCategory == "All" || ex.category.equals(selectedCategory, ignoreCase = true)) &&
                (query.isBlank() || ex.name.contains(query, ignoreCase = true) || ex.targetMuscle.contains(query, ignoreCase = true))
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                placeholder = { Text("Search exercises or muscles...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) }
                    )
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onAddCategory, modifier = Modifier.weight(1f)) {
                    Text("+ Category")
                }
                Button(onClick = onAddExercise, modifier = Modifier.weight(1f)) {
                    Text("+ Custom Exercise")
                }
            }
        }
        items(filtered, key = { it.id }) { ex ->
            IronCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectExercise(ex) }
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    WorkoutImageThumbnail(
                        imagePath = ex.imagePath,
                        category = ex.category,
                        contentDescription = "${ex.name} image",
                        size = 54.dp
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(ex.name, style = MaterialTheme.typography.titleMedium)
                        Text("${ex.category} • ${ex.equipment}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        Text(ex.targetMuscle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(
                        text = "${ex.defaultSets}×${ex.defaultReps}",
                        fontFamily = JetBrainsMonoFontFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun WorkoutHistoryView(
    state: IronTrackUiState,
    onDeleteWorkout: (Workout) -> Unit
) {
    val completed = state.workout.workouts.filter { it.isCompleted }
    if (completed.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Text(
                text = "No completed workouts yet. Start a workout in the Train tab to build your history.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(completed, key = { it.id }) { workout ->
            val sets = state.workout.allSets.filter { it.workoutId == workout.id && it.isCompleted }
            val byEx = sets.groupBy { it.exerciseName }
            val dateFormatted = EthiopianCalendarConverter.formatDateKey(workout.dateKey, state.calendarSystem)

            IronCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(workout.title, style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = "$dateFormatted • ${workout.durationSeconds / 60} min • ${workout.totalSets} sets • ${workout.totalVolumeKg.roundToInt()} kg vol",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = { onDeleteWorkout(workout) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete workout")
                        }
                    }

                    byEx.forEach { (exName, exSets) ->
                        val best = exSets.maxByOrNull { it.weightKg * it.reps }
                        Text(
                            text = "• $exName: ${exSets.size} sets (best ${best?.weightKg ?: 0.0} kg × ${best?.reps ?: 0})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateWorkoutSheetContent(
    exercises: List<Exercise>,
    categories: List<String>,
    onStart: (String, List<Exercise>) -> Unit
) {
    var title by remember { mutableStateOf("Strength Training") }
    var selectedCategory by remember { mutableStateOf("All") }
    val selectedList = remember { mutableStateListOf<Exercise>() }

    val filtered = remember(exercises, selectedCategory) {
        if (selectedCategory == "All") exercises else exercises.filter { it.category == selectedCategory }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Build Custom Workout", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Workout Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            (listOf("All") + categories).forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.height(270.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(filtered, key = { it.id }) { ex ->
                val isSelected = selectedList.any { it.id == ex.id }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                        .border(
                            1.dp,
                            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                            RoundedCornerShape(12.dp)
                        )
                        .clickable {
                            if (isSelected) selectedList.removeAll { it.id == ex.id } else selectedList.add(ex)
                        }
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    WorkoutImageThumbnail(
                        imagePath = ex.imagePath,
                        category = ex.category,
                        contentDescription = "${ex.name} image",
                        size = 42.dp
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(ex.name, style = MaterialTheme.typography.titleSmall)
                        Text("${ex.category} • ${ex.defaultSets}×${ex.defaultReps}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (isSelected) Icon(Icons.Filled.Check, contentDescription = "Selected", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }

        Button(
            onClick = {
                if (selectedList.isNotEmpty()) {
                    onStart(title.trim().ifBlank { "Strength Session" }, selectedList.toList())
                }
            },
            enabled = selectedList.isNotEmpty(),
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text("Start Workout (${selectedList.size} exercises)")
        }
    }
}

@Composable
private fun AddSingleExerciseSheet(
    exercises: List<Exercise>,
    onPick: (Exercise) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Add Exercise", style = MaterialTheme.typography.titleLarge)
        LazyColumn(modifier = Modifier.height(340.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(exercises, key = { it.id }) { ex ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable { onPick(ex) }
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        WorkoutImageThumbnail(
                            imagePath = ex.imagePath,
                            category = ex.category,
                            contentDescription = "${ex.name} image",
                            size = 40.dp
                        )
                        Text(ex.name, style = MaterialTheme.typography.titleSmall)
                    }
                    Text(ex.category, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
private fun CreateExerciseDialog(
    categories: List<String>,
    onDismiss: () -> Unit,
    onSave: (Exercise, Uri?) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(categories.firstOrNull() ?: "Chest") }
    var muscle by remember { mutableStateOf("") }
    var equipment by remember { mutableStateOf("Dumbbells") }
    var setsText by remember { mutableStateOf("3") }
    var repsText by remember { mutableStateOf("10") }
    var weightText by remember { mutableStateOf("20") }
    var restText by remember { mutableStateOf("90") }
    var pickedPhotoUri by remember { mutableStateOf<Uri?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pickedPhotoUri = uri
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Custom Exercise") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (pickedPhotoUri != null) {
                        AsyncImage(
                            model = pickedPhotoUri,
                            contentDescription = "Selected workout image",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                    } else {
                        WorkoutImageThumbnail(
                            imagePath = null,
                            category = category,
                            contentDescription = "Workout image preview",
                            size = 56.dp
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (pickedPhotoUri != null) "Change Photo" else "Workout Image")
                    }
                }
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Exercise Name") }, singleLine = true)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    categories.forEach { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                    }
                }
                OutlinedTextField(value = muscle, onValueChange = { muscle = it }, label = { Text("Target Muscle") }, singleLine = true)
                OutlinedTextField(value = equipment, onValueChange = { equipment = it }, label = { Text("Equipment") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = setsText, onValueChange = { setsText = it }, label = { Text("Sets") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = repsText, onValueChange = { repsText = it }, label = { Text("Reps") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = weightText, onValueChange = { weightText = it }, label = { Text("kg") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = restText, onValueChange = { restText = it }, label = { Text("Rest (seconds)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
            }
        },
        confirmButton = {
            Button(onClick = {
                if (name.isBlank()) return@Button
                onSave(
                    Exercise(
                        name = name.trim(),
                        category = category,
                        targetMuscle = muscle.trim().ifBlank { category },
                        equipment = equipment.trim().ifBlank { "Gym Equipment" },
                        instructions = "Custom exercise added by user.",
                        defaultSets = setsText.toIntOrNull() ?: 3,
                        defaultReps = repsText.toIntOrNull() ?: 10,
                        defaultWeightKg = weightText.toDoubleOrNull() ?: 0.0,
                        defaultRestSeconds = restText.toIntOrNull() ?: 90,
                        isCustom = true
                    ),
                    pickedPhotoUri
                )
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
