package com.example.walkruntravelapp.data.source.database.local

import androidx.room3.ColumnTypeConverters
import androidx.room3.Database
import androidx.room3.RoomDatabase
import com.example.walkruntravelapp.data.source.database.local.entities.ChatEntity
import com.example.walkruntravelapp.data.source.database.local.entities.DonePlanEntity
import com.example.walkruntravelapp.data.source.database.local.entities.ForecastEntity
import com.example.walkruntravelapp.data.source.database.local.entities.MovementTypeEntity
import com.example.walkruntravelapp.data.source.database.local.entities.PlanEntity
import com.example.walkruntravelapp.data.source.database.local.entities.ProfileEntity
import com.example.walkruntravelapp.data.source.database.local.entities.RouteEntity
import com.example.walkruntravelapp.data.source.database.local.entities.RouteTypeEntity
import com.example.walkruntravelapp.data.source.database.local.entities.TypeConverters as AppTypeConverters

@Database(
    entities = [
        ProfileEntity::class,
        ChatEntity::class,
        PlanEntity::class,
        DonePlanEntity::class,
        MovementTypeEntity::class,
        RouteTypeEntity::class,
        RouteEntity::class,

        ForecastEntity::class
    ],
    version = 2,
    exportSchema = false
)
@ColumnTypeConverters(AppTypeConverters::class)
abstract class AppLocalDatabase : RoomDatabase() {
    abstract fun localDao(): LocalDao
}
