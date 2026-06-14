package com.example.tugas9androidpersistence.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.tugas9androidpersistence.model.StudyNote
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: StudyNote): Long

    @Query("SELECT * FROM study_notes ORDER BY updatedAt DESC")
    fun observeAllNotes(): Flow<List<StudyNote>>

    @Query("SELECT * FROM study_notes ORDER BY updatedAt DESC")
    suspend fun getAllNotes(): List<StudyNote>

    @Query("SELECT * FROM study_notes WHERE id = :noteId LIMIT 1")
    suspend fun getNoteById(noteId: Int): StudyNote?

    @Update
    suspend fun update(note: StudyNote): Int

    @Delete
    suspend fun delete(note: StudyNote): Int

    @Query("DELETE FROM study_notes")
    suspend fun deleteAll()
}
