package com.ido.todo.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "todos")
data class TodoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val note: String,
    val isCompleted: Boolean = false,
    val completedAtMillis: Long? = null,
    val priority: Int = TodoPriority.MEDIUM.value,
    val createdAt: Long = System.currentTimeMillis(),
    val dueDateMillis: Long? = null,
    val updatedAt: Long = System.currentTimeMillis()
)
