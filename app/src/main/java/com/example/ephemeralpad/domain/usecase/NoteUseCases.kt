package com.example.ephemeralpad.domain.usecase

import com.example.ephemeralpad.domain.model.DurationOption
import com.example.ephemeralpad.domain.model.Note
import com.example.ephemeralpad.domain.repository.NoteRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetActiveNotesUseCase @Inject constructor(
    private val repository: NoteRepository
) {
    operator fun invoke(): Flow<List<Note>> = repository.observeActiveNotes()
}

class AddNoteUseCase @Inject constructor(
    private val repository: NoteRepository
) {
    suspend operator fun invoke(
        rawText: String,
        duration: DurationOption = DurationOption.TWENTY_FOUR_HOURS
    ) {
        val trimmed = rawText.trim()
        if (trimmed.isNotEmpty()) {
            repository.addNote(content = trimmed, ttlMillis = duration.ttlMillis)
        }
    }
}

class DeleteNoteUseCase @Inject constructor(
    private val repository: NoteRepository
) {
    suspend operator fun invoke(id: Long) = repository.deleteNote(id)
}
