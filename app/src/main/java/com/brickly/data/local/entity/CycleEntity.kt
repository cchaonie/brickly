package com.brickly.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cycles")
data class CycleEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val habitName: String,
    val modelSlug: String,
    val startedAt: Long,
    val dayCount: Int,
    val status: String // "active" | "completed" | "failed"
)
