package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ParticipantEntity::class,
        DrawRoundEntity::class,
        DrawnPairEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class KrisKringleDatabase : RoomDatabase() {
    abstract fun dao(): KrisKringleDao

    companion object {
        @Volatile
        private var instance: KrisKringleDatabase? = null

        fun getInstance(context: Context): KrisKringleDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    KrisKringleDatabase::class.java,
                    "kris_kringle.db",
                ).build().also { instance = it }
            }
        }
    }
}
