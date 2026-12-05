package com.example.ephemeralpad.data.repository

import android.content.Context
import androidx.glance.appwidget.updateAll
import com.example.ephemeralpad.data.local.NoteDao
import com.example.ephemeralpad.data.local.NoteEntity
import com.example.ephemeralpad.domain.model.Note
import com.example.ephemeralpad.domain.repository.NoteRepository
import com.example.ephemeralpad.presentation.widget.ScratchpadWidget
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class NoteRepositoryImpl @Inject constructor(
    private val dao: NoteDao,
    @ApplicationContext private val context: Context
) : NoteRepository {

    override fun observeActiveNotes(): Flow<List<Note>> =
        dao.observeActive(System.currentTimeMillis()).map { list ->
            val now = System.currentTimeMillis()
            list.filter { it.expiresAt > now }.map { it.toDomain() }
        }

    override suspend fun getActiveNotesSnapshot(): List<Note> =
        dao.getActiveSnapshot(System.currentTimeMillis()).map { it.toDomain() }

    override suspend fun addNote(content: String, ttlMillis: Long) {
        val now = System.currentTimeMillis()
        dao.insert(
            NoteEntity(
                content = content,
                createdAt = now,
                expiresAt = now + ttlMillis
            )
        )
        ScratchpadWidget().updateAll(context)
    }

    override suspend fun deleteNote(id: Long) {
        dao.deleteById(id)
        ScratchpadWidget().updateAll(context)
    }

    override suspend fun purgeExpiredNotes() {
        val deleted = dao.deleteExpired(System.currentTimeMillis())
        if (deleted > 0) {
            ScratchpadWidget().updateAll(context)
        }
    }
}
