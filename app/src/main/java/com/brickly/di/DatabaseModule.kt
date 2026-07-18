package com.brickly.di

import android.content.Context
import androidx.room.Room
import com.brickly.data.local.BricklyDatabase
import com.brickly.data.local.dao.CycleDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): BricklyDatabase {
        return Room.databaseBuilder(
            context,
            BricklyDatabase::class.java,
            "brickly.db"
        ).build()
    }

    @Provides
    @Singleton
    fun provideCycleDao(database: BricklyDatabase): CycleDao {
        return database.cycleDao()
    }
}
