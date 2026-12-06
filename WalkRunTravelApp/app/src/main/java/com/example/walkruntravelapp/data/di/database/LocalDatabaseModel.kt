package com.example.walkruntravelapp.data.di.database

import android.content.Context
import androidx.room3.Room
import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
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
    val MIGRATION_1_2 = object : Migration(1, 2) {
        override suspend fun migrate(connection: SQLiteConnection) {
            connection.execSQL(
                """
            CREATE TABLE IF NOT EXISTS `forecast_cache` (
                `id` INTEGER NOT NULL,
                `city` TEXT NOT NULL,
                `temperature` REAL NOT NULL,
                `condition` TEXT NOT NULL,
                `wind_speed` REAL NOT NULL,
                `humidity` REAL NOT NULL,
                `cached_at_epoch` INTEGER NOT NULL,
                PRIMARY KEY(`id`)
            )
            """.trimIndent()
            )
        }
    }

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
        .addMigrations(MIGRATION_1_2)
        .build()

    @Provides
    @Singleton
    fun provideLocalDao(database: AppLocalDatabase): LocalDao = database.localDao()
}
