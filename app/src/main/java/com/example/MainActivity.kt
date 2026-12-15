package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.IronTrackViewModel
import com.example.ui.UiEvent
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NutritionScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.WorkoutScreen
import com.example.ui.theme.IronTrackTheme

object IronRoutes {
    const val HOME = "home"
    const val NUTRITION = "nutrition"
    const val WORKOUT = "workout"
    const val PROGRESS = "progress"
    const val PROFILE = "profile"
    const val CALENDAR = "calendar"
    const val CALCULATOR = "calculator"
}

private data class BottomTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val BOTTOM_TABS = listOf(
    BottomTab(IronRoutes.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home, "tab_home"),
    BottomTab(IronRoutes.NUTRITION, "Nutrition", Icons.Filled.Restaurant, Icons.Outlined.Restaurant, "tab_nutrition"),
    BottomTab(IronRoutes.WORKOUT, "Workout", Icons.Filled.FitnessCenter, Icons.Outlined.FitnessCenter, "tab_workout"),
    BottomTab(IronRoutes.PROGRESS, "Progress", Icons.Filled.Insights, Icons.Outlined.Insights, "tab_progress"),
    BottomTab(IronRoutes.PROFILE, "Profile", Icons.Filled.Person, Icons.Outlined.Person, "tab_profile")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            val viewModel: IronTrackViewModel = viewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val restRemaining by viewModel.restRemainingSeconds.collectAsStateWithLifecycle()
            val isRestRunning by viewModel.isRestRunning.collectAsStateWithLifecycle()
            val workoutElapsed by viewModel.workoutElapsedSeconds.collectAsStateWithLifecycle()

            val snackbarHostState = remember { SnackbarHostState() }

            LaunchedEffect(Unit) {
                viewModel.events.collect { event ->
                    when (event) {
                        is UiEvent.Message -> snackbarHostState.showSnackbar(event.text)
                        is UiEvent.ShareFile -> {
                            val uri = FileProvider.getUriForFile(
                                this@MainActivity,
                                "${packageName}.fileprovider",
                                event.file
                            )
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = event.mimeType
                                putExtra(Intent.EXTRA_STREAM, uri)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            startActivity(Intent.createChooser(shareIntent, event.title))
                        }
                    }
                }
            }

            IronTrackTheme(darkTheme = state.settings.darkTheme) {
                if (!state.isLoaded) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                } else if (state.profile?.onboardingCompleted != true) {
                    OnboardingScreen(
                        initialProfile = state.profile,
                        onComplete = { profile -> viewModel.saveProfile(profile, syncWeight = true) },
                        onLoadDemoMode = { viewModel.toggleDemoMode(true) }
                    )
                } else {
                    IronTrackMainShell(
                        viewModel = viewModel,
                        state = state,
                        workoutElapsed = workoutElapsed,
                        restRemaining = restRemaining,
                        isRestRunning = isRestRunning,
                        snackbarHostState = snackbarHostState
                    )
                }
            }
        }
    }
}

