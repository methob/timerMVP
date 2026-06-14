package com.free.jonathan.timermvp.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.free.jonathan.timermvp.data.entity.MvpEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MvpDao {

    @Query("SELECT * FROM mvps")
    fun getAll(): Flow<List<MvpEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(mvp: MvpEntity)

    @Update
    suspend fun update(mvp: MvpEntity)

    @Delete
    suspend fun delete(mvp: MvpEntity)
}