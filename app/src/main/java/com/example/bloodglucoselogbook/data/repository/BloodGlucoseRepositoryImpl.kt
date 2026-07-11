package com.example.bloodglucoselogbook.data.repository

import com.example.bloodglucoselogbook.data.BloodGlucoseDao
import com.example.bloodglucoselogbook.data.entity.BloodGlucoseEntity
import com.example.bloodglucoselogbook.domain.model.BloodGlucoseInfo
import com.example.bloodglucoselogbook.domain.repository.BloodGlucoseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class BloodGlucoseRepositoryImpl(private val dao: BloodGlucoseDao) : BloodGlucoseRepository {

    override suspend fun insert(value: BloodGlucoseInfo) {
        dao.insert(BloodGlucoseEntity(value.id, value.valueMg))
    }

    override fun getAll(): Flow<List<BloodGlucoseInfo>> =
        dao.getAll().map { list -> list.map { BloodGlucoseInfo(it.id, it.valueMg) } }
}