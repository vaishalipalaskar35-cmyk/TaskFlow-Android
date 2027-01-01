package com.example.data.local

import com.example.data.model.SubtaskEntity
import com.example.data.model.TaskEntity
import com.example.util.DateUtils

object SeedData {
    fun defaultTasks(): List<TaskEntity> {
        val today = DateUtils.todayIso()
        val yesterday = DateUtils.offsetDaysIso(-1, today)
        val twoDaysAgo = DateUtils.offsetDaysIso(-2, today)
        val tomorrow = DateUtils.offsetDaysIso(1, today)
        val inTwoDays = DateUtils.offsetDaysIso(2, today)
        val inThreeDays = DateUtils.offsetDaysIso(3, today)

        return listOf(
            TaskEntity(
                id = 1,
                title = "Landing page Design",
                description = "Focus on clean typography and monochrome hierarchy so the homepage explains core workflows quickly.",
                category = "Client project",
                priority = "High",
                status = "In progress",
                date = DateUtils.friendlyDateLabel(today),
                dateIso = today,
                startTime = "9:00 AM",
                endTime = "11:00 AM",
                timeRange = "9:00 AM – 11:00 AM",
                progressPercent = 75f,
                completedCount = 3,
                totalCount = 4,
                isCompleted = false,
                isToday = true,
                inSchedule = true,
                colorTag = "white",
                iconType = "star"
            ),
            TaskEntity(
                id = 2,
                title = "Interactive Prototyping",
                description = "Link core navigation flows, validate tap targets, and prepare review notes for stakeholder walkthrough.",
                category = "Client project",
                priority = "High",
                status = "To do",
                date = DateUtils.friendlyDateLabel(today),
                dateIso = today,
                startTime = "2:00 PM",
                endTime = "4:00 PM",
                timeRange = "2:00 PM – 4:00 PM",
                progressPercent = 33f,
                completedCount = 1,
                totalCount = 3,
                isCompleted = false,
                isToday = true,
                inSchedule = true,
                colorTag = "silver",
                iconType = "calendar"
            ),
            TaskEntity(
                id = 3,
                title = "SaaS wireframe architecture",
                description = "Map dashboard layout grids, responsive breakpoints, and component states for the analytics module.",
                category = "Client project",
                priority = "High",
                status = "In progress",
                date = DateUtils.friendlyDateLabel(tomorrow),
                dateIso = tomorrow,
                startTime = "10:00 AM",
                endTime = "12:30 PM",
                timeRange = "10:00 AM – 12:30 PM",
                progressPercent = 50f,
                completedCount = 2,
                totalCount = 4,
                isCompleted = false,
                isToday = false,
                inSchedule = true,
                colorTag = "dark",
                iconType = "design"
            ),
            TaskEntity(
                id = 4,
                title = "Quarterly design audit",
                description = "Review spacing consistency, icon weights, and accessibility contrast ratios across mobile screens.",
                category = "Work",
                priority = "Medium",
                status = "Completed",
                date = DateUtils.friendlyDateLabel(yesterday),
                dateIso = yesterday,
                startTime = "1:00 PM",
                endTime = "2:30 PM",
                timeRange = "1:00 PM – 2:30 PM",
                progressPercent = 100f,
                completedCount = 2,
                totalCount = 2,
                isCompleted = true,
                isToday = false,
                inSchedule = true,
                colorTag = "slate",
                iconType = "edit",
                completedAtIso = yesterday
            ),
            TaskEntity(
                id = 5,
                title = "Market research synthesis",
                description = "Summarize user interviews and benchmark competing task planners on retention and daily habits.",
                category = "Work",
                priority = "High",
                status = "To do",
                date = DateUtils.friendlyDateLabel(yesterday),
                dateIso = yesterday,
                startTime = "11:00 AM",
                endTime = "12:00 PM",
                timeRange = "11:00 AM – 12:00 PM",
                progressPercent = 0f,
                completedCount = 0,
                totalCount = 2,
                isCompleted = false,
                isToday = false,
                inSchedule = true,
                colorTag = "dark",
                iconType = "edit"
            ),
            TaskEntity(
                id = 6,
                title = "Website asset optimization",
                description = "Export vector icons, compress raster banners, and verify fast loading on mid-range devices.",
                category = "Client project",
                priority = "High",
                status = "Completed",
                date = DateUtils.friendlyDateLabel(twoDaysAgo),
                dateIso = twoDaysAgo,
                startTime = "3:00 PM",
                endTime = "5:00 PM",
                timeRange = "3:00 PM – 5:00 PM",
                progressPercent = 100f,
                completedCount = 3,
                totalCount = 3,
                isCompleted = true,
                isToday = false,
                inSchedule = true,
                colorTag = "white",
                iconType = "edit",
                completedAtIso = yesterday // Completed 1 day late so analytics shows real late count
            ),
            TaskEntity(
                id = 7,
                title = "Weekly sprint planning",
                description = "Prioritize upcoming milestones, assign focus blocks, and clear completed backlog items.",
                category = "Focus",
                priority = "Medium",
                status = "Completed",
                date = DateUtils.friendlyDateLabel(today),
                dateIso = today,
                startTime = "8:00 AM",
                endTime = "8:45 AM",
                timeRange = "8:00 AM – 8:45 AM",
                progressPercent = 100f,
                completedCount = 2,
                totalCount = 2,
                isCompleted = true,
                isToday = true,
                inSchedule = true,
                colorTag = "silver",
                iconType = "calendar",
                completedAtIso = today
            ),
            TaskEntity(
                id = 8,
                title = "Apartment reset & errands",
                description = "Restock pantry essentials, tidy workspace desk, and organize weekly meal prep.",
                category = "Personal",
                priority = "Low",
                status = "To do",
                date = DateUtils.friendlyDateLabel(inTwoDays),
                dateIso = inTwoDays,
                startTime = "10:00 AM",
                endTime = "11:30 AM",
                timeRange = "10:00 AM – 11:30 AM",
                progressPercent = 0f,
                completedCount = 0,
                totalCount = 3,
                isCompleted = false,
                isToday = false,
                inSchedule = true,
                colorTag = "silver",
                iconType = "star"
            ),
            TaskEntity(
                id = 9,
                title = "Mobile analytics review",
                description = "Verify completion funnel metrics and refine weekly summary goals.",
                category = "Focus",
                priority = "High",
                status = "Under review",
                date = DateUtils.friendlyDateLabel(inThreeDays),
                dateIso = inThreeDays,
                startTime = "4:00 PM",
                endTime = "5:00 PM",
                timeRange = "4:00 PM – 5:00 PM",
                progressPercent = 50f,
                completedCount = 1,
                totalCount = 2,
                isCompleted = false,
                isToday = false,
                inSchedule = true,
                colorTag = "white",
                iconType = "design"
            )
        )
    }

