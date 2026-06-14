package com.example.tugas9androidpersistence.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tugas9androidpersistence.data.NoteRepository
import com.example.tugas9androidpersistence.model.StudyNote
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NoteViewModel(
    private val repository: NoteRepository
) : ViewModel() {

    val notes: StateFlow<List<StudyNote>> = repository.observedNotes.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun addNote(title: String, description: String) {
        launchDatabaseTask("Data berhasil disimpan") {
            repository.insert(
                StudyNote(
                    title = title.trim(),
                    description = description.trim()
                )
            )
        }
    }

    fun updateNote(note: StudyNote, title: String, description: String) {
        launchDatabaseTask("Data berhasil diperbarui") {
            val updatedNote = note.copy(
                title = title.trim(),
                description = description.trim(),
                updatedAt = System.currentTimeMillis()
            )
            repository.update(updatedNote)
        }
    }

    fun deleteNote(note: StudyNote) {
        launchDatabaseTask("Data berhasil dihapus") {
            repository.delete(note)
        }
    }

    fun clearMessage() {
        _message.value = null
    }

    private fun launchDatabaseTask(
        successMessage: String,
        task: suspend () -> Unit
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                task()
                _message.value = successMessage
            } catch (exception: Exception) {
                _message.value = "Terjadi kesalahan: ${exception.localizedMessage ?: "operasi database gagal"}"
            }
        }
    }
}
