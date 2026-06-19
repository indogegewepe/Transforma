package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        HunterProfileEntity::class,
        QuestEntity::class,
        InventoryItemEntity::class,
        SystemLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class TransformaDatabase : RoomDatabase() {
    abstract fun transformaDao(): TransformaDao

    companion object {
        @Volatile
        private var INSTANCE: TransformaDatabase? = null

        fun getDatabase(context: Context): TransformaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    TransformaDatabase::class.java,
                    "transforma_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
