package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SubtaskEntity
import com.example.data.model.TaskEntity
import com.example.ui.components.DonutProgressChart
import com.example.ui.theme.TaskFlowColors
import com.example.util.DateUtils

@Composable
fun TaskDetailsScreen(
    task: TaskEntity?,
    subtasks: List<SubtaskEntity>,
    allTasks: List<TaskEntity>,
    onBack: () -> Unit,
    onEditTask: (TaskEntity) -> Unit,
    onDeleteTask: (TaskEntity) -> Unit,
    onToggleCompleted: (TaskEntity) -> Unit,
    onAddSubtask: (Long, String) -> Unit,
    onToggleSubtask: (SubtaskEntity) -> Unit,
    onDeleteSubtask: (SubtaskEntity) -> Unit,
    onSelectTask: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val t = TaskFlowColors.tokens
    var newSubtaskTitle by remember(task?.id) { mutableStateOf("") }

    if (task == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(t.canvas),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Task not found", color = t.textSecondary, style = MaterialTheme.typography.bodyLarge)
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onBack,
                    colors = ButtonDefaults.buttonColors(containerColor = t.accentBg, contentColor = t.onAccentBg)
                ) {
                    Text("Go Back")
                }
            }
        }
        return
    }

    val isOverdue = !task.isCompleted && DateUtils.isPastDate(task.dateIso)
    val doneSubtasks = subtasks.count { it.isCompleted }
    val remainingSubtasks = subtasks.size - doneSubtasks
    val livePercent = when {
        subtasks.isNotEmpty() -> (doneSubtasks * 100) / subtasks.size
        task.isCompleted -> 100
        else -> 0
    }
    val priorityTasks = allTasks.filter { it.id != task.id && !it.isCompleted }.take(3)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(t.canvas)
            .testTag("task_details_screen")
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top bar with Back, Edit, Delete
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = t.surface,
                        border = BorderStroke(1.dp, t.border),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onBack)
                            .testTag("back_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = t.textPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Text(
                        text = "Task Details",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = t.textPrimary
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = CircleShape,
                            color = t.surface,
                            border = BorderStroke(1.dp, t.border),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable { onEditTask(task) }
                                .testTag("edit_task_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit task",
                                    tint = t.textPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = t.surface,
                            border = BorderStroke(1.dp, t.border),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable { onDeleteTask(task) }
                                .testTag("delete_task_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = "Delete task",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Title, pills, description
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Text(
                        text = task.category,
                        style = MaterialTheme.typography.labelMedium,
                        color = t.textMuted
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = t.textPrimary,
                        textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                        lineHeight = 28.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DetailPill(text = "${task.priority} Priority", inverted = isOverdue)
                        DetailPill(text = if (isOverdue) "Overdue" else task.status, inverted = false)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.CalendarToday,
                                contentDescription = null,
                                tint = t.textSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = DateUtils.friendlyDateLabel(task.dateIso),
                                style = MaterialTheme.typography.bodySmall,
                                color = t.textSecondary
                            )
                        }
                        if (task.timeRange.isNotBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.AccessTime,
                                    contentDescription = null,
                                    tint = t.textSecondary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = task.timeRange,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = t.textSecondary
                                )
                            }
                        }
                    }

                    if (task.description.isNotBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = task.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = t.textSecondary,
                            lineHeight = 20.sp
                        )
                    }
                }
            }

            // Live Task Progress Donut
            item {
                Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                    DonutProgressChart(
                        onTimeCount = if (subtasks.isNotEmpty()) doneSubtasks else if (task.isCompleted) 1 else 0,
                        lateCount = if (isOverdue && subtasks.isNotEmpty()) remainingSubtasks else if (isOverdue) 1 else 0,
                        ongoingCount = if (!isOverdue && subtasks.isNotEmpty()) remainingSubtasks else if (!isOverdue && !task.isCompleted) 1 else 0,
                        centerPercent = livePercent,
                        centerCaption = if (subtasks.isNotEmpty()) "$doneSubtasks/${subtasks.size}" else "status",
                        legendLabels = Triple("Completed", "Overdue", "Remaining")
                    )
                }
            }

            // Interactive Subtasks Checklist
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = t.surface,
                    border = BorderStroke(1.dp, t.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .testTag("subtasks_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Subtasks",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = t.textPrimary
                            )
                            Text(
                                text = if (subtasks.isEmpty()) "0 items" else "$doneSubtasks/${subtasks.size} done",
                                style = MaterialTheme.typography.labelSmall,
                                color = t.textSecondary
                            )
                        }

                        if (subtasks.isNotEmpty()) {
                            LinearProgressIndicator(
                                progress = { doneSubtasks.toFloat() / subtasks.size },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = t.chartOnTime,
                                trackColor = t.chartTrack,
                                strokeCap = StrokeCap.Round
                            )
                        }

                        if (subtasks.isEmpty()) {
                            Text(
                                text = "Break this task into smaller steps below.",
                                style = MaterialTheme.typography.bodySmall,
                                color = t.textMuted,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        } else {
                            subtasks.forEach { subtask ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(t.surfaceElevated.copy(alpha = 0.55f))
                                        .clickable { onToggleSubtask(subtask) }
                                        .padding(start = 2.dp, end = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .size(48.dp)
                                            .testTag("subtask_check_${subtask.id}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .border(
                                                    1.5.dp,
                                                    if (subtask.isCompleted) t.textPrimary else t.textMuted,
                                                    RoundedCornerShape(6.dp)
                                                )
                                                .background(if (subtask.isCompleted) t.textPrimary else Color.Transparent),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (subtask.isCompleted) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = "Subtask done",
                                                    tint = t.canvas,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                    }

                                    Text(
                                        text = subtask.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (subtask.isCompleted) t.textMuted else t.textPrimary,
                                        textDecoration = if (subtask.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                                        modifier = Modifier.weight(1f)
                                    )

                                    IconButton(
                                        onClick = { onDeleteSubtask(subtask) },
                                        modifier = Modifier.testTag("subtask_delete_${subtask.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Remove subtask",
                                            tint = t.textMuted,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Inline add subtask
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = newSubtaskTitle,
                                onValueChange = { newSubtaskTitle = it },
                                placeholder = { Text("Add a subtask...") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = t.textPrimary,
                                    unfocusedBorderColor = t.borderStrong,
                                    focusedTextColor = t.textPrimary,
                                    unfocusedTextColor = t.textPrimary,
                                    cursorColor = t.textPrimary
                                ),
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Sentences,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        if (newSubtaskTitle.isNotBlank()) {
                                            onAddSubtask(task.id, newSubtaskTitle)
                                            newSubtaskTitle = ""
                                        }
                                    }
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("input_new_subtask")
                            )

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (newSubtaskTitle.isNotBlank()) t.accentBg else t.surfaceElevated,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable(enabled = newSubtaskTitle.isNotBlank()) {
                                        onAddSubtask(task.id, newSubtaskTitle)
                                        newSubtaskTitle = ""
                                    }
                                    .testTag("add_subtask_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Add subtask",
                                        tint = if (newSubtaskTitle.isNotBlank()) t.onAccentBg else t.textMuted,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Primary CTA
            item {
                Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                    Button(
                        onClick = { onToggleCompleted(task) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("toggle_complete_button"),
                        shape = RoundedCornerShape(26.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = t.accentBg,
                            contentColor = t.onAccentBg
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (task.isCompleted) "Reopen Task" else "Mark as Completed",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }

            // Other pending tasks
            if (priorityTasks.isNotEmpty()) {
                item {
                    Text(
                        text = "Other Pending Tasks",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = t.textPrimary,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }

                items(priorityTasks.size) { index ->
                    val pTask = priorityTasks[index]
                    val isPrimary = (index % 2 == 0)
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (isPrimary) t.cardPrimary else t.cardInverted,
                        border = BorderStroke(
                            1.dp,
                            if (isPrimary) t.cardPrimaryBorder else t.cardInvertedBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { onSelectTask(pTask.id) }
                            .testTag("priority_task_card_${pTask.id}")
                    ) {
                        val fg = if (isPrimary) t.onCardPrimary else t.onCardInverted
                        val sub = if (isPrimary) t.onCardPrimarySub else t.onCardInvertedSub
                        val track = if (isPrimary) t.cardPrimaryBorder else t.cardInvertedBadge
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Text(
                                text = pTask.title,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = fg
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = DateUtils.friendlyDateLabel(pTask.dateIso),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = sub
                                )
                                Text(
                                    text = if (pTask.totalCount > 0) "${pTask.completedCount}/${pTask.totalCount} subtasks" else pTask.priority,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = fg
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { (pTask.progressPercent / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = fg,
                                trackColor = track,
                                strokeCap = StrokeCap.Round
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun DetailPill(text: String, inverted: Boolean) {
    val t = TaskFlowColors.tokens
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (inverted) t.accentBg else t.chipBg,
        border = BorderStroke(1.dp, if (inverted) t.accentBg else t.chipBorder)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = if (inverted) t.onAccentBg else t.textPrimary,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}
