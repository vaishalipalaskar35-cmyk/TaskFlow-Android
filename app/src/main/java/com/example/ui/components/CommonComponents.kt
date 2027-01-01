package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.TaskEntity
import com.example.ui.ScreenDestination
import com.example.ui.theme.TaskFlowColors
import com.example.util.DateUtils

@Composable
fun AppHeader(
    greeting: String,
    subtitle: String,
    isDarkTheme: Boolean,
    onEditName: () -> Unit,
    onToggleTheme: () -> Unit,
    onAddTask: () -> Unit,
    modifier: Modifier = Modifier
) {
    val t = TaskFlowColors.tokens
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onEditName)
                .padding(vertical = 4.dp)
                .testTag("header_profile_button")
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(t.surfaceElevated)
                    .border(2.dp, t.borderStrong, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.avatar_lily),
                    contentDescription = "Profile avatar, tap to edit name",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = greeting,
                        style = MaterialTheme.typography.bodySmall,
                        color = t.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit display name",
                        tint = t.textMuted,
                        modifier = Modifier.size(12.dp)
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = t.textPrimary,
                    lineHeight = 26.sp
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Light / Dark Monochrome Toggle
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = t.surface,
                border = BorderStroke(1.dp, t.border),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onToggleTheme)
                    .testTag("theme_toggle_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = if (isDarkTheme) "Switch to light monochrome" else "Switch to dark monochrome",
                        tint = t.textPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Quick Add Task Button
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = t.accentBg,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onAddTask)
                    .testTag("header_add_task_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add new task",
                        tint = t.onAccentBg,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun SearchBarField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String = "Search all tasks...",
    modifier: Modifier = Modifier
) {
    val t = TaskFlowColors.tokens
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .height(50.dp)
            .testTag("search_bar"),
        shape = RoundedCornerShape(25.dp),
        color = t.cardPrimary,
        shadowElevation = if (t.isDark) 2.dp else 1.dp,
        border = BorderStroke(1.dp, t.cardPrimaryBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 16.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search",
                tint = t.onCardPrimaryMuted,
                modifier = Modifier.size(20.dp)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = t.onCardPrimaryMuted
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = t.onCardPrimary),
                    cursorBrush = SolidColor(t.onCardPrimary),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_input")
                )
            }

            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.testTag("clear_search_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Clear,
                        contentDescription = "Clear search",
                        tint = t.onCardPrimarySub,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ScheduleHighlightCard(
    countLabel: String,
    title: String = "In Schedule",
    subtitle: String,
    isActive: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val t = TaskFlowColors.tokens
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("in_schedule_card"),
        shape = RoundedCornerShape(22.dp),
        color = t.cardPrimary,
        border = BorderStroke(if (isActive) 2.dp else 1.dp, if (isActive) t.onCardPrimary else t.cardPrimaryBorder),
        shadowElevation = if (t.isDark) 3.dp else 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(t.cardPrimaryBadge),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AccessTime,
                        contentDescription = null,
                        tint = t.onCardPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = t.cardPrimaryBadge
                ) {
                    Text(
                        text = countLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = t.onCardPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = t.onCardPrimary,
                        maxLines = 1
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = t.onCardPrimarySub,
                        maxLines = 1
                    )
                }
                ScheduleGraphic(modifier = Modifier.size(40.dp))
            }
        }
    }
}

@Composable
fun PrioritiesHighlightCard(
    countLabel: String,
    title: String = "High Priority",
    subtitle: String,
    isActive: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val t = TaskFlowColors.tokens
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("high_priorities_card"),
        shape = RoundedCornerShape(22.dp),
        color = t.cardInverted,
        border = BorderStroke(if (isActive) 2.dp else 1.dp, if (isActive) t.onCardInverted else t.cardInvertedBorder),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(t.cardInvertedBadge),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = t.onCardInverted,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = t.cardInvertedBadge
                ) {
                    Text(
                        text = countLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = t.onCardInverted,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = t.onCardInverted,
                        maxLines = 1
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = t.onCardInvertedSub,
                        maxLines = 1
                    )
                }
                WorkspaceGraphic(modifier = Modifier.size(40.dp))
            }
        }
    }
}

@Composable
private fun ScheduleGraphic(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawRoundRect(
            color = Color(0xFFE4E4E7),
            topLeft = Offset(w * 0.12f, h * 0.3f),
            size = Size(w * 0.78f, h * 0.56f),
            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
        )
        drawRoundRect(
            color = Color(0xFF18181B),
            topLeft = Offset(w * 0.24f, h * 0.42f),
            size = Size(w * 0.54f, h * 0.32f),
            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
        )
        drawCircle(
            color = Color(0xFF09090B),
            radius = w * 0.11f,
            center = Offset(w * 0.78f, h * 0.24f)
        )
    }
}

