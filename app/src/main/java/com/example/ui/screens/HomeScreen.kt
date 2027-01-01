package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.TaskEntity
import com.example.ui.HomeFilterCounts
import com.example.ui.ScreenDestination
import com.example.ui.components.AppHeader
import com.example.ui.components.HomeCalendarWidget
import com.example.ui.components.PrioritiesHighlightCard
import com.example.ui.components.ScheduleHighlightCard
import com.example.ui.components.SearchBarField
import com.example.ui.components.TaskCardItem
import com.example.ui.theme.TaskFlowColors
import com.example.util.DateUtils

@Composable
fun HomeScreen(
    allTasks: List<TaskEntity>,
    displayedTasks: List<TaskEntity>,
    filterCounts: HomeFilterCounts,
    userName: String,
    isDarkTheme: Boolean,
    searchQuery: String,
    selectedDateIso: String,
    showAllDates: Boolean,
    selectedStatusTab: String,
    priorityFilter: String?,
    onSearchChange: (String) -> Unit,
    onSelectDateIso: (String) -> Unit,
    onPrevWeek: () -> Unit,
    onNextWeek: () -> Unit,
    onGoToday: () -> Unit,
    onToggleAllDates: () -> Unit,
    onSelectStatusTab: (String) -> Unit,
    onTogglePriorityFilter: (String) -> Unit,
    onResetFilters: () -> Unit,
    onEditName: () -> Unit,
    onToggleTheme: () -> Unit,
    onOpenAddTask: () -> Unit,
    onNavigate: (ScreenDestination) -> Unit,
    onToggleCompleted: (TaskEntity) -> Unit,
    onEditTask: (TaskEntity) -> Unit,
    onDeleteTask: (TaskEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val t = TaskFlowColors.tokens
    val greeting = remember(userName) { "${DateUtils.greetingForCurrentHour()}, $userName" }
    val pendingTodayCount = remember(allTasks) {
        val today = DateUtils.todayIso()
        allTasks.count { !it.isCompleted && it.dateIso == today }
    }
    val inScheduleTotal = allTasks.size
    val completedTotal = allTasks.count { it.isCompleted }
    val highPriorityTotal = allTasks.count { it.priority == "High" }
    val highPriorityCompleted = allTasks.count { it.priority == "High" && it.isCompleted }

    val subtitle = when (pendingTodayCount) {
        0 -> "All clear for today"
        1 -> "1 task left today"
        else -> "$pendingTodayCount tasks left today"
    }

    val sectionHeading = when {
        searchQuery.isNotBlank() -> "Search Results (${displayedTasks.size})"
        showAllDates && priorityFilter != null -> "$priorityFilter Priority (${displayedTasks.size})"
        showAllDates && selectedStatusTab != "All" -> "$selectedStatusTab (${displayedTasks.size})"
        showAllDates -> "All Tasks (${displayedTasks.size})"
        priorityFilter != null -> "${DateUtils.friendlyDateLabel(selectedDateIso)} • $priorityFilter (${displayedTasks.size})"
        else -> "${DateUtils.friendlyDateLabel(selectedDateIso)} (${displayedTasks.size})"
    }

    val hasActiveFilter = searchQuery.isNotBlank() ||
        selectedStatusTab != "All" ||
        priorityFilter != null

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(t.canvas)
            .testTag("home_screen")
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                AppHeader(
                    greeting = greeting,
                    subtitle = subtitle,
                    isDarkTheme = isDarkTheme,
                    onEditName = onEditName,
                    onToggleTheme = onToggleTheme,
                    onAddTask = onOpenAddTask
                )
            }

            item {
                SearchBarField(
                    query = searchQuery,
                    onQueryChange = onSearchChange
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ScheduleHighlightCard(
                        countLabel = "$completedTotal/$inScheduleTotal",
                        title = "All Scheduled",
                        subtitle = if (inScheduleTotal == 1) "1 task" else "$inScheduleTotal tasks",
                        isActive = showAllDates && priorityFilter == null,
                        onClick = {
                            if (priorityFilter != null) onTogglePriorityFilter(priorityFilter)
                            if (!showAllDates) onToggleAllDates() else onResetFilters()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(132.dp)
                    )

                    PrioritiesHighlightCard(
                        countLabel = "$highPriorityCompleted/$highPriorityTotal",
                        title = "High Priority",
                        subtitle = if (highPriorityTotal == 1) "1 task" else "$highPriorityTotal tasks",
                        isActive = priorityFilter == "High",
                        onClick = {
                            onTogglePriorityFilter("High")
                            if (!showAllDates && priorityFilter != "High") {
                                onToggleAllDates()
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(132.dp)
                    )
                }
            }

            item {
                Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                    HomeCalendarWidget(
                        selectedDateIso = selectedDateIso,
                        showAllDates = showAllDates,
                        allTasks = allTasks,
                        filterCounts = filterCounts,
                        selectedStatus = selectedStatusTab,
                        onSelectDate = onSelectDateIso,
                        onPrevWeek = onPrevWeek,
                        onNextWeek = onNextWeek,
                        onGoToday = onGoToday,
                        onToggleAllDates = onToggleAllDates,
                        onSelectStatus = onSelectStatusTab
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = sectionHeading,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = t.textPrimary,
                        modifier = Modifier.weight(1f)
                    )

                    if (hasActiveFilter) {
                        Text(
                            text = "Reset",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = t.textPrimary,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onResetFilters)
                                .padding(horizontal = 10.dp, vertical = 10.dp)
                                .testTag("reset_filter_button")
                        )
                    }
                }
            }

            if (displayedTasks.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        shape = RoundedCornerShape(20.dp),
                        color = t.surface,
                        border = BorderStroke(1.dp, t.border)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.EventAvailable,
                                contentDescription = null,
                                tint = t.textMuted,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = when {
                                    searchQuery.isNotBlank() -> "No tasks match \"$searchQuery\""
                                    priorityFilter != null -> "No $priorityFilter priority tasks here"
                                    showAllDates -> "No tasks match this filter"
                                    else -> "No tasks scheduled for ${DateUtils.friendlyDateLabel(selectedDateIso)}"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = t.textSecondary
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(
                                onClick = onOpenAddTask,
                                shape = RoundedCornerShape(20.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = t.accentBg,
                                    contentColor = t.onAccentBg
                                ),
                                modifier = Modifier.testTag("empty_add_task_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (showAllDates) "Create Task"
                                    else "Add for ${DateUtils.shortDateLabel(selectedDateIso)}",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            } else {
                items(displayedTasks, key = { it.id }) { task ->
                    Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                        TaskCardItem(
                            task = task,
                            showDateBadge = showAllDates || searchQuery.isNotBlank(),
                            onClick = { onNavigate(ScreenDestination.Details(task.id)) },
                            onToggleCompleted = { onToggleCompleted(task) },
                            onEdit = { onEditTask(task) },
                            onDelete = { onDeleteTask(task) }
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}
