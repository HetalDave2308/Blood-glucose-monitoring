package com.example.bloodglucoselogbook.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bg_values")
data class BloodGlucoseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val valueMg: Double
)