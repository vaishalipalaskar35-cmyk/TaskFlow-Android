package com.example.data.repository

import com.example.data.local.SeedData
import com.example.data.local.TaskDao
import com.example.data.model.SubtaskEntity
import com.example.data.model.TaskEntity
import com.example.util.DateUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class TaskRepository(private val taskDao: TaskDao) {
    val allTasks: Flow<List<TaskEntity>> = taskDao.getAllTasks()
    val allSubtasks: Flow<List<SubtaskEntity>> = taskDao.getAllSubtasks()

    suspend fun insertTaskWithSubtasks(task: TaskEntity, subtaskTitles: List<String>): Long =
        withContext(Dispatchers.IO) {
            val cleanedTitles = subtaskTitles.map { it.trim() }.filter { it.isNotEmpty() }
            val progress = if (task.isCompleted) 100f else 0f
            val preparedTask = task.copy(
                completedCount = if (task.isCompleted) cleanedTitles.size else 0,
                totalCount = cleanedTitles.size,
                progressPercent = progress,
                completedAtIso = if (task.isCompleted) task.completedAtIso.ifBlank { DateUtils.todayIso() } else ""
            )
            val newId = taskDao.insertTask(preparedTask)
            if (cleanedTitles.isNotEmpty()) {
                taskDao.insertSubtasks(
                    cleanedTitles.map { title ->
                        SubtaskEntity(
                            taskId = newId,
                            title = title,
                            isCompleted = task.isCompleted
                        )
                    }
                )
            }
            newId
        }

    suspend fun updateTaskWithSubtasks(task: TaskEntity, subtaskDrafts: List<SubtaskEntity>) =
        withContext(Dispatchers.IO) {
            val cleaned = subtaskDrafts.map { it.copy(title = it.title.trim()) }
                .filter { it.title.isNotEmpty() }
            val doneCount = cleaned.count { it.isCompleted }
            val total = cleaned.size
            val percent = when {
                total > 0 -> (doneCount * 100f) / total
                task.isCompleted -> 100f
                else -> 0f
            }
            val nowCompleted = if (total > 0) doneCount == total else task.isCompleted
            val completedAt = when {
                nowCompleted && task.completedAtIso.isNotBlank() -> task.completedAtIso
                nowCompleted -> DateUtils.todayIso()
                else -> ""
            }
            val updated = task.copy(
                completedCount = doneCount,
                totalCount = total,
                progressPercent = percent,
                isCompleted = nowCompleted,
                status = if (nowCompleted) "Completed" else if (task.status == "Completed") "In progress" else task.status,
                completedAtIso = completedAt
            )
            taskDao.updateTask(updated)
            taskDao.deleteSubtasksForTask(task.id)
            if (cleaned.isNotEmpty()) {
                taskDao.insertSubtasks(cleaned.map { it.copy(id = 0, taskId = task.id) })
            }
        }

    suspend fun deleteTaskWithSnapshot(task: TaskEntity): Pair<TaskEntity, List<SubtaskEntity>> =
        withContext(Dispatchers.IO) {
            val existingSubtasks = taskDao.getSubtasksForTaskOnce(task.id)
            taskDao.deleteTask(task)
            task to existingSubtasks
        }

    suspend fun restoreTaskWithSubtasks(task: TaskEntity, subtasks: List<SubtaskEntity>) =
        withContext(Dispatchers.IO) {
            val restoredId = taskDao.insertTask(task)
            if (subtasks.isNotEmpty()) {
                taskDao.insertSubtasks(subtasks.map { it.copy(taskId = restoredId) })
            }
        }

    suspend fun toggleTaskCompleted(task: TaskEntity) = withContext(Dispatchers.IO) {
        val markDone = !task.isCompleted
        val today = DateUtils.todayIso()
        val subtasks = taskDao.getSubtasksForTaskOnce(task.id)
        if (subtasks.isNotEmpty()) {
            subtasks.forEach { subtask ->
                taskDao.updateSubtask(subtask.copy(isCompleted = markDone))
            }
        }
        val updated = task.copy(
            isCompleted = markDone,
            status = if (markDone) "Completed" else "In progress",
            progressPercent = if (markDone) 100f else 0f,
            completedCount = if (markDone) subtasks.size else 0,
            totalCount = subtasks.size,
            completedAtIso = if (markDone) today else ""
        )
        taskDao.updateTask(updated)
    }

    suspend fun addSubtask(taskId: Long, title: String) = withContext(Dispatchers.IO) {
        val trimmed = title.trim()
        if (trimmed.isEmpty()) return@withContext
        taskDao.insertSubtask(SubtaskEntity(taskId = taskId, title = trimmed, isCompleted = false))
        recalculateTaskProgress(taskId)
    }

    suspend fun toggleSubtask(subtask: SubtaskEntity) = withContext(Dispatchers.IO) {
        taskDao.updateSubtask(subtask.copy(isCompleted = !subtask.isCompleted))
        recalculateTaskProgress(subtask.taskId)
    }

    suspend fun deleteSubtask(subtask: SubtaskEntity) = withContext(Dispatchers.IO) {
        taskDao.deleteSubtask(subtask)
        recalculateTaskProgress(subtask.taskId)
    }

    private suspend fun recalculateTaskProgress(taskId: Long) {
        val task = taskDao.getTaskById(taskId) ?: return
        val subtasks = taskDao.getSubtasksForTaskOnce(taskId)
        val total = subtasks.size
        val done = subtasks.count { it.isCompleted }
        val percent = if (total > 0) (done * 100f) / total else if (task.isCompleted) 100f else 0f
        val allDone = total > 0 && done == total
        val completedAt = when {
            allDone && task.completedAtIso.isNotBlank() -> task.completedAtIso
            allDone -> DateUtils.todayIso()
            total > 0 -> ""
            else -> task.completedAtIso
        }
        val nextStatus = when {
            allDone -> "Completed"
            total > 0 && task.status == "Completed" -> "In progress"
            total > 0 && done > 0 && task.status == "To do" -> "In progress"
            else -> task.status
        }
        taskDao.updateTask(
            task.copy(
                completedCount = done,
                totalCount = total,
                progressPercent = percent,
                isCompleted = if (total > 0) allDone else task.isCompleted,
                status = nextStatus,
                completedAtIso = completedAt
            )
        )
    }

    suspend fun seedAndBackfillIfNeeded() = withContext(Dispatchers.IO) {
        if (taskDao.getTaskCount() == 0) {
            taskDao.insertAll(SeedData.defaultTasks())
            taskDao.insertSubtasks(SeedData.defaultSubtasks())
            return@withContext
        }

        // Backfill real ISO dates for any v1 rows that migrated with blank dateIso
        val today = DateUtils.todayIso()
        val tasks = taskDao.getAllTasksOnce()
        tasks.forEachIndexed { index, task ->
            if (task.dateIso.isBlank()) {
                val offset = when (index % 5) {
                    0 -> 0
                    1 -> 0
                    2 -> 1
                    3 -> -1
                    else -> 2
                }
                val iso = DateUtils.offsetDaysIso(offset, today)
                taskDao.updateTask(
                    task.copy(
                        dateIso = iso,
                        date = DateUtils.friendlyDateLabel(iso),
                        isToday = (iso == today),
                        completedAtIso = if (task.isCompleted && task.completedAtIso.isBlank()) iso else task.completedAtIso
                    )
                )
            }
        }
    }
}
