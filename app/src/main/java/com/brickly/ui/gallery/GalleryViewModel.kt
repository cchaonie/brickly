package com.brickly.ui.gallery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brickly.data.local.dao.CycleDao
import com.brickly.data.local.entity.CycleEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject

data class CycleWithCount(
    val cycle: CycleEntity,
    val completedCount: Int
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class GalleryViewModel @Inject constructor(
    private val cycleDao: CycleDao
) : ViewModel() {

    fun observeCyclesWithCounts(): Flow<List<CycleWithCount>> {
        return cycleDao.observeAllCycles().flatMapLatest { cycles ->
            if (cycles.isEmpty()) {
                flowOf(emptyList())
            } else {
                combine(cycles.map { cycle ->
                    cycleDao.observeCompletedDates(cycle.id).map { dates ->
                        CycleWithCount(cycle, dates.size)
                    }
                }) { it.toList() }
            }
        }
    }
}
