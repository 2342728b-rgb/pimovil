package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.PimovilAnalysis

@Database(entities = [PimovilAnalysis::class], version = 1, exportSchema = false)
abstract class PimovilDatabase : RoomDatabase() {
    abstract fun analysisDao(): AnalysisDao

    companion object {
        @Volatile
        private var INSTANCE: PimovilDatabase? = null

        fun getDatabase(context: Context): PimovilDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PimovilDatabase::class.java,
                    "pimovil_database"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
