package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.data.model.SubtaskEntity
import com.example.data.model.TaskEntity
import com.example.ui.theme.TaskFlowColors
import com.example.util.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskFormBottomSheet(
    taskToEdit: TaskEntity?,
    initialSubtasks: List<SubtaskEntity>,
    defaultDateIso: String,
    onDismiss: () -> Unit,
    onSave: (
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
    ) -> Unit
) {
    val t = TaskFlowColors.tokens
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var title by remember(taskToEdit?.id) { mutableStateOf(taskToEdit?.title ?: "") }
    var description by remember(taskToEdit?.id) { mutableStateOf(taskToEdit?.description ?: "") }
    var category by remember(taskToEdit?.id) { mutableStateOf(taskToEdit?.category ?: "Client project") }
    var priority by remember(taskToEdit?.id) { mutableStateOf(taskToEdit?.priority ?: "High") }
    var status by remember(taskToEdit?.id) { mutableStateOf(taskToEdit?.status ?: "To do") }
    var dateIso by remember(taskToEdit?.id) {
        mutableStateOf(taskToEdit?.dateIso?.ifBlank { defaultDateIso } ?: defaultDateIso)
    }
    var startTime by remember(taskToEdit?.id) { mutableStateOf(taskToEdit?.startTime ?: "") }
    var endTime by remember(taskToEdit?.id) { mutableStateOf(taskToEdit?.endTime ?: "") }
    var colorTag by remember(taskToEdit?.id) { mutableStateOf(taskToEdit?.colorTag ?: "white") }

    val draftSubtasks = remember(taskToEdit?.id, initialSubtasks) {
        mutableStateListOf<SubtaskEntity>().apply { addAll(initialSubtasks) }
    }
    var newSubtaskText by remember { mutableStateOf("") }

    var showDatePicker by remember { mutableStateOf(false) }
    var showStartTimePicker by remember { mutableStateOf(false) }
    var showEndTimePicker by remember { mutableStateOf(false) }

    val categories = listOf("Client project", "Personal", "Work", "Focus")
    val priorities = listOf("High", "Medium", "Low")
    val statuses = listOf("To do", "In progress", "Under review", "Completed")
    val monoTones = listOf(
        "white" to Color.White,
        "silver" to Color(0xFFD4D4D8),
        "slate" to Color(0xFF71717A),
        "dark" to Color(0xFF27272A)
    )

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = t.textPrimary,
        unfocusedBorderColor = t.borderStrong,
        focusedLabelColor = t.textPrimary,
        unfocusedLabelColor = t.textSecondary,
        focusedTextColor = t.textPrimary,
        unfocusedTextColor = t.textPrimary,
        cursorColor = t.textPrimary
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = t.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        modifier = Modifier.testTag("task_form_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (taskToEdit == null) "Create New Task" else "Edit Task",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = t.textPrimary
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = t.textPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Task Title *") },
                placeholder = { Text("e.g. Website wireframe design") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_task_title"),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                placeholder = { Text("Add details about this task...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .testTag("input_task_description"),
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Real Date & Time Pickers
            Text(
                text = "Schedule",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = t.textSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = t.chipBg,
                border = BorderStroke(1.dp, t.chipBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { showDatePicker = true }
                    .testTag("pick_date_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.CalendarToday,
                            contentDescription = "Pick due date",
                            tint = t.textPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "${DateUtils.friendlyDateLabel(dateIso)} ($dateIso)",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = t.textPrimary
                        )
                    }
                    Text(
                        text = "Change",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = t.textSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PickerChipButton(
                    label = if (startTime.isBlank()) "Start time" else startTime,
                    hasValue = startTime.isNotBlank(),
                    onClick = { showStartTimePicker = true },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("pick_start_time_button")
                )
                PickerChipButton(
                    label = if (endTime.isBlank()) "End time" else endTime,
                    hasValue = endTime.isNotBlank(),
                    onClick = { showEndTimePicker = true },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("pick_end_time_button")
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Priority Chips
            SectionChipLabel("Priority")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                priorities.forEach { p ->
                    FormChoiceChip(label = p, selected = priority == p, onClick = { priority = p })
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Status Chips
            SectionChipLabel("Status")
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                statuses.forEach { s ->
                    FormChoiceChip(label = s, selected = status == s, onClick = { status = s })
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Category Chips
            SectionChipLabel("Category")
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { c ->
                    FormChoiceChip(label = c, selected = category == c, onClick = { category = c })
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Subtasks editor inside form
            SectionChipLabel("Subtasks (${draftSubtasks.size})")
            draftSubtasks.forEachIndexed { index, sub ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "• ${sub.title}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = t.textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { draftSubtasks.removeAt(index) }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Remove subtask",
                            tint = t.textMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = newSubtaskText,
                    onValueChange = { newSubtaskText = it },
                    placeholder = { Text("Add checklist step...") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (newSubtaskText.isNotBlank()) {
                                draftSubtasks.add(SubtaskEntity(taskId = taskToEdit?.id ?: 0, title = newSubtaskText.trim()))
                                newSubtaskText = ""
                            }
                        }
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("form_subtask_input")
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (newSubtaskText.isNotBlank()) t.accentBg else t.surfaceElevated,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(enabled = newSubtaskText.isNotBlank()) {
                            draftSubtasks.add(SubtaskEntity(taskId = taskToEdit?.id ?: 0, title = newSubtaskText.trim()))
                            newSubtaskText = ""
                        }
                        .testTag("form_add_subtask_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add checklist step",
                            tint = if (newSubtaskText.isNotBlank()) t.onAccentBg else t.textMuted
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Monochrome tone accent selector
            SectionChipLabel("Tone Accent")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                monoTones.forEach { (tag, color) ->
                    val isSelected = (colorTag == tag)
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable { colorTag = tag },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (isSelected) 3.dp else 1.dp,
                                    color = if (isSelected) t.textPrimary else t.borderStrong,
                                    shape = CircleShape
                                )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        if (newSubtaskText.isNotBlank()) {
                            draftSubtasks.add(SubtaskEntity(taskId = taskToEdit?.id ?: 0, title = newSubtaskText.trim()))
                        }
                        onSave(
                            title,
                            description,
                            category,
                            priority,
                            status,
                            dateIso,
                            startTime,
                            endTime,
                            colorTag,
                            draftSubtasks.toList()
                        )
                    }
                },
                enabled = title.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_task_button"),
                shape = RoundedCornerShape(26.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = t.accentBg,
                    contentColor = t.onAccentBg,
                    disabledContainerColor = t.surfaceElevated,
                    disabledContentColor = t.textMuted
                )
            ) {
                Text(
                    text = if (taskToEdit == null) "Create Task" else "Save Changes",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = DateUtils.isoToUtcMillis(dateIso)
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            dateIso = DateUtils.utcMillisToIso(millis)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("OK", color = t.textPrimary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel", color = t.textSecondary)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showStartTimePicker) {
        val (initH, initM) = DateUtils.parseTime12h(startTime, defaultHour = 9, defaultMinute = 0)
        TimePickerDialogWrapper(
            title = "Start time",
            initialHour = initH,
            initialMinute = initM,
            onDismiss = { showStartTimePicker = false },
            onClear = {
                startTime = ""
                showStartTimePicker = false
            },
            onConfirm = { h, m ->
                startTime = DateUtils.formatTime12h(h, m)
                showStartTimePicker = false
            }
        )
    }

    if (showEndTimePicker) {
        val (initH, initM) = DateUtils.parseTime12h(endTime, defaultHour = 10, defaultMinute = 0)
        TimePickerDialogWrapper(
            title = "End time",
            initialHour = initH,
            initialMinute = initM,
            onDismiss = { showEndTimePicker = false },
            onClear = {
                endTime = ""
                showEndTimePicker = false
            },
            onConfirm = { h, m ->
                endTime = DateUtils.formatTime12h(h, m)
                showEndTimePicker = false
            }
        )
    }
}

@Composable
private fun SectionChipLabel(text: String) {
    val t = TaskFlowColors.tokens
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
        color = t.textSecondary,
        modifier = Modifier.padding(bottom = 6.dp)
    )
}

@Composable
private fun FormChoiceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val t = TaskFlowColors.tokens
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) t.chipSelectedBg else t.chipBg,
        border = BorderStroke(1.dp, if (selected) t.chipSelectedBg else t.chipBorder),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (selected) t.chipSelectedText else t.textPrimary
            )
        }
    }
}

@Composable
private fun PickerChipButton(
    label: String,
    hasValue: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val t = TaskFlowColors.tokens
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = t.chipBg,
        border = BorderStroke(1.dp, if (hasValue) t.textPrimary else t.chipBorder),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.AccessTime,
                contentDescription = null,
                tint = if (hasValue) t.textPrimary else t.textMuted,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (hasValue) t.textPrimary else t.textSecondary,
                maxLines = 1
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimePickerDialogWrapper(
    title: String,
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onClear: () -> Unit,
    onConfirm: (Int, Int) -> Unit
) {
    val t = TaskFlowColors.tokens
    val pickerState = rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = false
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = t.surface,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = t.textPrimary
            )
        },
        text = {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                TimePicker(state = pickerState)
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(pickerState.hour, pickerState.minute) }) {
                Text("OK", color = t.textPrimary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onClear) {
                    Text("Clear", color = t.textMuted)
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel", color = t.textSecondary)
                }
            }
        }
    )
}
