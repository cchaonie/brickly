package com.brickly.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.brickly.data.local.entity.CompletedDateEntity
import com.brickly.data.local.entity.CycleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CycleDao {

    @Insert
    suspend fun insertCycle(cycle: CycleEntity): Long

    @Query("SELECT * FROM cycles WHERE status = :status ORDER BY startedAt DESC LIMIT 1")
    fun observeActiveCycle(status: String = "ACTIVE"): Flow<CycleEntity?>

    @Query("SELECT * FROM cycles WHERE status = :status ORDER BY startedAt DESC LIMIT 1")
    suspend fun getActiveCycle(status: String = "ACTIVE"): CycleEntity?

    @Query("UPDATE cycles SET status = :status WHERE id = :cycleId")
    suspend fun updateCycleStatus(cycleId: Long, status: String)

    @Query("UPDATE cycles SET status = 'FAILED' WHERE status = 'ACTIVE'")
    suspend fun failActiveCycles()

    @Query("SELECT * FROM cycles ORDER BY startedAt DESC")
    fun observeAllCycles(): Flow<List<CycleEntity>>

    @Insert
    suspend fun insertCompletedDate(date: CompletedDateEntity): Long

    @Query("SELECT * FROM completed_dates WHERE cycleId = :cycleId ORDER BY completedAt ASC")
    suspend fun getCompletedDates(cycleId: Long): List<CompletedDateEntity>

    @Query("SELECT * FROM completed_dates WHERE cycleId = :cycleId ORDER BY completedAt ASC")
    fun observeCompletedDates(cycleId: Long): Flow<List<CompletedDateEntity>>

    @Query("SELECT COUNT(*) FROM completed_dates WHERE cycleId = :cycleId")
    fun observeCompletedCount(cycleId: Long): Flow<Int>

    @Query("DELETE FROM cycles")
    suspend fun deleteAllCycles()

    @Query("DELETE FROM completed_dates")
    suspend fun deleteAllCompletedDates()
}