@Composable
private fun WorkspaceGraphic(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawRoundRect(
            color = Color(0xFF27272A),
            topLeft = Offset(w * 0.1f, h * 0.26f),
            size = Size(w * 0.8f, h * 0.58f),
            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
        )
        drawCircle(
            color = Color.White,
            radius = w * 0.14f,
            center = Offset(w * 0.66f, h * 0.46f)
        )
    }
}

@Composable
fun TaskCardItem(
    task: TaskEntity,
    showDateBadge: Boolean = false,
    onClick: () -> Unit,
    onToggleCompleted: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val t = TaskFlowColors.tokens
    var menuExpanded by remember { mutableStateOf(false) }
    val isOverdue = !task.isCompleted && DateUtils.isPastDate(task.dateIso)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("task_item_${task.id}"),
        shape = RoundedCornerShape(20.dp),
        color = t.cardPrimary,
        shadowElevation = if (t.isDark) 2.dp else 1.dp,
        border = BorderStroke(1.dp, if (isOverdue) t.onCardPrimary else t.cardPrimaryBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    // Accessible 48.dp touch target around 24.dp visual checkbox
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onToggleCompleted)
                            .testTag("task_checkbox_${task.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .border(
                                    1.5.dp,
                                    if (task.isCompleted) t.onCardPrimary else t.onCardPrimaryMuted,
                                    RoundedCornerShape(7.dp)
                                )
                                .background(if (task.isCompleted) t.onCardPrimary else Color.Transparent),
                            contentAlignment = Alignment.Center
                        ) {
                            if (task.isCompleted) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Completed",
                                    tint = t.cardPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (task.isCompleted) t.onCardPrimaryMuted else t.onCardPrimary,
                        textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable { menuExpanded = true }
                            .testTag("task_menu_${task.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(t.cardPrimaryBadge),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when (task.iconType) {
                                    "star" -> Icons.Default.Star
                                    "calendar" -> Icons.Default.DateRange
                                    else -> Icons.Default.Edit
                                },
                                contentDescription = "Task actions",
                                tint = t.onCardPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        containerColor = t.surface
                    ) {
                        DropdownMenuItem(
                            text = { Text("Edit Task", color = t.textPrimary) },
                            onClick = {
                                menuExpanded = false
                                onEdit()
                            }
                        )
                        DropdownMenuItem(
                            text = {
                                Text(
                                    if (task.isCompleted) "Mark Incomplete" else "Mark Done",
                                    color = t.textPrimary
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onToggleCompleted()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Delete", color = MaterialTheme.colorScheme.error) },
                            onClick = {
                                menuExpanded = false
                                onDelete()
                            }
                        )
                    }
                }
            }

            if (task.description.isNotBlank()) {
                Text(
                    text = task.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = t.onCardPrimarySub,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 19.sp,
                    modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 10.dp)
                )
            }

            // Metadata pills row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 8.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showDateBadge || isOverdue) {
                    val label = if (isOverdue) {
                        "Overdue • ${DateUtils.shortDateLabel(task.dateIso)}"
                    } else {
                        DateUtils.friendlyDateLabel(task.dateIso)
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isOverdue) t.onCardPrimary else t.cardPrimaryBadge
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CalendarToday,
                                contentDescription = null,
                                tint = if (isOverdue) t.cardPrimary else t.onCardPrimary,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (isOverdue) t.cardPrimary else t.onCardPrimary
                            )
                        }
                    }
                }

                if (task.timeRange.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = t.cardPrimaryBadge,
                        border = BorderStroke(1.dp, t.cardPrimaryBorder)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AccessTime,
                                contentDescription = null,
                                tint = t.onCardPrimary,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = task.timeRange,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                color = t.onCardPrimary,
                                maxLines = 1
                            )
                        }
                    }
                }

                if (task.totalCount > 0) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = t.cardPrimaryBadge,
                        border = BorderStroke(1.dp, t.cardPrimaryBorder)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CheckBox,
                                contentDescription = null,
                                tint = t.onCardPrimary,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${task.completedCount}/${task.totalCount}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = t.onCardPrimary
                            )
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = t.cardPrimaryBadge,
                        border = BorderStroke(1.dp, t.cardPrimaryBorder)
                    ) {
                        Text(
                            text = task.priority,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                            color = t.onCardPrimary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DonutProgressChart(
    onTimeCount: Int,
    lateCount: Int,
    ongoingCount: Int,
    centerPercent: Int,
    centerCaption: String = "",
    legendLabels: Triple<String, String, String> = Triple("On time", "Past deadline", "Ongoing"),
    modifier: Modifier = Modifier
) {
    val t = TaskFlowColors.tokens
    val total = (onTimeCount + lateCount + ongoingCount).coerceAtLeast(1)
    val hasData = (onTimeCount + lateCount + ongoingCount) > 0

    val targetOnTime by animateFloatAsState(
        targetValue = if (hasData) onTimeCount.toFloat() / total else 0f,
        animationSpec = tween(durationMillis = 450),
        label = "onTimeSweep"
    )
    val targetLate by animateFloatAsState(
        targetValue = if (hasData) lateCount.toFloat() / total else 0f,
        animationSpec = tween(durationMillis = 450),
        label = "lateSweep"
    )
    val targetOngoing by animateFloatAsState(
        targetValue = if (hasData) ongoingCount.toFloat() / total else 0f,
        animationSpec = tween(durationMillis = 450),
        label = "ongoingSweep"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp)),
        shape = RoundedCornerShape(22.dp),
        color = t.surface,
        border = BorderStroke(1.dp, t.border)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(136.dp)
                    .testTag("donut_chart"),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(118.dp)) {
                    val strokeWidth = 16.dp.toPx()
                    val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                    val offset = Offset(strokeWidth / 2f, strokeWidth / 2f)

                    // Base ring track
                    drawArc(
                        color = t.chartTrack,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = offset,
                        size = arcSize,
                        style = Stroke(width = strokeWidth)
                    )

                    if (hasData) {
                        val activeSegments = listOf(
                            targetOnTime to t.chartOnTime,
                            targetLate to t.chartLate,
                            targetOngoing to t.chartOngoing
                        ).filter { it.first > 0.005f }

                        val gap = if (activeSegments.size > 1) 4f else 0f
                        var currentStart = -90f
                        activeSegments.forEach { (fraction, color) ->
                            val sweep = (fraction * 360f - gap).coerceAtLeast(1f)
                            drawArc(
                                color = color,
                                startAngle = currentStart,
                                sweepAngle = sweep,
                                useCenter = false,
                                topLeft = offset,
                                size = arcSize,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                            currentStart += fraction * 360f
                        }
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$centerPercent%",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = t.textPrimary
                    )
                    if (centerCaption.isNotBlank()) {
                        Text(
                            text = centerCaption,
                            style = MaterialTheme.typography.labelSmall,
                            color = t.textMuted
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                LegendItem(color = t.chartOnTime, label = legendLabels.first, count = onTimeCount)
                LegendItem(color = t.chartLate, label = legendLabels.second, count = lateCount)
                LegendItem(color = t.chartOngoing, label = legendLabels.third, count = ongoingCount)
            }
        }
    }
}

@Composable
private fun LegendItem(
    color: Color,
    label: String,
    count: Int
) {
    val t = TaskFlowColors.tokens
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(color)
                    .border(1.dp, t.borderStrong, RoundedCornerShape(3.dp))
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = t.textSecondary
            )
        }
        Text(
            text = "$count",
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
            color = t.textPrimary
        )
    }
}

