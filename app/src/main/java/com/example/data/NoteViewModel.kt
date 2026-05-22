package com.example.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class NoteViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: NoteRepository

    val searchQuery = MutableStateFlow("")

    val notesState: StateFlow<List<Note>>

    // Editor UI State
    val isEditing = MutableStateFlow(false)
    val editingNoteId = MutableStateFlow<Int?>(null) // null when creating
    val titleInput = MutableStateFlow("")
    val contentInput = MutableStateFlow("")
    val colorHexInput = MutableStateFlow("#FFF7C2")
    val isPinnedInput = MutableStateFlow(false)

    init {
        val database = NoteDatabase.getDatabase(application)
        repository = NoteRepository(database.noteDao())

        notesState = searchQuery
            .flatMapLatest { query ->
                if (query.isBlank()) {
                    repository.allNotesStream
                } else {
                    repository.searchNotesStream(query)
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )
    }

    fun startNewNote() {
        editingNoteId.value = null
        titleInput.value = ""
        contentInput.value = ""
        colorHexInput.value = "#FFF7C2" // Warm yellow default
        isPinnedInput.value = false
        isEditing.value = true
    }

    fun startEditNote(note: Note) {
        editingNoteId.value = note.id
        titleInput.value = note.title
        contentInput.value = note.content
        colorHexInput.value = note.colorHex
        isPinnedInput.value = note.isPinned
        isEditing.value = true
    }

    fun closeEditor() {
        isEditing.value = false
        editingNoteId.value = null
    }

    fun selectColor(hex: String) {
        colorHexInput.value = hex
    }

    fun togglePinned() {
        isPinnedInput.value = !isPinnedInput.value
    }

    fun saveNote() {
        val title = titleInput.value.trim()
        val content = contentInput.value.trim()

        if (title.isEmpty() && content.isEmpty()) {
            closeEditor()
            return
        }

        viewModelScope.launch {
            val id = editingNoteId.value
            if (id == null) {
                // New note
                val newNote = Note(
                    title = title,
                    content = content,
                    colorHex = colorHexInput.value,
                    isPinned = isPinnedInput.value,
                    timestamp = System.currentTimeMillis()
                )
                repository.insertNote(newNote)
            } else {
                // Update note
                val existingNote = repository.getNoteById(id)
                if (existingNote != null) {
                    val updatedNote = existingNote.copy(
                        title = title,
                        content = content,
                        colorHex = colorHexInput.value,
                        isPinned = isPinnedInput.value,
                        timestamp = System.currentTimeMillis()
                    )
                    repository.updateNote(updatedNote)
                }
            }
            closeEditor()
        }
    }

    fun deleteNote(note: Note) {
        viewModelScope.launch {
            repository.deleteNote(note)
        }
    }

    fun restoreNote(note: Note) {
        viewModelScope.launch {
            repository.insertNote(note)
        }
    }

    fun togglePinnedDirect(note: Note) {
        viewModelScope.launch {
            repository.updateNote(note.copy(isPinned = !note.isPinned))
        }
    }
}
