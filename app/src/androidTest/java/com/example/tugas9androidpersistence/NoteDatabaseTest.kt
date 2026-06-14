package com.example.tugas9androidpersistence

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.tugas9androidpersistence.dao.NoteDao
import com.example.tugas9androidpersistence.database.NoteDatabase
import com.example.tugas9androidpersistence.model.StudyNote
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NoteDatabaseTest {

    private lateinit var database: NoteDatabase
    private lateinit var noteDao: NoteDao

    @Before
    fun createDatabase() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        database = Room.inMemoryDatabaseBuilder(
            context,
            NoteDatabase::class.java
        ).allowMainThreadQueries().build()

        noteDao = database.noteDao()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun insertAndReadNote() = runBlocking {
        val note = StudyNote(
            title = "Belajar Room",
            description = "Data berhasil disimpan secara lokal"
        )

        noteDao.insert(note)

        val notes = noteDao.getAllNotes()

        assertEquals(1, notes.size)
        assertEquals("Belajar Room", notes[0].title)
        assertEquals("Data berhasil disimpan secara lokal", notes[0].description)
    }

    @Test
    fun updateNote() = runBlocking {
        val note = StudyNote(
            id = 1,
            title = "Judul Awal",
            description = "Deskripsi awal"
        )

        noteDao.insert(note)

        val updatedNote = note.copy(
            title = "Judul Baru",
            description = "Deskripsi baru"
        )

        noteDao.update(updatedNote)

        val result = noteDao.getNoteById(1)

        assertNotNull(result)
        assertEquals("Judul Baru", result?.title)
        assertEquals("Deskripsi baru", result?.description)
    }

    @Test
    fun deleteNote() = runBlocking {
        val note = StudyNote(
            id = 1,
            title = "Data Dihapus",
            description = "Data ini akan dihapus"
        )

        noteDao.insert(note)
        noteDao.delete(note)

        val result = noteDao.getNoteById(1)

        assertNull(result)
    }
}