package com.ido.todo.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "completion_events")
data class CompletionEventEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val completedAtMillis: Long
)