@Composable
fun AppBottomNav(
    currentScreen: ScreenDestination,
    onNavigate: (ScreenDestination) -> Unit,
    onOpenAddTask: () -> Unit,
    modifier: Modifier = Modifier
) {
    val t = TaskFlowColors.tokens
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(12.dp),
        color = t.surface,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        border = BorderStroke(1.dp, t.border)
    ) {
        NavigationBar(
            containerColor = t.surface,
            contentColor = t.textPrimary,
            tonalElevation = 0.dp
        ) {
            val homeSelected = currentScreen is ScreenDestination.Home
            NavigationBarItem(
                selected = homeSelected,
                onClick = { onNavigate(ScreenDestination.Home) },
                icon = {
                    Icon(
                        imageVector = if (homeSelected) Icons.Filled.Home else Icons.Outlined.Home,
                        contentDescription = "Home"
                    )
                },
                label = { Text("Home", style = MaterialTheme.typography.labelSmall) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = t.textPrimary,
                    selectedTextColor = t.textPrimary,
                    unselectedIconColor = t.textMuted,
                    unselectedTextColor = t.textMuted,
                    indicatorColor = t.surfaceElevated
                ),
                modifier = Modifier.testTag("nav_home")
            )

            NavigationBarItem(
                selected = false,
                onClick = onOpenAddTask,
                icon = {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(t.accentBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Create Task",
                            tint = t.onAccentBg,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                },
                label = { Text("Add Task", style = MaterialTheme.typography.labelSmall) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = t.textPrimary,
                    selectedTextColor = t.textPrimary,
                    unselectedIconColor = t.textSecondary,
                    unselectedTextColor = t.textSecondary,
                    indicatorColor = Color.Transparent
                ),
                modifier = Modifier.testTag("nav_add_task")
            )

            val analyticsSelected = currentScreen is ScreenDestination.Analytics
            NavigationBarItem(
                selected = analyticsSelected,
                onClick = { onNavigate(ScreenDestination.Analytics) },
                icon = {
                    Icon(
                        imageVector = if (analyticsSelected) Icons.Filled.PieChart else Icons.Outlined.PieChart,
                        contentDescription = "Analytics Overview"
                    )
                },
                label = { Text("Analytics", style = MaterialTheme.typography.labelSmall) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = t.textPrimary,
                    selectedTextColor = t.textPrimary,
                    unselectedIconColor = t.textMuted,
                    unselectedTextColor = t.textMuted,
                    indicatorColor = t.surfaceElevated
                ),
                modifier = Modifier.testTag("nav_analytics")
            )
        }
    }
}
