package com.brickly.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.brickly.data.local.dao.CycleDao
import com.brickly.data.local.entity.CompletedDateEntity
import com.brickly.data.local.entity.CycleEntity

@Database(
    entities = [CycleEntity::class, CompletedDateEntity::class],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class BricklyDatabase : RoomDatabase() {
    abstract fun cycleDao(): CycleDao
}
