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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Search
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
import com.example.data.local.entity.FoodEntry
import com.example.data.local.entity.FoodItem
import com.example.domain.EthiopianCalendarConverter
import com.example.domain.MealType
import com.example.ui.IronTrackUiState
import com.example.ui.components.CalorieRing
import com.example.ui.components.ChartPoint
import com.example.ui.components.FoodImageThumbnail
import com.example.ui.components.IronBarChart
import com.example.ui.components.IronCard
import com.example.ui.components.MacroProgressBar
import com.example.ui.components.SectionTitle
import com.example.ui.theme.CarbsColor
import com.example.ui.theme.FatColor
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ProteinColor
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NutritionScreen(
    state: IronTrackUiState,
    onAddFoodEntry: (
        foodItem: FoodItem?,
        customName: String,
        mealType: String,
        quantityAmount: Double,
        servingSizeGrams: Double,
        calories: Int,
        protein: Double,
        carbs: Double,
        fat: Double
    ) -> Unit,
    onSaveFoodItem: (FoodItem, Uri?) -> Unit,
    onDeleteFoodEntry: (FoodEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    val targets = state.targets
    val calTarget = targets?.dailyCalorieTarget ?: 2200
    val protTarget = targets?.proteinGrams ?: 120
    val carbTarget = targets?.carbsGrams ?: 260
    val fatTarget = targets?.fatGrams ?: 65

    var activeMealForSheet by remember { mutableStateOf<MealType?>(null) }
    var showQuickAddDialog by remember { mutableStateOf(false) }
    var showCreateCustomFood by remember { mutableStateOf(false) }
    var editingFoodItem by remember { mutableStateOf<FoodItem?>(null) }

    val formattedDate = remember(state.selectedDateKey, state.calendarSystem) {
        EthiopianCalendarConverter.formatDateKey(state.selectedDateKey, state.calendarSystem)
    }

    val goalCompletionPct = ((state.nutrition.selectedCalories.toFloat() / calTarget.coerceAtLeast(1)) * 100)
        .roundToInt().coerceIn(0, 150)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Nutrition Tracker", style = MaterialTheme.typography.headlineMedium)
                    Text(formattedDate, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(
                        onClick = { showQuickAddDialog = true },
                        modifier = Modifier.testTag("nutrition_quick_add")
                    ) {
                        Icon(Icons.Filled.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Quick Add")
                    }
                }
            }
        }

        // Featured Food Showcase
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FoodShowcaseCard(
                    resId = R.drawable.img_food_ethiopian,
                    title = "Ethiopian Staples",
                    subtitle = "Injera • Shiro • Misir • Doro",
                    onClick = { activeMealForSheet = MealType.LUNCH },
                    modifier = Modifier.weight(1f)
                )
                FoodShowcaseCard(
                    resId = R.drawable.img_food_healthy,
                    title = "High-Protein Prep",
                    subtitle = "Chicken • Eggs • Rice • Oats",
                    onClick = { activeMealForSheet = MealType.DINNER },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Daily Nutrition Dashboard Card
        item {
            IronCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        CalorieRing(
                            consumed = state.nutrition.selectedCalories,
                            target = calTarget,
                            size = 128.dp
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MacroProgressBar("Protein", state.nutrition.selectedProtein, protTarget, "g", ProteinColor)
                            MacroProgressBar("Carbohydrates", state.nutrition.selectedCarbs, carbTarget, "g", CarbsColor)
                            MacroProgressBar("Fat", state.nutrition.selectedFat, fatTarget, "g", FatColor)
                        }
                    }

                    // Macro distribution bar
                    val pKcal = (state.nutrition.selectedProtein * 4).toFloat()
                    val cKcal = (state.nutrition.selectedCarbs * 4).toFloat()
                    val fKcal = (state.nutrition.selectedFat * 9).toFloat()
                    val macroSum = (pKcal + cKcal + fKcal).takeIf { it > 0f } ?: 1f
                    if (state.nutrition.selectedCalories > 0) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(8.dp))
                        ) {
                            Box(Modifier.weight((pKcal / macroSum).coerceAtLeast(0.02f)).height(8.dp).background(ProteinColor))
                            Box(Modifier.weight((cKcal / macroSum).coerceAtLeast(0.02f)).height(8.dp).background(CarbsColor))
                            Box(Modifier.weight((fKcal / macroSum).coerceAtLeast(0.02f)).height(8.dp).background(FatColor))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("P ${((pKcal / macroSum) * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall, color = ProteinColor)
                            Text("C ${((cKcal / macroSum) * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall, color = CarbsColor)
                            Text("F ${((fKcal / macroSum) * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall, color = FatColor)
                        }
                    }
                }
            }
        }

        // Four Meal Categories: Breakfast, Lunch, Dinner, Snacks
        items(MealType.entries) { mealType ->
            val mealEntries = state.nutrition.selectedDateEntries.filter { it.mealType == mealType.name }
            val mealCalories = mealEntries.sumOf { it.calories }
            val mealProtein = mealEntries.sumOf { it.proteinGrams }.roundToInt()

            IronCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(mealType.label, style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = if (mealEntries.isEmpty()) "No items logged" else "$mealCalories kcal • ${mealProtein} g protein",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        FilledTonalButton(
                            onClick = { activeMealForSheet = mealType },
                            modifier = Modifier.testTag("add_food_${mealType.name.lowercase()}")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Add Food")
                        }
                    }

                    mealEntries.forEach { entry ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FoodImageThumbnail(
                                imagePath = entry.imagePath,
                                categoryOrName = entry.foodName,
                                contentDescription = "${entry.foodName} image",
                                size = 44.dp
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(entry.foodName, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "${entry.quantityAmount.roundToInt()} g/ml • ${entry.calories} kcal • P:${entry.proteinGrams.roundToInt()}g C:${entry.carbsGrams.roundToInt()}g F:${entry.fatGrams.roundToInt()}g",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onDeleteFoodEntry(entry) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete entry", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        // Nutrition Analytics Card
        item {
            val weekBars = remember(state.nutrition.allEntries, state.todayKey, state.calendarSystem) {
                (6 downTo 0).map { daysAgo ->
                    val dk = EthiopianCalendarConverter.dateKeyDaysAgo(daysAgo, state.todayKey)
                    val kcal = state.nutrition.allEntries.filter { it.dateKey == dk }.sumOf { it.calories }.toFloat()
                    ChartPoint(
                        label = EthiopianCalendarConverter.formatDateKey(dk, state.calendarSystem, short = true).substringBefore(","),
                        value = kcal
                    )
                }
            }

            IronCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionTitle(
                        title = "Nutrition Analytics",
                        subtitle = "Reference values are estimates; edit any food anytime"
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatBadge("Weekly Avg", "${state.nutrition.weeklyCalorieAvg} kcal", Modifier.weight(1f))
                        StatBadge("Protein Consistency", "${state.nutrition.proteinConsistencyPct}%", Modifier.weight(1f))
                        StatBadge("Goal Completion", "$goalCompletionPct%", Modifier.weight(1f))
                    }
                    IronBarChart(
                        bars = weekBars,
                        barColor = ProteinColor,
                        unitLabel = "kcal"
                    )
                }
            }
        }
    }

    activeMealForSheet?.let { mealType ->
        ModalBottomSheet(
            onDismissRequest = { activeMealForSheet = null },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            FoodPickerSheetContent(
                mealType = mealType,
                foodItems = state.nutrition.foodItems,
                onSelectAndLog = { item, qtyGrams ->
                    val factor = qtyGrams / item.servingSizeGrams.coerceAtLeast(1.0)
                    onAddFoodEntry(
                        item,
                        item.name,
                        mealType.name,
                        qtyGrams,
                        item.servingSizeGrams,
                        (item.caloriesPerServing * factor).roundToInt(),
                        ((item.proteinPerServing * factor) * 10.0).roundToInt() / 10.0,
                        ((item.carbsPerServing * factor) * 10.0).roundToInt() / 10.0,
                        ((item.fatPerServing * factor) * 10.0).roundToInt() / 10.0
                    )
                    activeMealForSheet = null
                },
                onEditItem = { editingFoodItem = it },
                onCreateCustomFood = { showCreateCustomFood = true }
            )
        }
    }

    if (showQuickAddDialog) {
        QuickAddMacrosDialog(
            onDismiss = { showQuickAddDialog = false },
            onSave = { name, meal, kcal, p, c, f ->
                onAddFoodEntry(null, name, meal.name, 1.0, 1.0, kcal, p, c, f)
                showQuickAddDialog = false
            }
        )
    }

    if (showCreateCustomFood || editingFoodItem != null) {
        FoodItemEditorDialog(
            existing = editingFoodItem,
            onDismiss = {
                showCreateCustomFood = false
                editingFoodItem = null
            },
            onSave = { saved, photoUri ->
                onSaveFoodItem(saved, photoUri)
                showCreateCustomFood = false
                editingFoodItem = null
            }
        )
    }
}

