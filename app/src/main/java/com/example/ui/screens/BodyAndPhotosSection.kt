package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.local.entity.BodyMeasurement
import com.example.data.local.entity.ProgressPhoto
import com.example.domain.EthiopianCalendarConverter
import com.example.domain.PhotoCategory
import com.example.ui.IronTrackUiState
import com.example.ui.components.IronCard
import com.example.ui.components.SectionTitle
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ProteinColor
import java.io.File
import kotlin.math.roundToInt

@Composable
fun BodyAndPhotosTabContent(
    state: IronTrackUiState,
    onSaveMeasurement: (BodyMeasurement) -> Unit,
    onDeleteMeasurement: (BodyMeasurement) -> Unit,
    onSavePhoto: (Uri, PhotoCategory, String) -> Unit,
    onDeletePhoto: (ProgressPhoto) -> Unit
) {
    var editingMeasurement by remember { mutableStateOf<BodyMeasurement?>(null) }
    var showAddMeasurement by remember { mutableStateOf(false) }
    var showCompareMeasurements by remember { mutableStateOf(false) }
    var showComparePhotos by remember { mutableStateOf(false) }

    var pendingPhotoCategory by remember { mutableStateOf(PhotoCategory.FRONT) }
    var photoNote by remember { mutableStateOf("") }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                onSavePhoto(uri, pendingPhotoCategory, photoNote.trim())
                photoNote = ""
            }
        }
    )

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Body Measurements Header
        item {
            IronCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionTitle(
                        title = "Body Measurements",
                        subtitle = "Track chest, waist, shoulders, arms, forearms, thighs & neck",
                        trailing = {
                            FilledTonalButton(
                                onClick = { showAddMeasurement = true },
                                modifier = Modifier.testTag("add_measurement_button")
                            ) {
                                Icon(Icons.Filled.Straighten, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("+ Add")
                            }
                        }
                    )
                    if (state.body.measurements.size >= 2) {
                        OutlinedButton(
                            onClick = { showCompareMeasurements = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.CompareArrows, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Compare Two Measurement Dates")
                        }
                    }
                }
            }
        }

        items(state.body.measurements, key = { it.id }) { m ->
            IronCard {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = EthiopianCalendarConverter.formatDateKey(m.dateKey, state.calendarSystem),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row {
                            IconButton(onClick = { editingMeasurement = m }) {
                                Icon(Icons.Filled.Edit, contentDescription = "Edit measurement")
                            }
                            IconButton(onClick = { onDeleteMeasurement(m) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete measurement")
                            }
                        }
                    }
                    val parts = buildList {
                        m.bodyWeightKg?.let { add("Weight ${it}kg") }
                        m.chestCm?.let { add("Chest ${it}cm") }
                        m.waistCm?.let { add("Waist ${it}cm") }
                        m.shouldersCm?.let { add("Shoulders ${it}cm") }
                        m.leftBicepsCm?.let { add("L.Biceps ${it}cm") }
                        m.rightBicepsCm?.let { add("R.Biceps ${it}cm") }
                        m.leftForearmCm?.let { add("L.Forearm ${it}cm") }
                        m.rightForearmCm?.let { add("R.Forearm ${it}cm") }
                        m.thighsCm?.let { add("Thighs ${it}cm") }
                        m.neckCm?.let { add("Neck ${it}cm") }
                    }
                    Text(
                        text = parts.joinToString(" • ").ifEmpty { "No values entered" },
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Progress Photos Section
        item {
            IronCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionTitle(
                        title = "Private Progress Photos",
                        subtitle = "Stored locally inside app storage (zero cloud upload)"
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PhotoCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = pendingPhotoCategory == cat,
                                onClick = { pendingPhotoCategory = cat },
                                label = { Text(cat.label) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = photoNote,
                        onValueChange = { photoNote = it },
                        label = { Text("Photo note (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("add_progress_photo_button")
                        ) {
                            Icon(Icons.Filled.AddAPhoto, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Pick ${pendingPhotoCategory.label} Photo")
                        }
                        if (state.body.photos.size >= 2) {
                            OutlinedButton(
                                onClick = { showComparePhotos = true },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Compare")
                            }
                        }
                    }
                }
            }
        }

        items(state.body.photos, key = { it.id }) { photo ->
            IronCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AsyncImage(
                        model = File(photo.localFilePath),
                        contentDescription = "${photo.category} progress photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(84.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(photo.category, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Text(EthiopianCalendarConverter.formatDateKey(photo.dateKey, state.calendarSystem), style = MaterialTheme.typography.bodySmall)
                        if (photo.note.isNotBlank()) {
                            Text(photo.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    IconButton(onClick = { onDeletePhoto(photo) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete photo")
                    }
                }
            }
        }
    }

    if (showAddMeasurement || editingMeasurement != null) {
        BodyMeasurementEditorDialog(
            existing = editingMeasurement,
            dateKey = editingMeasurement?.dateKey ?: state.selectedDateKey,
            onDismiss = {
                showAddMeasurement = false
                editingMeasurement = null
            },
            onSave = {
                onSaveMeasurement(it)
                showAddMeasurement = false
                editingMeasurement = null
            }
        )
    }

    if (showCompareMeasurements && state.body.measurements.size >= 2) {
        CompareMeasurementsDialog(
            measurements = state.body.measurements,
            calendarSystem = state.calendarSystem,
            onDismiss = { showCompareMeasurements = false }
        )
    }

    if (showComparePhotos && state.body.photos.size >= 2) {
        ComparePhotosDialog(
            photos = state.body.photos,
            calendarSystem = state.calendarSystem,
            onDismiss = { showComparePhotos = false }
        )
    }
}

@Composable
private fun BodyMeasurementEditorDialog(
    existing: BodyMeasurement?,
    dateKey: String,
    onDismiss: () -> Unit,
    onSave: (BodyMeasurement) -> Unit
) {
    var weight by remember { mutableStateOf(existing?.bodyWeightKg?.toString() ?: "") }
    var chest by remember { mutableStateOf(existing?.chestCm?.toString() ?: "") }
    var waist by remember { mutableStateOf(existing?.waistCm?.toString() ?: "") }
    var shoulders by remember { mutableStateOf(existing?.shouldersCm?.toString() ?: "") }
    var lBiceps by remember { mutableStateOf(existing?.leftBicepsCm?.toString() ?: "") }
    var rBiceps by remember { mutableStateOf(existing?.rightBicepsCm?.toString() ?: "") }
    var lForearm by remember { mutableStateOf(existing?.leftForearmCm?.toString() ?: "") }
    var rForearm by remember { mutableStateOf(existing?.rightForearmCm?.toString() ?: "") }
    var thighs by remember { mutableStateOf(existing?.thighsCm?.toString() ?: "") }
    var neck by remember { mutableStateOf(existing?.neckCm?.toString() ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Log Body Measurements" else "Edit Measurements") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MeasureField("Weight (kg)", weight, { weight = it }, Modifier.weight(1f))
                    MeasureField("Chest (cm)", chest, { chest = it }, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MeasureField("Waist (cm)", waist, { waist = it }, Modifier.weight(1f))
                    MeasureField("Shoulders (cm)", shoulders, { shoulders = it }, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MeasureField("L. Biceps (cm)", lBiceps, { lBiceps = it }, Modifier.weight(1f))
                    MeasureField("R. Biceps (cm)", rBiceps, { rBiceps = it }, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MeasureField("L. Forearm", lForearm, { lForearm = it }, Modifier.weight(1f))
                    MeasureField("R. Forearm", rForearm, { rForearm = it }, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MeasureField("Thighs (cm)", thighs, { thighs = it }, Modifier.weight(1f))
                    MeasureField("Neck (cm)", neck, { neck = it }, Modifier.weight(1f))
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(
                    BodyMeasurement(
                        id = existing?.id ?: 0L,
                        dateKey = dateKey,
                        bodyWeightKg = weight.toDoubleOrNull(),
                        chestCm = chest.toDoubleOrNull(),
                        waistCm = waist.toDoubleOrNull(),
                        shouldersCm = shoulders.toDoubleOrNull(),
                        leftBicepsCm = lBiceps.toDoubleOrNull(),
                        rightBicepsCm = rBiceps.toDoubleOrNull(),
                        leftForearmCm = lForearm.toDoubleOrNull(),
                        rightForearmCm = rForearm.toDoubleOrNull(),
                        thighsCm = thighs.toDoubleOrNull(),
                        neckCm = neck.toDoubleOrNull()
                    )
                )
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun MeasureField(label: String, value: String, onValueChange: (String) -> Unit, modifier: Modifier) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 11.sp) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = modifier
    )
}

@Composable
private fun CompareMeasurementsDialog(
    measurements: List<BodyMeasurement>,
    calendarSystem: com.example.domain.CalendarSystem,
    onDismiss: () -> Unit
) {
    var olderIdx by remember { mutableStateOf(measurements.lastIndex) }
    var newerIdx by remember { mutableStateOf(0) }
    val older = measurements[olderIdx]
    val newer = measurements[newerIdx]

    val rows = listOf(
        Triple("Weight (kg)", older.bodyWeightKg, newer.bodyWeightKg),
        Triple("Chest (cm)", older.chestCm, newer.chestCm),
        Triple("Waist (cm)", older.waistCm, newer.waistCm),
        Triple("Shoulders (cm)", older.shouldersCm, newer.shouldersCm),
        Triple("Left Biceps (cm)", older.leftBicepsCm, newer.leftBicepsCm),
        Triple("Right Biceps (cm)", older.rightBicepsCm, newer.rightBicepsCm),
        Triple("Left Forearm (cm)", older.leftForearmCm, newer.leftForearmCm),
        Triple("Right Forearm (cm)", older.rightForearmCm, newer.rightForearmCm),
        Triple("Thighs (cm)", older.thighsCm, newer.thighsCm),
        Triple("Neck (cm)", older.neckCm, newer.neckCm)
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Compare Measurements") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Baseline Date:", style = MaterialTheme.typography.labelMedium)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    measurements.forEachIndexed { i, m ->
                        FilterChip(
                            selected = i == olderIdx,
                            onClick = { olderIdx = i },
                            label = { Text(EthiopianCalendarConverter.formatDateKey(m.dateKey, calendarSystem, short = true)) }
                        )
                    }
                }
                Text("Comparison Date:", style = MaterialTheme.typography.labelMedium)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    measurements.forEachIndexed { i, m ->
                        FilterChip(
                            selected = i == newerIdx,
                            onClick = { newerIdx = i },
                            label = { Text(EthiopianCalendarConverter.formatDateKey(m.dateKey, calendarSystem, short = true)) }
                        )
                    }
                }
                rows.forEach { (label, a, b) ->
                    if (a != null || b != null) {
                        val delta = if (a != null && b != null) ((b - a) * 10.0).roundToInt() / 10.0 else null
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(label, style = MaterialTheme.typography.bodySmall)
                            Text(
                                text = "${a ?: "-"} → ${b ?: "-"} ${delta?.let { if (it >= 0) "(+$it)" else "($it)" } ?: ""}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.sp,
                                color = if ((delta ?: 0.0) >= 0) ProteinColor else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done") } }
    )
}

@Composable
private fun ComparePhotosDialog(
    photos: List<ProgressPhoto>,
    calendarSystem: com.example.domain.CalendarSystem,
    onDismiss: () -> Unit
) {
    var leftIdx by remember { mutableStateOf(photos.lastIndex) }
    var rightIdx by remember { mutableStateOf(0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Compare Progress Photos") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        AsyncImage(
                            model = File(photos[leftIdx].localFilePath),
                            contentDescription = "Before photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().aspectRatio(0.8f).clip(RoundedCornerShape(10.dp))
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(EthiopianCalendarConverter.formatDateKey(photos[leftIdx].dateKey, calendarSystem, short = true), style = MaterialTheme.typography.labelSmall)
                        TextButton(onClick = { leftIdx = (leftIdx + 1) % photos.size }) { Text("Cycle Left") }
                    }
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        AsyncImage(
                            model = File(photos[rightIdx].localFilePath),
                            contentDescription = "After photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().aspectRatio(0.8f).clip(RoundedCornerShape(10.dp))
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(EthiopianCalendarConverter.formatDateKey(photos[rightIdx].dateKey, calendarSystem, short = true), style = MaterialTheme.typography.labelSmall)
                        TextButton(onClick = { rightIdx = (rightIdx + 1) % photos.size }) { Text("Cycle Right") }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}
