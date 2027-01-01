package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TaskEntity
import com.example.ui.HomeFilterCounts
import com.example.ui.theme.TaskFlowColors
import com.example.util.DateUtils

@Composable
fun HomeCalendarWidget(
    selectedDateIso: String,
    showAllDates: Boolean,
    allTasks: List<TaskEntity>,
    filterCounts: HomeFilterCounts,
    selectedStatus: String,
    onSelectDate: (String) -> Unit,
    onPrevWeek: () -> Unit,
    onNextWeek: () -> Unit,
    onGoToday: () -> Unit,
    onToggleAllDates: () -> Unit,
    onSelectStatus: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val t = TaskFlowColors.tokens
    val weekDays = remember(selectedDateIso) { DateUtils.weekDatesFor(selectedDateIso) }
    val monthLabel = remember(selectedDateIso) { DateUtils.monthYearLabel(selectedDateIso) }
    val weekLabel = remember(selectedDateIso) { DateUtils.weekOfYearLabel(selectedDateIso) }
    val tasksByDate = remember(allTasks) { allTasks.groupBy { it.dateIso } }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .testTag("home_calendar_widget"),
        shape = RoundedCornerShape(24.dp),
        color = t.surface,
        border = BorderStroke(1.dp, t.border)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp)
        ) {
            // Month + week nav row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(t.surfaceElevated),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CalendarMonth,
                            contentDescription = "Calendar",
                            tint = t.textPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = monthLabel,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = t.textPrimary
                        )
                        Text(
                            text = if (showAllDates) "$weekLabel • Showing all dates" else weekLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = t.textSecondary
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onPrevWeek,
                        modifier = Modifier.testTag("calendar_prev_week")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Previous week",
                            tint = t.textPrimary
                        )
                    }
                    IconButton(
                        onClick = onNextWeek,
                        modifier = Modifier.testTag("calendar_next_week")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Next week",
                            tint = t.textPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Quick scope chips: Today & All Dates
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val isTodayActive = !showAllDates && selectedDateIso == DateUtils.todayIso()
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isTodayActive) t.chipSelectedBg else t.chipBg,
                    border = BorderStroke(1.dp, if (isTodayActive) t.chipSelectedBg else t.chipBorder),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onGoToday)
                        .testTag("calendar_today_chip")
                ) {
                    Text(
                        text = "Today",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (isTodayActive) t.chipSelectedText else t.textPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (showAllDates) t.chipSelectedBg else t.chipBg,
                    border = BorderStroke(1.dp, if (showAllDates) t.chipSelectedBg else t.chipBorder),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onToggleAllDates)
                        .testTag("calendar_all_dates_chip")
                ) {
                    Text(
                        text = "All Dates",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (showAllDates) t.chipSelectedText else t.textPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Real Mon–Sun week strip with actual per-day task dots
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                weekDays.forEach { day ->
                    val isSelected = !showAllDates && (day.isoDate == selectedDateIso)
                    val dayTasks = tasksByDate[day.isoDate].orEmpty()
                    val hasPending = dayTasks.any { !it.isCompleted }
                    val allDone = dayTasks.isNotEmpty() && !hasPending

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 2.dp)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isSelected) t.chipSelectedBg else t.surfaceElevated)
                            .border(
                                width = if (day.isToday && !isSelected) 1.5.dp else 0.dp,
                                color = if (day.isToday && !isSelected) t.textPrimary else Color.Transparent,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { onSelectDate(day.isoDate) }
                            .padding(vertical = 10.dp)
                            .testTag("cal_day_${day.isoDate}")
                    ) {
                        Text(
                            text = day.dayName.take(3),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = if (isSelected) t.chipSelectedText.copy(alpha = 0.7f) else t.textSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${day.dayNumber}",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = if (isSelected || day.isToday) FontWeight.Bold else FontWeight.SemiBold
                            ),
                            color = if (isSelected) t.chipSelectedText else t.textPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        hasPending && isSelected -> t.chipSelectedText
                                        hasPending -> t.textPrimary
                                        else -> Color.Transparent
                                    }
                                )
                                .border(
                                    width = if (allDone) 1.dp else 0.dp,
                                    color = if (allDone) {
                                        if (isSelected) t.chipSelectedText else t.textMuted
                                    } else Color.Transparent,
                                    shape = CircleShape
                                )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Status filter pills scoped to current day (or All Dates)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CalendarFilterPill(
                    label = "All",
                    count = filterCounts.all,
                    isSelected = selectedStatus == "All",
                    onClick = { onSelectStatus("All") },
                    modifier = Modifier.weight(1f)
                )
                CalendarFilterPill(
                    label = "To do",
                    count = filterCounts.todo,
                    isSelected = selectedStatus == "To do",
                    onClick = { onSelectStatus("To do") },
                    modifier = Modifier.weight(1f)
                )
                CalendarFilterPill(
                    label = "Active",
                    count = filterCounts.inProgress,
                    isSelected = selectedStatus == "In progress",
                    onClick = { onSelectStatus("In progress") },
                    modifier = Modifier.weight(1f)
                )
                CalendarFilterPill(
                    label = "Done",
                    count = filterCounts.completed,
                    isSelected = selectedStatus == "Completed",
                    onClick = { onSelectStatus("Completed") },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun CalendarFilterPill(
    label: String,
    count: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val t = TaskFlowColors.tokens
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) t.chipSelectedBg else t.chipBg,
        border = BorderStroke(1.dp, if (isSelected) t.chipSelectedBg else t.chipBorder),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag("filter_pill_$label")
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 11.sp
                ),
                color = if (isSelected) t.chipSelectedText else t.textSecondary,
                maxLines = 1
            )
            Text(
                text = "$count",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                ),
                color = if (isSelected) t.chipSelectedText else t.textPrimary
            )
        }
    }
}

@Composable
fun EditNameDialog(
    currentName: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    val t = TaskFlowColors.tokens
    var name by remember(currentName) { mutableStateOf(currentName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = t.surface,
        titleContentColor = t.textPrimary,
        textContentColor = t.textSecondary,
        title = {
            Text(
                text = "Personalize greeting",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= 24) name = it },
                label = { Text("Your name") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = t.textPrimary,
                    unfocusedBorderColor = t.borderStrong,
                    focusedLabelColor = t.textPrimary,
                    unfocusedLabelColor = t.textSecondary,
                    focusedTextColor = t.textPrimary,
                    unfocusedTextColor = t.textPrimary,
                    cursorColor = t.textPrimary
                ),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_user_name")
            )
        },
        confirmButton = {
            Button(
                onClick = { onSave(name) },
                enabled = name.isNotBlank(),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = t.accentBg,
                    contentColor = t.onAccentBg
                ),
                modifier = Modifier.testTag("save_user_name_button")
            ) {
                Text("Save", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = t.textSecondary)
            }
        }
    )
}