    fun defaultSubtasks(): List<SubtaskEntity> = listOf(
        SubtaskEntity(taskId = 1, title = "Draft hero headline and subcopy", isCompleted = true),
        SubtaskEntity(taskId = 1, title = "Design feature comparison cards", isCompleted = true),
        SubtaskEntity(taskId = 1, title = "Check dark & light contrast", isCompleted = true),
        SubtaskEntity(taskId = 1, title = "Export final review deck", isCompleted = false),

        SubtaskEntity(taskId = 2, title = "Connect Home to Details flow", isCompleted = true),
        SubtaskEntity(taskId = 2, title = "Verify calendar tap targets", isCompleted = false),
        SubtaskEntity(taskId = 2, title = "Collect team feedback", isCompleted = false),

        SubtaskEntity(taskId = 3, title = "Define desktop & mobile grids", isCompleted = true),
        SubtaskEntity(taskId = 3, title = "Outline KPI card hierarchy", isCompleted = true),
        SubtaskEntity(taskId = 3, title = "Sketch empty & loading states", isCompleted = false),
        SubtaskEntity(taskId = 3, title = "Annotate interaction notes", isCompleted = false),

        SubtaskEntity(taskId = 4, title = "Audit button touch targets", isCompleted = true),
        SubtaskEntity(taskId = 4, title = "Standardize card corner radii", isCompleted = true),

        SubtaskEntity(taskId = 5, title = "Tag recurring interview themes", isCompleted = false),
        SubtaskEntity(taskId = 5, title = "Write 1-page summary brief", isCompleted = false),

        SubtaskEntity(taskId = 6, title = "Compress hero imagery", isCompleted = true),
        SubtaskEntity(taskId = 6, title = "Verify SVG vector icons", isCompleted = true),
        SubtaskEntity(taskId = 6, title = "Run Lighthouse speed pass", isCompleted = true),

        SubtaskEntity(taskId = 7, title = "Clear last week's completed items", isCompleted = true),
        SubtaskEntity(taskId = 7, title = "Lock top 3 priorities for today", isCompleted = true),

        SubtaskEntity(taskId = 8, title = "Grocery pickup", isCompleted = false),
        SubtaskEntity(taskId = 8, title = "Clear desk cables", isCompleted = false),
        SubtaskEntity(taskId = 8, title = "Laundry & folding", isCompleted = false),

        SubtaskEntity(taskId = 9, title = "Review completion rate trend", isCompleted = true),
        SubtaskEntity(taskId = 9, title = "Adjust weekly target count", isCompleted = false)
    )
}
