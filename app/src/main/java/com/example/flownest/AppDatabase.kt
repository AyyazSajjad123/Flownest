package com.flownest.app.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.flownest.app.core.model.*

@Database(
    entities = [Flow::class, Step::class, Checkin::class, UserPrefsKV::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun flowDao(): FlowDao
    abstract fun stepDao(): StepDao
    abstract fun checkinDao(): CheckinDao
    abstract fun prefsDao(): UserPrefsDao
}
