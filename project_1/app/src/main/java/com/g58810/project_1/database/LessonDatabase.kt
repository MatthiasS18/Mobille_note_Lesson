package com.g58810.project_1.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * A Room database to store lessons.
 */
@Database(entities = [LessonItem::class], version = 1, exportSchema = false)


/**
 * Provides access to DAO methods for database operations.
 *
 * @return LessonsDAO instance.
 */
abstract class LessonDatabase : RoomDatabase() {
    abstract fun theDAO(): LessonsDAO

    companion object {
        private const val DATABASE_NAME = "lessons_db"
        private var sInstance: LessonDatabase? = null

        /**
         * Retrieves the singleton instance of the database.
         *
         * @param context The application context.
         * @return The singleton instance of LessonDatabase.
         */
        fun getInstance(context: Context): LessonDatabase {
            if ((sInstance == null)) {
                val dbBuilder = Room.databaseBuilder(
                    context.applicationContext,
                    LessonDatabase::class.java,
                    DATABASE_NAME
                )
                sInstance = dbBuilder.build()
            }
            return sInstance!!
        }
    }
}