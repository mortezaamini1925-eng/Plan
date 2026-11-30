package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.HabitEntity
import com.example.data.local.ScheduleBlockEntity
import com.example.data.local.TaskEntity
import com.example.ui.SamanDestination
import com.example.ui.SamanViewModel
import com.example.ui.components.HabitEditorSheet
import com.example.ui.components.ScheduleEditorSheet
import com.example.ui.components.TaskEditorSheet
import com.example.ui.screens.HabitsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PlanningScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.TasksScreen
import com.example.ui.theme.SamanTheme
import com.example.util.JalaliDate

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as SamanApplication
        setContent {
            val viewModel: SamanViewModel = viewModel(
                factory = SamanViewModel.Factory(
                    repository = app.repository,
                    notificationHelper = app.notificationHelper,
                    reminderScheduler = app.reminderScheduler
                )
            )
            SamanAppRoot(viewModel = viewModel)
        }
    }
}

@Composable
fun SamanAppRoot(viewModel: SamanViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    var hasNotifPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        )
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted -> hasNotifPermission = granted }
    )

    val requestNotifications: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(state.statusBannerMessage) {
        val msg = state.statusBannerMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    // Editor sheets state
    var showTaskSheet by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<TaskEntity?>(null) }

    var showScheduleSheet by remember { mutableStateOf(false) }
    var editingSchedule by remember { mutableStateOf<ScheduleBlockEntity?>(null) }
    var scheduleDefaultDate by remember { mutableStateOf(JalaliDate.today()) }

    var showHabitSheet by remember { mutableStateOf(false) }
    var editingHabit by remember { mutableStateOf<HabitEntity?>(null) }

    SamanTheme(
        themeMode = state.settings.themeMode,
        accentPalette = state.settings.accentPalette,
        useDynamicColor = state.settings.useDynamicColor,
        usePersianDigits = state.settings.usePersianDigits
    ) {
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = navBackStackEntry?.destination
        val screenWidthDp = LocalConfiguration.current.screenWidthDp
        val useNavigationRail = screenWidthDp >= 600

        val navigateToTab: (SamanDestination) -> Unit = { dest ->
            navController.navigate(dest.route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar {
                        SamanDestination.entries.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            val label = stringResource(dest.labelResId)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(dest) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = {
                                    Text(
                                        text = label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    NavigationRail {
                        SamanDestination.entries.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            val label = stringResource(dest.labelResId)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(dest) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = SamanDestination.Home.route,
                        modifier = Modifier.widthIn(max = 720.dp).fillMaxSize()
                    ) {
                        composable(SamanDestination.Home.route) {
                            HomeScreen(
                                state = state,
                                hasNotificationPermission = hasNotifPermission,
                                onRequestNotificationPermission = requestNotifications,
                                onOpenNewTask = {
                                    editingTask = null
                                    showTaskSheet = true
                                },
                                onOpenEditTask = { task ->
                                    editingTask = task
                                    showTaskSheet = true
                                },
                                onToggleTask = { viewModel.toggleTaskCompleted(it) },
                                onDeleteTask = { viewModel.deleteTask(it) },
                                onOpenNewSchedule = {
                                    editingSchedule = null
                                    scheduleDefaultDate = state.today
                                    showScheduleSheet = true
                                },
                                onOpenNewHabit = {
                                    editingHabit = null
                                    showHabitSheet = true
                                },
                                onToggleHabitToday = { habitId ->
                                    viewModel.toggleHabitForDate(habitId, state.today.toDateKey())
                                },
                                onToggleSchedule = { viewModel.toggleScheduleCompleted(it) },
                                onNavigateToTasks = { navigateToTab(SamanDestination.Tasks) },
                                onNavigateToPlanning = { navigateToTab(SamanDestination.Planning) },
                                onNavigateToHabits = { navigateToTab(SamanDestination.Habits) },
                                onFocusStartPause = { viewModel.startOrPauseFocusTimer() },
                                onFocusReset = { viewModel.resetFocusTimer() },
                                onFocusCompleteEarly = { viewModel.completeFocusSessionEarly() },
                                onFocusSelectPreset = { viewModel.setFocusPreset(it) }
                            )
                        }

                        composable(SamanDestination.Tasks.route) {
                            TasksScreen(
                                state = state,
                                onAddTask = {
                                    editingTask = null
                                    showTaskSheet = true
                                },
                                onEditTask = { task ->
                                    editingTask = task
                                    showTaskSheet = true
                                },
                                onToggleTask = { viewModel.toggleTaskCompleted(it) },
                                onDeleteTask = { viewModel.deleteTask(it) }
                            )
                        }

                        composable(SamanDestination.Planning.route) {
                            PlanningScreen(
                                state = state,
                                onSelectDate = { viewModel.selectPlanningDate(it) },
                                onAddSchedule = { date ->
                                    editingSchedule = null
                                    scheduleDefaultDate = date
                                    showScheduleSheet = true
                                },
                                onEditSchedule = { block ->
                                    editingSchedule = block
                                    showScheduleSheet = true
                                },
                                onToggleSchedule = { viewModel.toggleScheduleCompleted(it) },
                                onDeleteSchedule = { viewModel.deleteScheduleBlock(it) },
                                onEditTask = { task ->
                                    editingTask = task
                                    showTaskSheet = true
                                },
                                onToggleTask = { viewModel.toggleTaskCompleted(it) },
                                onDeleteTask = { viewModel.deleteTask(it) },
                                onFocusStartPause = { viewModel.startOrPauseFocusTimer() },
                                onFocusReset = { viewModel.resetFocusTimer() },
                                onFocusCompleteEarly = { viewModel.completeFocusSessionEarly() },
                                onFocusSelectPreset = { viewModel.setFocusPreset(it) },
                                onFocusLabelChange = { viewModel.updateFocusLabel(it) }
                            )
                        }

                        composable(SamanDestination.Habits.route) {
                            HabitsScreen(
                                state = state,
                                onAddHabit = {
                                    editingHabit = null
                                    showHabitSheet = true
                                },
                                onEditHabit = { habit ->
                                    editingHabit = habit
                                    showHabitSheet = true
                                },
                                onToggleHabitDate = { habitId, dateKey ->
                                    viewModel.toggleHabitForDate(habitId, dateKey)
                                },
                                onDeleteHabit = { viewModel.deleteHabit(it) }
                            )
                        }

                        composable(SamanDestination.Profile.route) {
                            ProfileScreen(
                                state = state,
                                hasNotificationPermission = hasNotifPermission,
                                onRequestNotificationPermission = requestNotifications,
                                onUpdateProfile = { n, b, a -> viewModel.updateProfile(n, b, a) },
                                onUpdateThemeMode = { viewModel.updateThemeMode(it) },
                                onUpdateAccentPalette = { viewModel.updateAccentPalette(it) },
                                onUpdateDynamicColor = { viewModel.updateUseDynamicColor(it) },
                                onUpdatePersianDigits = { viewModel.updateUsePersianDigits(it) },
                                onUpdateDailyGoals = { t, h, f, d -> viewModel.updateDailyGoals(t, h, f, d) },
                                onUpdateNotifToggles = { t, dl, hb, sc, fc ->
                                    viewModel.updateNotificationToggles(t, dl, hb, sc, fc)
                                },
                                onUpdateNotifTimes = { mh, mm, hh, hm ->
                                    viewModel.updateNotificationTimes(mh, mm, hh, hm)
                                },
                                onSendTestNotification = { viewModel.sendTestNotification() },
                                onClearAllData = { viewModel.clearAllLocalData() }
                            )
                        }
                    }
                }
            }
        }

        if (showTaskSheet) {
            TaskEditorSheet(
                existingTask = editingTask,
                defaultDate = state.selectedPlanningDate,
                onDismiss = { showTaskSheet = false },
                onSave = { task ->
                    viewModel.saveTask(task)
                    showTaskSheet = false
                }
            )
        }

        if (showScheduleSheet) {
            ScheduleEditorSheet(
                existingBlock = editingSchedule,
                defaultDate = scheduleDefaultDate,
                onDismiss = { showScheduleSheet = false },
                onSave = { block ->
                    viewModel.saveScheduleBlock(block)
                    showScheduleSheet = false
                }
            )
        }

        if (showHabitSheet) {
            HabitEditorSheet(
                existingHabit = editingHabit,
                onDismiss = { showHabitSheet = false },
                onSave = { habit ->
                    viewModel.saveHabit(habit)
                    showHabitSheet = false
                }
            )
        }
    }
}
