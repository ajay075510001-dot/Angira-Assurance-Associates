package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        PolicyEntity::class,
        ComparisonPlanEntity::class,
        PaymentTransactionEntity::class,
        ClaimTicketEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AngiraDatabase : RoomDatabase() {
    abstract fun angiraDao(): AngiraDao

    companion object {
        @Volatile
        private var INSTANCE: AngiraDatabase? = null

        fun getDatabase(context: Context): AngiraDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AngiraDatabase::class.java,
                    "angira_assurance.db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
