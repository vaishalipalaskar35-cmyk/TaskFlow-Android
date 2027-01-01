package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.TaskEntity
import com.example.ui.AnalyticsSummary
import com.example.ui.DayBarStat
import com.example.ui.NamedCountStat
import com.example.ui.components.DonutProgressChart
import com.example.ui.theme.TaskFlowColors
import com.example.util.DateUtils

@Composable
fun AnalyticsScreen(
    summary: AnalyticsSummary,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onBackHome: () -> Unit,
    onOpenTask: (Long) -> Unit,
    onJumpToDate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackHome() }
    val t = TaskFlowColors.tokens

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(t.canvas)
            .testTag("analytics_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Analytics",
                        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                        color = t.textPrimary
                    )
                    Text(
                        text = "Live overview across all tasks",
                        style = MaterialTheme.typography.bodySmall,
                        color = t.textSecondary
                    )
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = t.surface,
                    border = BorderStroke(1.dp, t.border),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onToggleTheme)
                        .testTag("analytics_theme_toggle")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "Toggle monochrome theme",
                            tint = t.textPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // KPI row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AnalyticsKpiCard(
                    label = "Completion",
                    value = "${summary.completionRatePercent}%",
                    isInverted = false,
                    modifier = Modifier.weight(1f)
                )
                AnalyticsKpiCard(
                    label = "Done",
                    value = "${summary.completedTasks}/${summary.totalTasks}",
                    isInverted = true,
                    modifier = Modifier.weight(1f)
                )
                AnalyticsKpiCard(
                    label = "Overdue",
                    value = "${summary.overdueIncompleteCount}",
                    isInverted = false,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Live Donut Chart
        item {
            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                DonutProgressChart(
                    onTimeCount = summary.onTimeCount,
                    lateCount = summary.lateOrOverdueCount,
                    ongoingCount = summary.ongoingCount,
                    centerPercent = summary.completionRatePercent,
                    centerCaption = "done"
                )
            }
        }

        // Weekly activity bar chart
        item {
            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                WeeklyBarChartCard(
                    bars = summary.weeklyBars,
                    onDayClick = onJumpToDate
                )
            }
        }

        // Priority breakdown
        item {
            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                BreakdownCard(
                    title = "By Priority",
                    stats = summary.priorityBreakdown
                )
            }
        }

        // Category breakdown
        if (summary.categoryBreakdown.isNotEmpty()) {
            item {
                Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                    BreakdownCard(
                        title = "By Category",
                        stats = summary.categoryBreakdown
                    )
                }
            }
        }

        // Upcoming Priority Tasks
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Up Next",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = t.textPrimary
                )
                Text(
                    text = "${summary.priorityTasks.size} pending",
                    style = MaterialTheme.typography.labelMedium,
                    color = t.textSecondary
                )
            }
        }

        if (summary.priorityTasks.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = t.surface,
                    border = BorderStroke(1.dp, t.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Text(
                        text = "Everything is completed — nice work.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = t.textSecondary,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
        } else {
            items(summary.priorityTasks, key = { it.id }) { task ->
                Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                    AnalyticsPriorityTaskRow(
                        task = task,
                        onClick = { onOpenTask(task.id) }
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@Composable
private fun AnalyticsKpiCard(
    label: String,
    value: String,
    isInverted: Boolean,
    modifier: Modifier = Modifier
) {
    val t = TaskFlowColors.tokens
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isInverted) t.cardInverted else t.cardPrimary,
        border = BorderStroke(1.dp, if (isInverted) t.cardInvertedBorder else t.cardPrimaryBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (isInverted) t.onCardInvertedSub else t.onCardPrimarySub
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = if (isInverted) t.onCardInverted else t.onCardPrimary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun WeeklyBarChartCard(
    bars: List<DayBarStat>,
    onDayClick: (String) -> Unit
) {
    val t = TaskFlowColors.tokens
    val maxTotal = (bars.maxOfOrNull { it.total } ?: 1).coerceAtLeast(1)

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = t.surface,
        border = BorderStroke(1.dp, t.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "This Week",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = t.textPrimary
                )
                Text(
                    text = "Tap a day to view",
                    style = MaterialTheme.typography.labelSmall,
                    color = t.textMuted
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                bars.forEach { bar ->
                    val totalRatio = (bar.total.toFloat() / maxTotal).coerceIn(0f, 1f)
                    val doneRatio = if (bar.total > 0) (bar.completed.toFloat() / bar.total).coerceIn(0f, 1f) else 0f

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onDayClick(bar.isoDate) }
                            .padding(vertical = 4.dp)
                            .testTag("analytics_bar_${bar.isoDate}")
                    ) {
                        Text(
                            text = if (bar.total > 0) "${bar.completed}/${bar.total}" else "",
                            style = MaterialTheme.typography.labelSmall,
                            color = t.textMuted
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .width(22.dp),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            // Full track for total tasks on that day
                            if (bar.total > 0) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .fillMaxHeight(totalRatio.coerceAtLeast(0.14f))
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(t.chartTrack),
                                    contentAlignment = Alignment.BottomCenter
                                ) {
                                    if (doneRatio > 0f) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .fillMaxHeight(doneRatio)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(t.chartOnTime)
                                        )
                                    }
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(t.chartTrack)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = bar.dayShort,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (bar.isToday) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (bar.isToday) t.textPrimary else t.textSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BreakdownCard(
    title: String,
    stats: List<NamedCountStat>
) {
    val t = TaskFlowColors.tokens
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = t.surface,
        border = BorderStroke(1.dp, t.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = t.textPrimary
            )

            stats.forEach { stat ->
                val progress = if (stat.total > 0) stat.completed.toFloat() / stat.total else 0f
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stat.label,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = t.textPrimary
                        )
                        Text(
                            text = "${stat.completed}/${stat.total} done",
                            style = MaterialTheme.typography.labelSmall,
                            color = t.textSecondary
                        )
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = t.chartOnTime,
                        trackColor = t.chartTrack,
                        strokeCap = StrokeCap.Round
                    )
                }
            }
        }
    }
}

@Composable
private fun AnalyticsPriorityTaskRow(
    task: TaskEntity,
    onClick: () -> Unit
) {
    val t = TaskFlowColors.tokens
    val isOverdue = !task.isCompleted && DateUtils.isPastDate(task.dateIso)
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = t.cardPrimary,
        border = BorderStroke(1.dp, if (isOverdue) t.onCardPrimary else t.cardPrimaryBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("analytics_task_${task.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = t.onCardPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isOverdue) "Overdue" else DateUtils.friendlyDateLabel(task.dateIso),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = if (isOverdue) t.onCardPrimary else t.onCardPrimarySub
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LinearProgressIndicator(
                    progress = { (task.progressPercent / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .weight(1f)
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = t.onCardPrimary,
                    trackColor = t.cardPrimaryBorder,
                    strokeCap = StrokeCap.Round
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "${task.progressPercent.toInt()}%",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = t.onCardPrimary
                )
            }
        }
    }
}
