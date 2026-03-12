package com.sheepfarm.manager.di

import android.content.Context
import androidx.room.Room
import com.sheepfarm.manager.data.AppDatabase
import com.sheepfarm.manager.data.dao.FarmDao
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
    fun provideAppDatabase(@ApplicationContext appContext: Context): AppDatabase {
        return Room.databaseBuilder(
            appContext,
            AppDatabase::class.java,
            "sheep_farm_database"
        ).build()
    }

    @Provides
    fun provideFarmDao(appDatabase: AppDatabase): FarmDao {
        return appDatabase.farmDao()
    }
}
