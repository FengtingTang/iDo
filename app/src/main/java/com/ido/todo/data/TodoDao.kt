package com.ido.todo.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TodoDao {
    @Query(
        """
        SELECT * FROM todos
        ORDER BY
            isCompleted ASC,
            CASE priority
                WHEN 2 THEN 0
                WHEN 1 THEN 1
                ELSE 2
            END ASC,
            CASE
                WHEN dueDateMillis IS NULL THEN 1
                ELSE 0
            END ASC,
            dueDateMillis ASC,
            updatedAt DESC
        """
    )
    fun observeTodos(): Flow<List<TodoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(todo: TodoEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStats(stats: AppStatsEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompletionEvent(event: CompletionEventEntity)

    @Update
    suspend fun update(todo: TodoEntity)

    @Delete
    suspend fun delete(todo: TodoEntity)

    @Query("DELETE FROM todos WHERE isCompleted = 1")
    suspend fun deleteCompleted()

    @Query("SELECT * FROM app_stats WHERE id = 1")
    fun observeStats(): Flow<AppStatsEntity?>

    @Query("SELECT * FROM app_stats WHERE id = 1 LIMIT 1")
    suspend fun getStatsSnapshot(): AppStatsEntity?

    @Query(
        """
        SELECT
            strftime('%Y-%m-%d', completedAtMillis / 1000, 'unixepoch', 'localtime') AS day,
            COUNT(*) AS count
        FROM completion_events
        GROUP BY strftime('%Y-%m-%d', completedAtMillis / 1000, 'unixepoch', 'localtime')
        ORDER BY day ASC
        """
    )
    fun observeDailyCompletionCounts(): Flow<List<DailyCompletionCount>>

    @Query("UPDATE app_stats SET totalCreated = totalCreated + 1 WHERE id = 1")
    suspend fun incrementTotalCreated()

    @Query("UPDATE app_stats SET totalCompleted = totalCompleted + 1 WHERE id = 1")
    suspend fun incrementTotalCompleted()
}
