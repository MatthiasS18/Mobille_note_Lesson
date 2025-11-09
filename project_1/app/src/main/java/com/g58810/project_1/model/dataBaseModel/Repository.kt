package com.g58810.project_1.model.dataBaseModel

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.g58810.project_1.database.LessonDatabase
import com.g58810.project_1.database.LessonItem

object Repository {

    var sortedDirectoryList by mutableStateOf<Map<String, Map<String, FilenameAndUrl>>>(mapOf()) // Represents a sorted list of directories containing filename and URL mappings
    var filesOfDirectory by mutableStateOf<Map<String, FilenameAndUrl>>(mapOf()) // Represents the files within a specific directory
    var lessonListFavorite by mutableStateOf<List<LessonItem>>(listOf()) // Represents the list of favorite lesson items
    var directoryName by mutableStateOf("") // Represents the name of the current directory
    private var database: LessonDatabase? = null // Represents the database instance

    /**
     * Initializes the database if it is not already initialized.
     *
     * @param context The context to use for initializing the database.
     */
    fun initDataBase(context: Context) {
        if (database == null) {
            database = LessonDatabase.getInstance(context)
        }
    }

    /**
     * Retrieves all lesson items from the database.
     *
     * @return A list of LessonItem objects.
     */
    suspend fun getAllNotesFromDatabase(): List<LessonItem> {
        database?.let { theDatabase ->
            return theDatabase.theDAO().getAllLessons()
        }
        return listOf()
    }

    /**
     * Inserts a new lesson item into the database.
     *
     * @param lesson The content of the lesson to insert.
     */
    suspend fun insertNoteInDatabase(lesson: String) {
        database?.let { theDatabase ->
            val newLesson = LessonItem(0, lesson)
            theDatabase.theDAO().insertNote(newLesson)
        }
    }

    /**
     * Deletes a specific lesson item from the database.
     *
     * @param lesson The LessonItem object to delete.
     */
    private suspend fun deleteLesson(lesson: LessonItem) {
        database?.let { theDatabase ->
            return theDatabase.theDAO().delete(lesson.contentText)
        }
    }

    /**
     * Checks if a lesson is present in the database.
     *
     * @param lessonName The name of the lesson to check.
     * @return True if the lesson is present, false otherwise.
     */
    suspend fun isLessonInDatabase(lessonName: String): Boolean {
        return database?.theDAO()?.getLessonByName(lessonName) != null
    }

    /**
     * Deletes all lessons from the database.
     */
    suspend fun deleteAllLessons() {
        database?.theDAO()?.deleteAll()
    }

    /**
     * Removes a lesson from the database if it exists, updates the favorite lesson list,
     * and sets the isSelected property of the corresponding file to false.
     *
     * @param fileName The name of the file to remove.
     */
    suspend fun removeLessonInTheDb(fileName: String) {
        if (isLessonInDatabase(fileName)) {
            deleteLesson(LessonItem(0, fileName))
            lessonListFavorite = getAllNotesFromDatabase()
            sortedDirectoryList[fileName]?.get(fileName)?.isSelected = false
        }
    }

    /**
     * Retrieves the lesson of a specified directory and updates the filesOfDirectory property.
     *
     * @param directory The name of the directory to retrieve the lessons from.
     */
    fun getLessonOfDirectory(directory: String) {
        directoryName = directory
        val filesMap = sortedDirectoryList[directory]
        if (filesMap != null) {
            filesOfDirectory = filesMap
        }
    }
}