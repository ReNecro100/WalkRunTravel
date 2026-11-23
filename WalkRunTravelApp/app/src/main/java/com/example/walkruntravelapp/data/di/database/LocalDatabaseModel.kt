package com.example.walkruntravelapp.data.di.database

import android.content.Context
import androidx.room3.Room
import com.example.walkruntravelapp.data.source.database.local.AppLocalDatabase
import com.example.walkruntravelapp.data.source.database.local.LocalDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object LocalDatabaseModel {

    private const val DATABASE_NAME = "walk_run_travel.db"

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppLocalDatabase = Room.databaseBuilder(
        context,
        AppLocalDatabase::class.java,
        DATABASE_NAME
    )
        .fallbackToDestructiveMigration(dropAllTables = true)
        .build()

    @Provides
    @Singleton
    fun provideLocalDao(database: AppLocalDatabase): LocalDao = database.localDao()
}
