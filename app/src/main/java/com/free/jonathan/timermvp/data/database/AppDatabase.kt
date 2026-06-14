package com.free.jonathan.timermvp.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.free.jonathan.timermvp.data.dao.MvpDao
import com.free.jonathan.timermvp.data.entity.MvpEntity

@Database(
    entities = [MvpEntity::class],
    version = 2
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun mvpDao(): MvpDao
}
