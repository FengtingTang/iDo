package com.ido.todo.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_stats")
data class AppStatsEntity(
    @PrimaryKey
    val id: Int = 1,
    val totalCreated: Int = 0,
    val totalCompleted: Int = 0
)
