package com.brickly.data.local

import androidx.room.TypeConverter
import com.brickly.data.local.entity.CycleStatus

class Converters {

    @TypeConverter
    fun fromCycleStatus(status: CycleStatus): String = status.name

    @TypeConverter
    fun toCycleStatus(value: String): CycleStatus = CycleStatus.valueOf(value)
}
