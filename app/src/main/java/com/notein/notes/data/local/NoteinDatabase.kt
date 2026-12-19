package com.notein.notes.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.notein.notes.data.model.CategoryEntity
import com.notein.notes.data.model.NoteEntity
import com.notein.notes.data.model.TaskEntity

@Database(
    entities = [NoteEntity::class, CategoryEntity::class, TaskEntity::class],
    version = 1,
    exportSchema = false
)
abstract class NoteinDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao
    abstract fun categoryDao(): CategoryDao
    abstract fun taskDao(): TaskDao

    companion object {
        @Volatile
        private var INSTANCE: NoteinDatabase? = null

        fun getInstance(context: Context): NoteinDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NoteinDatabase::class.java,
                    "notein_database.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
