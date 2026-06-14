package com.example.tugas9androidpersistence.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.tugas9androidpersistence.dao.NoteDao
import com.example.tugas9androidpersistence.model.StudyNote

@Database(
    entities = [StudyNote::class],
    version = 1,
    exportSchema = false
)
abstract class NoteDatabase : RoomDatabase() {

    abstract fun noteDao(): NoteDao

    companion object {
        @Volatile
        private var INSTANCE: NoteDatabase? = null

        fun getInstance(context: Context): NoteDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    NoteDatabase::class.java,
                    "study_note_database"
                ).build()

                INSTANCE = instance
                instance
            }
        }
    }
}
