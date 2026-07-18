package com.brickly.data.repository

import com.brickly.data.local.dao.CycleDao
import com.brickly.data.local.entity.CompletedDateEntity
import com.brickly.data.local.entity.CycleEntity
import com.brickly.data.local.entity.CycleStatus
import kotlinx.coroutines.flow.Flow
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CycleRepository @Inject constructor(
    private val cycleDao: CycleDao
) {
    fun observeActiveCycle(): Flow<CycleEntity?> = cycleDao.observeActiveCycle()

    suspend fun getActiveCycle(): CycleEntity? = cycleDao.getActiveCycle()

    suspend fun getCompletedDates(cycleId: Long): List<CompletedDateEntity> =
        cycleDao.getCompletedDates(cycleId)

    fun observeCompletedDates(cycleId: Long): Flow<List<CompletedDateEntity>> =
        cycleDao.observeCompletedDates(cycleId)

    suspend fun completeToday(cycleId: Long, currentDayCount: Int) {
        val now = System.currentTimeMillis()
        val date = CompletedDateEntity(
            cycleId = cycleId,
            completedAt = now
        )
        cycleDao.insertCompletedDate(date)
    }

    suspend fun failCycle(cycleId: Long) {
        cycleDao.updateCycleStatus(cycleId, CycleStatus.FAILED.name)
    }

    suspend fun completeCycle(cycleId: Long) {
        cycleDao.updateCycleStatus(cycleId, CycleStatus.COMPLETED.name)
    }

    fun isTodayCompleted(completedDates: List<CompletedDateEntity>): Boolean {
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 4)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return completedDates.any { date ->
            val cal = Calendar.getInstance().apply { timeInMillis = date.completedAt }
            cal.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                cal.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR)
        }
    }

    fun hasMissedDay(completedDates: List<CompletedDateEntity>): Boolean {
        if (completedDates.isEmpty()) return false
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 4)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val sortedDates = completedDates.sortedByDescending { it.completedAt }
        val lastCompletion = Calendar.getInstance().apply {
            timeInMillis = sortedDates.first().completedAt
        }
        val diffMillis = today.timeInMillis - lastCompletion.timeInMillis
        val daysDiff = diffMillis / (1000 * 60 * 60 * 24)
        return daysDiff > 1
    }
}
