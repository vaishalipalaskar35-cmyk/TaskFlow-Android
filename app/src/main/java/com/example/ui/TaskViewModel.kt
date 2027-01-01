package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.UserPreferences
import com.example.data.local.UserPreferencesState
import com.example.data.model.SubtaskEntity
import com.example.data.model.TaskEntity
import com.example.data.repository.TaskRepository
import com.example.util.DateUtils
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class ScreenDestination {
    data object Home : ScreenDestination()
    data object Analytics : ScreenDestination()
    data class Details(val taskId: Long) : ScreenDestination()
}

data class SnackbarEvent(
    val message: String,
    val actionLabel: String? = null,
    val isUndoDelete: Boolean = false
)

data class DayBarStat(
    val isoDate: String,
    val dayShort: String,
    val total: Int,
    val completed: Int,
    val isToday: Boolean
)

data class NamedCountStat(
    val label: String,
    val completed: Int,
    val total: Int
)

data class AnalyticsSummary(
    val totalTasks: Int = 0,
    val completedTasks: Int = 0,
    val completionRatePercent: Int = 0,
    val onTimeCount: Int = 0,
    val lateOrOverdueCount: Int = 0,
    val ongoingCount: Int = 0,
    val overdueIncompleteCount: Int = 0,
    val weeklyBars: List<DayBarStat> = emptyList(),
    val priorityBreakdown: List<NamedCountStat> = emptyList(),
    val categoryBreakdown: List<NamedCountStat> = emptyList(),
    val priorityTasks: List<TaskEntity> = emptyList()
)

data class HomeFilterCounts(
    val all: Int = 0,
    val todo: Int = 0,
    val inProgress: Int = 0,
    val completed: Int = 0
)

class TaskViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: TaskRepository
    private val userPreferences: UserPreferences

    init {
        val database = AppDatabase.getDatabase(application)
        repository = TaskRepository(database.taskDao())
        userPreferences = UserPreferences(application)
        viewModelScope.launch {
            repository.seedAndBackfillIfNeeded()
        }
    }

    val userPrefs: StateFlow<UserPreferencesState> = userPreferences.state

    val allTasks: StateFlow<List<TaskEntity>> = repository.allTasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSubtasks: StateFlow<List<SubtaskEntity>> = repository.allSubtasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val subtasksByTaskId: StateFlow<Map<Long, List<SubtaskEntity>>> = allSubtasks
        .map { list -> list.groupBy { it.taskId } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    private val _currentScreen = MutableStateFlow<ScreenDestination>(ScreenDestination.Home)
    val currentScreen: StateFlow<ScreenDestination> = _currentScreen.asStateFlow()

    private val _previousTab = MutableStateFlow<ScreenDestination>(ScreenDestination.Home)

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedDateIso = MutableStateFlow(DateUtils.todayIso())
    val selectedDateIso: StateFlow<String> = _selectedDateIso.asStateFlow()

    private val _showAllDates = MutableStateFlow(false)
    val showAllDates: StateFlow<Boolean> = _showAllDates.asStateFlow()

    private val _selectedStatusTab = MutableStateFlow("All")
    val selectedStatusTab: StateFlow<String> = _selectedStatusTab.asStateFlow()

    private val _priorityFilter = MutableStateFlow<String?>(null)
    val priorityFilter: StateFlow<String?> = _priorityFilter.asStateFlow()

    private val _showTaskDialog = MutableStateFlow(false)
    val showTaskDialog: StateFlow<Boolean> = _showTaskDialog.asStateFlow()

    private val _taskToEdit = MutableStateFlow<TaskEntity?>(null)
    val taskToEdit: StateFlow<TaskEntity?> = _taskToEdit.asStateFlow()

    private val _showNameDialog = MutableStateFlow(false)
    val showNameDialog: StateFlow<Boolean> = _showNameDialog.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<SnackbarEvent>(extraBufferCapacity = 4)
    val snackbarEvents: SharedFlow<SnackbarEvent> = _snackbarEvents.asSharedFlow()

    private var lastDeletedSnapshot: Pair<TaskEntity, List<SubtaskEntity>>? = null

    private val scopeTasks = combine(
        allTasks,
        searchQuery,
        selectedDateIso,
        showAllDates
    ) { tasks, query, dateIso, allDates ->
        if (query.isNotBlank()) {
            tasks.filter {
                it.title.contains(query, ignoreCase = true) ||
                    it.category.contains(query, ignoreCase = true) ||
                    it.description.contains(query, ignoreCase = true)
            }
        } else if (allDates) {
            tasks
        } else {
            tasks.filter { it.dateIso == dateIso }
        }
    }

    val homeFilterCounts: StateFlow<HomeFilterCounts> = scopeTasks
        .map { scoped ->
            HomeFilterCounts(
                all = scoped.size,
                todo = scoped.count { it.status == "To do" && !it.isCompleted },
                inProgress = scoped.count { (it.status == "In progress" || it.status == "Under review") && !it.isCompleted },
                completed = scoped.count { it.isCompleted || it.status == "Completed" }
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeFilterCounts())

    val filteredTasks: StateFlow<List<TaskEntity>> = combine(
        scopeTasks,
        selectedStatusTab,
        priorityFilter
    ) { scoped, statusTab, priority ->
        var list = scoped
        if (priority != null) {
            list = list.filter { it.priority == priority }
        }
        if (statusTab != "All") {
            list = when (statusTab) {
                "To do" -> list.filter { it.status == "To do" && !it.isCompleted }
                "In progress" -> list.filter { (it.status == "In progress" || it.status == "Under review") && !it.isCompleted }
                "Completed" -> list.filter { it.isCompleted || it.status == "Completed" }
                else -> list
            }
        }
        list
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val analyticsSummary: StateFlow<AnalyticsSummary> = allTasks
        .map { tasks ->
            val today = DateUtils.todayIso()
            val total = tasks.size
            val completed = tasks.count { it.isCompleted }
            val completionRate = if (total > 0) ((completed * 100f) / total).toInt() else 0

            val onTime = tasks.count { task ->
                task.isCompleted && (task.completedAtIso.isBlank() || task.dateIso.isBlank() || task.completedAtIso <= task.dateIso)
            }
            val completedLate = tasks.count { task ->
                task.isCompleted && task.completedAtIso.isNotBlank() && task.dateIso.isNotBlank() && task.completedAtIso > task.dateIso
            }
            val overdueIncomplete = tasks.count { task ->
                !task.isCompleted && DateUtils.isPastDate(task.dateIso, today)
            }
            val lateOrOverdue = completedLate + overdueIncomplete
            val ongoing = (total - onTime - lateOrOverdue).coerceAtLeast(0)

            val weekDays = DateUtils.weekDatesFor(today)
            val weeklyBars = weekDays.map { day ->
                val dayTasks = tasks.filter { it.dateIso == day.isoDate }
                DayBarStat(
                    isoDate = day.isoDate,
                    dayShort = day.dayName.take(1),
                    total = dayTasks.size,
                    completed = dayTasks.count { it.isCompleted },
                    isToday = day.isToday
                )
            }

            val priorityBreakdown = listOf("High", "Medium", "Low").map { level ->
                val subset = tasks.filter { it.priority == level }
                NamedCountStat(
                    label = level,
                    completed = subset.count { it.isCompleted },
                    total = subset.size
                )
            }

            val categoryBreakdown = tasks
                .groupBy { it.category.ifBlank { "General" } }
                .entries
                .sortedByDescending { it.value.size }
                .map { (cat, list) ->
                    NamedCountStat(
                        label = cat,
                        completed = list.count { it.isCompleted },
                        total = list.size
                    )
                }

            val priorityTasks = tasks
                .filter { !it.isCompleted }
                .sortedWith(
                    compareBy<TaskEntity>(
                        {
                            when (it.priority) {
                                "High" -> 0
                                "Medium" -> 1
                                else -> 2
                            }
                        },
                        { it.dateIso.ifBlank { "9999-99-99" } }
                    )
                )
                .take(5)

            AnalyticsSummary(
                totalTasks = total,
                completedTasks = completed,
                completionRatePercent = completionRate,
                onTimeCount = onTime,
                lateOrOverdueCount = lateOrOverdue,
                ongoingCount = ongoing,
                overdueIncompleteCount = overdueIncomplete,
                weeklyBars = weeklyBars,
                priorityBreakdown = priorityBreakdown,
                categoryBreakdown = categoryBreakdown,
                priorityTasks = priorityTasks
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AnalyticsSummary())

    fun navigateTo(destination: ScreenDestination) {
        val current = _currentScreen.value
        if (destination is ScreenDestination.Details && current !is ScreenDestination.Details) {
            _previousTab.value = current
        } else if (destination is ScreenDestination.Home || destination is ScreenDestination.Analytics) {
            _previousTab.value = destination
        }
        _currentScreen.value = destination
    }

    fun navigateBackFromDetails() {
        _currentScreen.value = _previousTab.value
    }

    fun jumpToHomeDate(isoDate: String) {
        _selectedDateIso.value = isoDate
        _showAllDates.value = false
        _searchQuery.value = ""
        _priorityFilter.value = null
        _selectedStatusTab.value = "All"
        navigateTo(ScreenDestination.Home)
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun selectDateIso(isoDate: String) {
        _selectedDateIso.value = isoDate
        _showAllDates.value = false
    }

    fun toggleShowAllDates() {
        _showAllDates.value = !_showAllDates.value
    }

    fun goToPreviousWeek() {
        _selectedDateIso.value = DateUtils.offsetDaysIso(-7, _selectedDateIso.value)
        _showAllDates.value = false
    }

    fun goToNextWeek() {
        _selectedDateIso.value = DateUtils.offsetDaysIso(7, _selectedDateIso.value)
        _showAllDates.value = false
    }

    fun goToToday() {
        _selectedDateIso.value = DateUtils.todayIso()
        _showAllDates.value = false
    }

    fun selectStatusTab(tab: String) {
        _selectedStatusTab.value = tab
    }

    fun togglePriorityFilter(priority: String) {
        _priorityFilter.value = if (_priorityFilter.value == priority) null else priority
    }

    fun resetFilters() {
        _searchQuery.value = ""
        _selectedStatusTab.value = "All"
        _priorityFilter.value = null
        _showAllDates.value = false
    }

    fun openAddTaskDialog() {
        _taskToEdit.value = null
        _showTaskDialog.value = true
    }

    fun openEditTaskDialog(task: TaskEntity) {
        _taskToEdit.value = task
        _showTaskDialog.value = true
    }

    fun closeTaskDialog() {
        _showTaskDialog.value = false
        _taskToEdit.value = null
    }

    fun openNameDialog() {
        _showNameDialog.value = true
    }

    fun closeNameDialog() {
        _showNameDialog.value = false
    }

    fun saveUserName(name: String) {
        userPreferences.setUserName(name)
        _showNameDialog.value = false
    }

    fun toggleDarkTheme() {
        userPreferences.toggleDarkTheme()
    }

    fun saveTask(
        title: String,
        description: String,
        category: String,
        priority: String,
        status: String,
        dateIso: String,
        startTime: String,
        endTime: String,
        colorTag: String,
        subtasks: List<SubtaskEntity>
    ) {
        viewModelScope.launch {
            val resolvedIso = dateIso.ifBlank { DateUtils.todayIso() }
            val friendlyDate = DateUtils.friendlyDateLabel(resolvedIso)
            val timeRange = DateUtils.buildTimeRange(startTime, endTime)
            val isCompleted = (status == "Completed")
            val existing = _taskToEdit.value
            if (existing != null) {
                repository.updateTaskWithSubtasks(
                    existing.copy(
                        title = title.trim(),
                        description = description.trim(),
                        category = category,
                        priority = priority,
                        status = status,
                        date = friendlyDate,
                        dateIso = resolvedIso,
                        startTime = startTime,
                        endTime = endTime,
                        timeRange = timeRange,
                        isCompleted = isCompleted,
                        isToday = (resolvedIso == DateUtils.todayIso()),
                        colorTag = colorTag
                    ),
                    subtasks
                )
            } else {
                repository.insertTaskWithSubtasks(
                    TaskEntity(
                        title = title.trim(),
                        description = description.trim(),
                        category = category,
                        priority = priority,
                        status = status,
                        date = friendlyDate,
                        dateIso = resolvedIso,
                        startTime = startTime,
                        endTime = endTime,
                        timeRange = timeRange,
                        isCompleted = isCompleted,
                        isToday = (resolvedIso == DateUtils.todayIso()),
                        inSchedule = true,
                        colorTag = colorTag,
                        iconType = "edit"
                    ),
                    subtasks.map { it.title }
                )
                // Jump calendar to the newly created task's date if currently filtering by a single day
                if (!_showAllDates.value) {
                    _selectedDateIso.value = resolvedIso
                }
            }
            closeTaskDialog()
        }
    }

    fun toggleTaskCompletion(task: TaskEntity) {
        viewModelScope.launch {
            repository.toggleTaskCompleted(task)
        }
    }

    fun deleteTask(task: TaskEntity, navigateBackIfDetails: Boolean = false) {
        viewModelScope.launch {
            val snapshot = repository.deleteTaskWithSnapshot(task)
            lastDeletedSnapshot = snapshot
            if (navigateBackIfDetails && _currentScreen.value is ScreenDestination.Details) {
                _currentScreen.value = _previousTab.value
            }
            _snackbarEvents.emit(
                SnackbarEvent(
                    message = "Deleted \"${task.title}\"",
                    actionLabel = "Undo",
                    isUndoDelete = true
                )
            )
        }
    }

    fun undoLastDelete() {
        val snapshot = lastDeletedSnapshot ?: return
        lastDeletedSnapshot = null
        viewModelScope.launch {
            repository.restoreTaskWithSubtasks(snapshot.first, snapshot.second)
        }
    }

    fun addSubtask(taskId: Long, title: String) {
        viewModelScope.launch {
            repository.addSubtask(taskId, title)
        }
    }

    fun toggleSubtask(subtask: SubtaskEntity) {
        viewModelScope.launch {
            repository.toggleSubtask(subtask)
        }
    }

    fun deleteSubtask(subtask: SubtaskEntity) {
        viewModelScope.launch {
            repository.deleteSubtask(subtask)
        }
    }
}
