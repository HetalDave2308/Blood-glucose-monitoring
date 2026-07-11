package com.example.bloodglucoselogbook.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.bloodglucoselogbook.data.entity.BloodGlucoseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BloodGlucoseDao {
    @Insert
    suspend fun insert(bloodGlucoseEntity: BloodGlucoseEntity)

    @Query("SELECT * FROM bg_values ORDER BY id DESC")
    fun getAll(): Flow<List<BloodGlucoseEntity>>
}