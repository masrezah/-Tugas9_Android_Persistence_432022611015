package com.example.tugas9androidpersistence.data

import com.example.tugas9androidpersistence.dao.NoteDao
import com.example.tugas9androidpersistence.model.StudyNote
import kotlinx.coroutines.flow.Flow

class NoteRepository(
    private val noteDao: NoteDao
) {

    val observedNotes: Flow<List<StudyNote>> = noteDao.observeAllNotes()

    suspend fun insert(note: StudyNote): Long {
        return noteDao.insert(note)
    }

    suspend fun getAllNotes(): List<StudyNote> {
        return noteDao.getAllNotes()
    }

    suspend fun update(note: StudyNote): Int {
        return noteDao.update(note)
    }

    suspend fun delete(note: StudyNote): Int {
        return noteDao.delete(note)
    }
}
