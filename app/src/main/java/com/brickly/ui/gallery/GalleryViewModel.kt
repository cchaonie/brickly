package com.brickly.ui.gallery

import androidx.lifecycle.ViewModel
import com.brickly.data.local.dao.CycleDao
import com.brickly.data.local.entity.CycleEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class GalleryViewModel @Inject constructor(
    private val cycleDao: CycleDao
) : ViewModel() {

    fun observeAllCycles() = cycleDao.observeAllCycles()
}
