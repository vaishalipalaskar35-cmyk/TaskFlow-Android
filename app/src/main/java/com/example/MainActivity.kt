package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.ScreenDestination
import com.example.ui.TaskViewModel
import com.example.ui.components.AppBottomNav
import com.example.ui.components.EditNameDialog
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.TaskDetailsScreen
import com.example.ui.screens.TaskFormBottomSheet
import com.example.ui.theme.TaskFlowColors
import com.example.ui.theme.TaskFlowTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: TaskViewModel = viewModel()
            val userPrefs by viewModel.userPrefs.collectAsStateWithLifecycle()
            TaskFlowTheme(darkTheme = userPrefs.isDarkTheme) {
                TaskFlowApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun TaskFlowApp(viewModel: TaskViewModel = viewModel()) {
    val t = TaskFlowColors.tokens
    val userPrefs by viewModel.userPrefs.collectAsStateWithLifecycle()
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val allTasks by viewModel.allTasks.collectAsStateWithLifecycle()
    val subtasksByTaskId by viewModel.subtasksByTaskId.collectAsStateWithLifecycle()
    val displayedTasks by viewModel.filteredTasks.collectAsStateWithLifecycle()
    val filterCounts by viewModel.homeFilterCounts.collectAsStateWithLifecycle()
    val analyticsSummary by viewModel.analyticsSummary.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedDateIso by viewModel.selectedDateIso.collectAsStateWithLifecycle()
    val showAllDates by viewModel.showAllDates.collectAsStateWithLifecycle()
    val selectedStatusTab by viewModel.selectedStatusTab.collectAsStateWithLifecycle()
    val priorityFilter by viewModel.priorityFilter.collectAsStateWithLifecycle()
    val showTaskDialog by viewModel.showTaskDialog.collectAsStateWithLifecycle()
    val taskToEdit by viewModel.taskToEdit.collectAsStateWithLifecycle()
    val showNameDialog by viewModel.showNameDialog.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.snackbarEvents.collect { event ->
            val result = snackbarHostState.showSnackbar(
                message = event.message,
                actionLabel = event.actionLabel,
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed && event.isUndoDelete) {
                viewModel.undoLastDelete()
            }
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(t.canvas),
        containerColor = t.canvas,
        contentWindowInsets = WindowInsets.statusBars,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = t.accentBg,
                    contentColor = t.onAccentBg,
                    actionColor = t.onAccentBg,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        },
        bottomBar = {
            AppBottomNav(
                currentScreen = currentScreen,
                onNavigate = { viewModel.navigateTo(it) },
                onOpenAddTask = { viewModel.openAddTaskDialog() },
                modifier = Modifier.padding(WindowInsets.navigationBars.asPaddingValues())
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "ScreenTransition"
            ) { targetScreen ->
                when (targetScreen) {
                    is ScreenDestination.Home -> {
                        HomeScreen(
                            allTasks = allTasks,
                            displayedTasks = displayedTasks,
                            filterCounts = filterCounts,
                            userName = userPrefs.userName,
                            isDarkTheme = userPrefs.isDarkTheme,
                            searchQuery = searchQuery,
                            selectedDateIso = selectedDateIso,
                            showAllDates = showAllDates,
                            selectedStatusTab = selectedStatusTab,
                            priorityFilter = priorityFilter,
                            onSearchChange = { viewModel.onSearchQueryChanged(it) },
                            onSelectDateIso = { viewModel.selectDateIso(it) },
                            onPrevWeek = { viewModel.goToPreviousWeek() },
                            onNextWeek = { viewModel.goToNextWeek() },
                            onGoToday = { viewModel.goToToday() },
                            onToggleAllDates = { viewModel.toggleShowAllDates() },
                            onSelectStatusTab = { viewModel.selectStatusTab(it) },
                            onTogglePriorityFilter = { viewModel.togglePriorityFilter(it) },
                            onResetFilters = { viewModel.resetFilters() },
                            onEditName = { viewModel.openNameDialog() },
                            onToggleTheme = { viewModel.toggleDarkTheme() },
                            onOpenAddTask = { viewModel.openAddTaskDialog() },
                            onNavigate = { viewModel.navigateTo(it) },
                            onToggleCompleted = { viewModel.toggleTaskCompletion(it) },
                            onEditTask = { viewModel.openEditTaskDialog(it) },
                            onDeleteTask = { viewModel.deleteTask(it) }
                        )
                    }

                    is ScreenDestination.Analytics -> {
                        AnalyticsScreen(
                            summary = analyticsSummary,
                            isDarkTheme = userPrefs.isDarkTheme,
                            onToggleTheme = { viewModel.toggleDarkTheme() },
                            onBackHome = { viewModel.navigateTo(ScreenDestination.Home) },
                            onOpenTask = { id -> viewModel.navigateTo(ScreenDestination.Details(id)) },
                            onJumpToDate = { iso -> viewModel.jumpToHomeDate(iso) }
                        )
                    }

                    is ScreenDestination.Details -> {
                        val detailsTask = allTasks.find { it.id == targetScreen.taskId }
                        TaskDetailsScreen(
                            task = detailsTask,
                            subtasks = subtasksByTaskId[targetScreen.taskId].orEmpty(),
                            allTasks = allTasks,
                            onBack = { viewModel.navigateBackFromDetails() },
                            onEditTask = { viewModel.openEditTaskDialog(it) },
                            onDeleteTask = { viewModel.deleteTask(it, navigateBackIfDetails = true) },
                            onToggleCompleted = { viewModel.toggleTaskCompletion(it) },
                            onAddSubtask = { id, title -> viewModel.addSubtask(id, title) },
                            onToggleSubtask = { viewModel.toggleSubtask(it) },
                            onDeleteSubtask = { viewModel.deleteSubtask(it) },
                            onSelectTask = { id -> viewModel.navigateTo(ScreenDestination.Details(id)) }
                        )
                    }
                }
            }

            if (showTaskDialog) {
                val initialSubtasks = taskToEdit?.let { subtasksByTaskId[it.id].orEmpty() }.orEmpty()
                TaskFormBottomSheet(
                    taskToEdit = taskToEdit,
                    initialSubtasks = initialSubtasks,
                    defaultDateIso = selectedDateIso,
                    onDismiss = { viewModel.closeTaskDialog() },
                    onSave = { title, desc, cat, prio, stat, dateIso, startTime, endTime, color, subtasks ->
                        viewModel.saveTask(
                            title = title,
                            description = desc,
                            category = cat,
                            priority = prio,
                            status = stat,
                            dateIso = dateIso,
                            startTime = startTime,
                            endTime = endTime,
                            colorTag = color,
                            subtasks = subtasks
                        )
                    }
                )
            }

            if (showNameDialog) {
                EditNameDialog(
                    currentName = userPrefs.userName,
                    onDismiss = { viewModel.closeNameDialog() },
                    onSave = { viewModel.saveUserName(it) }
                )
            }
        }
    }
}