@Composable
private fun FoodShowcaseCard(
    resId: Int,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(96.dp)
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Image(
            painter = painterResource(id = resId),
            contentDescription = title,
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
                .padding(10.dp),
            contentAlignment = Alignment.BottomStart
        ) {
            Column {
                Text(title, style = MaterialTheme.typography.labelLarge, color = Color.White, maxLines = 1)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f), maxLines = 1)
            }
        }
    }
}

@Composable
private fun FoodPickerSheetContent(
    mealType: MealType,
    foodItems: List<FoodItem>,
    onSelectAndLog: (FoodItem, Double) -> Unit,
    onEditItem: (FoodItem) -> Unit,
    onCreateCustomFood: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var chosenItem by remember { mutableStateOf<FoodItem?>(null) }
    var quantityText by remember { mutableStateOf("100") }

    val categories = listOf("All", "Ethiopian", "Affordable", "General", "Custom")
    val filtered = remember(foodItems, query, selectedCategory) {
        foodItems.filter { item ->
            val matchesCat = selectedCategory == "All" || item.category.equals(selectedCategory, ignoreCase = true)
            val matchesQuery = query.isBlank() || item.name.contains(query, ignoreCase = true)
            matchesCat && matchesQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Add to ${mealType.label}", style = MaterialTheme.typography.titleLarge)
            TextButton(onClick = onCreateCustomFood) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Custom Food")
            }
        }

        if (chosenItem == null) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                placeholder = { Text("Search injera, shiro, eggs, chicken...") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("food_search_input")
            )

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

            LazyColumn(
                modifier = Modifier.height(340.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filtered, key = { it.id }) { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable {
                                chosenItem = item
                                quantityText = item.servingSizeGrams.roundToInt().toString()
                            }
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FoodImageThumbnail(
                            imagePath = item.imagePath,
                            categoryOrName = "${item.category} ${item.name}",
                            contentDescription = "${item.name} image",
                            size = 48.dp
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.name, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "${item.category} • ${item.servingLabel}: ${item.caloriesPerServing.roundToInt()} kcal • P ${item.proteinPerServing}g • C ${item.carbsPerServing}g • F ${item.fatPerServing}g",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onEditItem(item) }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit nutrition", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        } else {
            val item = chosenItem!!
            val qty = quantityText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
            val factor = qty / item.servingSizeGrams.coerceAtLeast(1.0)
            val calcCal = (item.caloriesPerServing * factor).roundToInt()
            val calcP = ((item.proteinPerServing * factor) * 10.0).roundToInt() / 10.0
            val calcC = ((item.carbsPerServing * factor) * 10.0).roundToInt() / 10.0
            val calcF = ((item.fatPerServing * factor) * 10.0).roundToInt() / 10.0

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FoodImageThumbnail(
                    imagePath = item.imagePath,
                    categoryOrName = "${item.category} ${item.name}",
                    contentDescription = "${item.name} image",
                    size = 64.dp,
                    cornerRadius = 14.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(item.name, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                    Text(
                        text = "Reference estimate per ${item.servingSizeGrams.roundToInt()} g/ml. Adjust quantity below:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            OutlinedTextField(
                value = quantityText,
                onValueChange = { quantityText = it },
                label = { Text("Quantity (grams / ml)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("food_quantity_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(50, 100, 150, 200, 250).forEach { preset ->
                    FilterChip(
                        selected = quantityText == preset.toString(),
                        onClick = { quantityText = preset.toString() },
                        label = { Text("${preset}g") }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatBadge("Calories", "$calcCal kcal", Modifier.weight(1f))
                StatBadge("Protein", "${calcP} g", Modifier.weight(1f))
                StatBadge("Carbs", "${calcC} g", Modifier.weight(1f))
                StatBadge("Fat", "${calcF} g", Modifier.weight(1f))
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { chosenItem = null },
                    modifier = Modifier.weight(1f)
                ) { Text("Back") }
                Button(
                    onClick = { if (qty > 0) onSelectAndLog(item, qty) },
                    modifier = Modifier
                        .weight(1.5f)
                        .testTag("confirm_add_food")
                ) { Text("Add to ${mealType.label}") }
            }
        }
    }
}

@Composable
private fun QuickAddMacrosDialog(
    onDismiss: () -> Unit,
    onSave: (String, MealType, Int, Double, Double, Double) -> Unit
) {
    var name by remember { mutableStateOf("Quick Meal") }
    var meal by remember { mutableStateOf(MealType.SNACKS) }
    var calText by remember { mutableStateOf("250") }
    var pText by remember { mutableStateOf("20") }
    var cText by remember { mutableStateOf("25") }
    var fText by remember { mutableStateOf("8") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Quick Add Macros") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Label") }, singleLine = true)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MealType.entries.forEach { m ->
                        FilterChip(selected = meal == m, onClick = { meal = m }, label = { Text(m.label) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = calText,
                        onValueChange = { calText = it.filter { c -> c.isDigit() } },
                        label = { Text("Calories") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = pText,
                        onValueChange = { pText = it },
                        label = { Text("Protein (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = cText,
                        onValueChange = { cText = it },
                        label = { Text("Carbs (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = fText,
                        onValueChange = { fText = it },
                        label = { Text("Fat (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(
                    name.trim().ifBlank { "Quick Entry" },
                    meal,
                    calText.toIntOrNull() ?: 0,
                    pText.toDoubleOrNull() ?: 0.0,
                    cText.toDoubleOrNull() ?: 0.0,
                    fText.toDoubleOrNull() ?: 0.0
                )
            }) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun FoodItemEditorDialog(
    existing: FoodItem?,
    onDismiss: () -> Unit,
    onSave: (FoodItem, Uri?) -> Unit
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var servingGrams by remember { mutableStateOf((existing?.servingSizeGrams ?: 100.0).toString()) }
    var calories by remember { mutableStateOf((existing?.caloriesPerServing ?: 150.0).toString()) }
    var protein by remember { mutableStateOf((existing?.proteinPerServing ?: 10.0).toString()) }
    var carbs by remember { mutableStateOf((existing?.carbsPerServing ?: 20.0).toString()) }
    var fat by remember { mutableStateOf((existing?.fatPerServing ?: 4.0).toString()) }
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
        title = { Text(if (existing == null) "Create Custom Food" else "Edit Nutritional Info") },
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
                            contentDescription = "Selected food photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                    } else {
                        FoodImageThumbnail(
                            imagePath = existing?.imagePath,
                            categoryOrName = name.ifBlank { existing?.category ?: "Custom" },
                            contentDescription = "Food image preview",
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
                        Text(if (pickedPhotoUri != null || existing?.imagePath != null) "Change Photo" else "Food Image")
                    }
                }
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Food Name") }, singleLine = true)
                OutlinedTextField(
                    value = servingGrams,
                    onValueChange = { servingGrams = it },
                    label = { Text("Reference Serving Size (g / ml)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = calories,
                        onValueChange = { calories = it },
                        label = { Text("Calories") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = protein,
                        onValueChange = { protein = it },
                        label = { Text("Protein (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = carbs,
                        onValueChange = { carbs = it },
                        label = { Text("Carbs (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = fat,
                        onValueChange = { fat = it },
                        label = { Text("Fat (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val cleanName = name.trim()
                if (cleanName.isBlank()) return@Button
                val s = servingGrams.toDoubleOrNull()?.coerceAtLeast(1.0) ?: 100.0
                onSave(
                    FoodItem(
                        id = existing?.id ?: 0L,
                        name = cleanName,
                        category = existing?.category ?: "Custom",
                        servingSizeGrams = s,
                        servingLabel = "${s.roundToInt()} g",
                        caloriesPerServing = calories.toDoubleOrNull() ?: 0.0,
                        proteinPerServing = protein.toDoubleOrNull() ?: 0.0,
                        carbsPerServing = carbs.toDoubleOrNull() ?: 0.0,
                        fatPerServing = fat.toDoubleOrNull() ?: 0.0,
                        isCustom = existing?.isCustom ?: true,
                        isReferenceEstimate = existing?.isReferenceEstimate ?: false,
                        imagePath = existing?.imagePath
                    ),
                    pickedPhotoUri
                )
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun StatBadge(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
