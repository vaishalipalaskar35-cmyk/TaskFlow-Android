package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val category: String = "Client project",
    val priority: String = "High", // "High", "Medium", "Low"
    val status: String = "To do", // "To do", "In progress", "Under review", "Completed"
    val date: String = "", // Friendly label synced with dateIso
    val timeRange: String = "", // Display label synced with startTime/endTime
    val progressPercent: Float = 0f,
    val completedCount: Int = 0,
    val totalCount: Int = 0,
    val isCompleted: Boolean = false,
    val isToday: Boolean = false,
    val inSchedule: Boolean = true,
    val colorTag: String = "white", // "white", "silver", "slate", "dark"
    val iconType: String = "star",
    val dateIso: String = "", // Canonical yyyy-MM-dd
    val startTime: String = "", // e.g., "9:00 AM"
    val endTime: String = "", // e.g., "10:30 AM"
    val completedAtIso: String = "" // Canonical yyyy-MM-dd when completed
)
