package com.g58810.project_1.database

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Represents a lesson item entity in the database.
 *
 * @property id The unique ID of the lesson item. This is the primary key and is auto-generated.
 * @property contentText The content text of the lesson item.
 */
@Entity(tableName = "LessonItems")
data class LessonItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,           // COLUMN 1
    val contentText: String    // COLUMN 2
)
