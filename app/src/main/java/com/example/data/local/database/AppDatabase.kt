package com.example.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.local.database.dao.PortfolioDao
import com.example.data.local.database.entities.*

@Database(
    entities = [
        ProfileEntity::class,
        ProjectEntity::class,
        SkillEntity::class,
        ExperienceEntity::class,
        EducationEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun portfolioDao(): PortfolioDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "portfolio_database"
                )
                .fallbackToDestructiveMigration() // safe for simple template prototyping
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
