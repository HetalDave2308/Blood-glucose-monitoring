package com.example.bloodglucoselogbook.domain.repository

import com.example.bloodglucoselogbook.domain.model.BloodGlucoseInfo
import kotlinx.coroutines.flow.Flow

interface BloodGlucoseRepository {
    suspend fun insert(value: BloodGlucoseInfo)

    fun getAll(): Flow<List<BloodGlucoseInfo>>
}