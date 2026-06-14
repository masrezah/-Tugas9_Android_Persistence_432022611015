package com.example.tugas9androidpersistence

import android.app.Application
import com.example.tugas9androidpersistence.data.NoteRepository
import com.example.tugas9androidpersistence.database.NoteDatabase

class PersistenceApplication : Application() {

    private val database by lazy {
        NoteDatabase.getInstance(this)
    }

    val repository by lazy {
        NoteRepository(database.noteDao())
    }
}
