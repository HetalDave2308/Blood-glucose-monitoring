package com.example.bloodglucoselogbook.data

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.bloodglucoselogbook.data.entity.BloodGlucoseEntity

@Database(entities = [BloodGlucoseEntity::class], version = 1, exportSchema = false)
abstract class BloodGlucoseDatabase : RoomDatabase() {

    abstract fun dao(): BloodGlucoseDao

    companion object {
        @Volatile
        private var INSTANCE: BloodGlucoseDatabase? = null

        fun getInstance(context: android.content.Context): BloodGlucoseDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context,
                    BloodGlucoseDatabase::class.java,
                    "bg_database"
                ).build().also { INSTANCE = it }
            }
    }
}