@Composable
private fun IronTrackMainShell(
    viewModel: IronTrackViewModel,
    state: com.example.ui.IronTrackUiState,
    workoutElapsed: Int,
    restRemaining: Int,
    isRestRunning: Boolean,
    snackbarHostState: SnackbarHostState
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val currentRoute = currentDestination?.route
    val showBottomBar = currentRoute in BOTTOM_TABS.map { it.route }

    fun navigateTopTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    windowInsets = WindowInsets.navigationBars
                ) {
                    BOTTOM_TABS.forEach { tab ->
                        val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateTopTab(tab.route) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label
                                )
                            },
                            label = { Text(tab.label, maxLines = 1) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag(tab.testTag)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = IronRoutes.HOME,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(IronRoutes.HOME) {
                HomeScreen(
                    state = state,
                    onNavigateNutrition = { navigateTopTab(IronRoutes.NUTRITION) },
                    onNavigateWorkout = { navigateTopTab(IronRoutes.WORKOUT) },
                    onOpenCalendar = { navController.navigate(IronRoutes.CALENDAR) },
                    onOpenCalculator = { navController.navigate(IronRoutes.CALCULATOR) },
                    onAddWater = { ml -> viewModel.addWater(ml) },
                    onLogWeight = { kg, note -> viewModel.logWeight(kg, note) },
                    onSaveSleep = { entry -> viewModel.saveSleep(entry) }
                )
            }
            composable(IronRoutes.NUTRITION) {
                NutritionScreen(
                    state = state,
                    onAddFoodEntry = { item, name, meal, qty, serv, cal, p, c, f ->
                        viewModel.addFoodEntry(item, name, meal, qty, serv, cal, p, c, f)
                    },
                    onSaveFoodItem = { item, uri -> viewModel.saveFoodItem(item, uri) },
                    onDeleteFoodEntry = { entry -> viewModel.deleteFoodEntry(entry) }
                )
            }
            composable(IronRoutes.WORKOUT) {
                WorkoutScreen(
                    state = state,
                    elapsedSeconds = workoutElapsed,
                    restRemainingSeconds = restRemaining,
                    isRestRunning = isRestRunning,
                    onStartWorkout = { title, exercises -> viewModel.startWorkout(title, exercises) },
                    onAddExerciseToActive = { ex, sets, reps, w -> viewModel.addExerciseToActiveWorkout(ex, sets, reps, w) },
                    onLogSet = { we, num, reps, w -> viewModel.logCompletedSet(we, num, reps, w) },
                    onDeleteSet = { set -> viewModel.deleteWorkoutSet(set) },
                    onFinishWorkout = { notes -> viewModel.finishActiveWorkout(notes) },
                    onDeleteWorkout = { w -> viewModel.deleteWorkout(w) },
                    onToggleRest = { viewModel.toggleRestTimer() },
                    onAdjustRest = { delta -> viewModel.adjustRestTimer(delta) },
                    onSkipRest = { viewModel.skipRestTimer() },
                    onAddCategory = { name -> viewModel.addWorkoutCategory(name) },
                    onSaveExercise = { ex, uri -> viewModel.saveExercise(ex, uri) }
                )
            }
            composable(IronRoutes.PROGRESS) {
                ProgressScreen(
                    state = state,
                    onSetTimeRange = { viewModel.setTimeRange(it) },
                    onLogWeight = { kg, note -> viewModel.logWeight(kg, note) },
                    onDeleteWeight = { viewModel.deleteWeightEntry(it) },
                    onAddWater = { viewModel.addWater(it) },
                    onSaveSleep = { viewModel.saveSleep(it) },
                    onDeleteSleep = { viewModel.deleteSleepEntry(it) },
                    onSaveBodyMeasurement = { viewModel.saveBodyMeasurement(it) },
                    onDeleteBodyMeasurement = { viewModel.deleteBodyMeasurement(it) },
                    onSaveProgressPhoto = { uri, cat, note -> viewModel.saveProgressPhoto(uri, cat, note) },
                    onDeleteProgressPhoto = { viewModel.deleteProgressPhoto(it) },
                    onSaveGoal = { viewModel.saveGoal(it) },
                    onUpdateWeeklyGainTarget = { gain ->
                        state.profile?.let { viewModel.saveProfile(it.copy(targetWeeklyGainKg = gain)) }
                    }
                )
            }
            composable(IronRoutes.PROFILE) {
                ProfileScreen(
                    state = state,
                    onSaveProfile = { profile, syncWeight -> viewModel.saveProfile(profile, syncWeight) },
                    onUpdateSettings = { viewModel.updateSettings(it) },
                    onOpenCalculator = { navController.navigate(IronRoutes.CALCULATOR) },
                    onOpenCalendar = { navController.navigate(IronRoutes.CALENDAR) },
                    onExportCsv = { viewModel.exportCsv() },
                    onBackupLocally = { viewModel.backupLocally() },
                    onExportBackupJson = { viewModel.exportBackupJson() },
                    onRestoreLatestBackup = { viewModel.restoreLatestLocalBackup() },
                    onRestoreFromUri = { viewModel.restoreBackupFromUri(it) },
                    onToggleDemoMode = { viewModel.toggleDemoMode(it) },
                    onResetAllData = { viewModel.resetAllData() }
                )
            }
            composable(IronRoutes.CALENDAR) {
                CalendarScreen(
                    state = state,
                    onSelectDate = { viewModel.selectDate(it) },
                    onToggleCalendarSystem = { sys ->
                        viewModel.updateSettings(state.settings.copy(calendarSystem = sys.name))
                    },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(IronRoutes.CALCULATOR) {
                CalculatorScreen(
                    profile = state.profile,
                    onApplyToProfile = { updated -> viewModel.saveProfile(updated, true) },
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
