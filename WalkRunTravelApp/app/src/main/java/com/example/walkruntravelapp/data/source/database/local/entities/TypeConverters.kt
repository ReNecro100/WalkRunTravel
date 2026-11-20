package com.example.walkruntravelapp.data.source.database.local.entities

import androidx.room3.ColumnTypeConverter
import java.time.Instant

object TypeConverters {
    @ColumnTypeConverter
    fun fromInstant(value: Instant?): Long? = value?.toEpochMilli()
    @ColumnTypeConverter
    fun toInstant(value: Long?): Instant? = value?.let { Instant.ofEpochMilli(it) }
}