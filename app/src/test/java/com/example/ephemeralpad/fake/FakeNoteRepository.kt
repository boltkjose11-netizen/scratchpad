package com.example.ephemeralpad.fake

import com.example.ephemeralpad.domain.model.Note
import com.example.ephemeralpad.domain.repository.NoteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeNoteRepository(
    private val clock: () -> Long = { System.currentTimeMillis() }
) : NoteRepository {

    private val notesFlow = MutableStateFlow<List<Note>>(emptyList())
    private var nextId = 1L

    override fun observeActiveNotes(): Flow<List<Note>> =
        notesFlow.map { list ->
            val now = clock()
            list.filter { it.expiresAt > now }
                .sortedByDescending { it.createdAt }
        }

    override suspend fun getActiveNotesSnapshot(): List<Note> {
        val now = clock()
        return notesFlow.value
            .filter { it.expiresAt > now }
            .sortedByDescending { it.createdAt }
    }

    override suspend fun addNote(content: String, ttlMillis: Long) {
        val now = clock()
        val note = Note(
            id = nextId++,
            content = content,
            createdAt = now,
            expiresAt = now + ttlMillis
        )
        notesFlow.update { it + note }
    }

    override suspend fun deleteNote(id: Long) {
        notesFlow.update { list -> list.filterNot { it.id == id } }
    }

    override suspend fun purgeExpiredNotes() {
        val now = clock()
        notesFlow.update { list -> list.filter { it.expiresAt > now } }
    }

    fun storedCount(): Int = notesFlow.value.size
}
