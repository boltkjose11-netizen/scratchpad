package com.example.ephemeralpad.domain.repository

import com.example.ephemeralpad.domain.model.Note
import kotlinx.coroutines.flow.Flow

interface NoteRepository {
    fun observeActiveNotes(): Flow<List<Note>>
    suspend fun getActiveNotesSnapshot(): List<Note>
    suspend fun addNote(content: String, ttlMillis: Long = TWENTY_FOUR_HOURS_MS)
    suspend fun deleteNote(id: Long)
    suspend fun purgeExpiredNotes()

    companion object {
        const val TWENTY_FOUR_HOURS_MS = 24L * 60L * 60L * 1000L
    }
}
