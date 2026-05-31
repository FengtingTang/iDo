package com.ido.todo.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TodoRepository(
    private val database: TodoDatabase,
    private val dao: TodoDao
) {
    val todos: Flow<List<TodoEntity>> = dao.observeTodos()
    val stats: Flow<AppStatsEntity> = dao.observeStats().map { it ?: AppStatsEntity() }
    val dailyCompletionCounts: Flow<List<DailyCompletionCount>> = dao.observeDailyCompletionCounts()

    suspend fun addTodo(
        title: String,
        note: String,
        priority: TodoPriority,
        dueDateMillis: Long?
    ) {
        database.withTransaction {
            ensureStatsRow()
            dao.insert(
                TodoEntity(
                    title = title.trim(),
                    note = note.trim(),
                    priority = priority.value,
                    dueDateMillis = dueDateMillis
                )
            )
            dao.incrementTotalCreated()
        }
    }

    suspend fun updateTodo(
        id: Long,
        title: String,
        note: String,
        isCompleted: Boolean,
        completedAtMillis: Long?,
        priority: TodoPriority,
        createdAt: Long,
        dueDateMillis: Long?
    ) {
        dao.update(
            TodoEntity(
                id = id,
                title = title.trim(),
                note = note.trim(),
                isCompleted = isCompleted,
                completedAtMillis = completedAtMillis,
                priority = priority.value,
                createdAt = createdAt,
                dueDateMillis = dueDateMillis,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun toggleCompleted(todo: TodoEntity) {
        val completedNow = !todo.isCompleted
        val now = System.currentTimeMillis()
        database.withTransaction {
            ensureStatsRow()
            dao.update(
                todo.copy(
                    isCompleted = completedNow,
                    completedAtMillis = if (completedNow) now else null,
                    updatedAt = now
                )
            )
            if (completedNow) {
                dao.incrementTotalCompleted()
                dao.insertCompletionEvent(CompletionEventEntity(completedAtMillis = now))
            }
        }
    }

    suspend fun deleteTodo(todo: TodoEntity) = dao.delete(todo)

    suspend fun deleteCompleted() = dao.deleteCompleted()

    private suspend fun ensureStatsRow() {
        dao.upsertStats(dao.getStatsSnapshot() ?: AppStatsEntity())
    }
}
