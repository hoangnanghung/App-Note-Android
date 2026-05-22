package com.example.data

import kotlinx.coroutines.flow.Flow

class NoteRepository(private val noteDao: NoteDao) {
    val allNotesStream: Flow<List<Note>> = noteDao.getAllNotesStream()

    fun searchNotesStream(query: String): Flow<List<Note>> {
        val formattedQuery = "%$query%"
        return noteDao.searchNotesStream(formattedQuery)
    }

    suspend fun getNoteById(id: Int): Note? {
        return noteDao.getNoteById(id)
    }

    suspend fun insertNote(note: Note): Long {
        return noteDao.insertNote(note)
    }

    suspend fun updateNote(note: Note) {
        noteDao.updateNote(note)
    }

    suspend fun deleteNote(note: Note) {
        noteDao.deleteNote(note)
    }
}
