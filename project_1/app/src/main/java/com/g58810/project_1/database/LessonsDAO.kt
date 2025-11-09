package com.g58810.project_1.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

/**
 * Data Access Object (DAO) for interacting with the LessonItems table in the database.
 */
@Dao
interface LessonsDAO {

    /**
     * Inserts a lesson item into the database.
     * If there is a conflict (e.g., an item with the same ID already exists), the insert is ignored.
     *
     * @param item The lesson item to insert.
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertNote(item: LessonItem)

    /**
     * Retrieves all lesson items from the database.
     *
     * @return A list of all lesson items.
     */
    @Query("SELECT * FROM LessonItems")
    suspend fun getAllLessons(): List<LessonItem>

    /**
     * Deletes a lesson item from the database based on its content text.
     *
     * @param fileName The content text of the lesson item to delete.
     */
    @Query("DELETE FROM LessonItems WHERE contentText = :fileName")
    suspend fun delete(fileName: String)

    /**
     * Retrieves a lesson item from the database based on its content text.
     *
     * @param lessonName The content text of the lesson item to retrieve.
     * @return The lesson item with the specified content text, or null if no such item exists.
     */
    @Query("SELECT * FROM LessonItems WHERE contentText = :lessonName LIMIT 1")
    suspend fun getLessonByName(lessonName: String): LessonItem?

    /**
     * Deletes all lesson items from the database.
     */
    @Query("DELETE FROM LessonItems")
    suspend fun deleteAll()
}

