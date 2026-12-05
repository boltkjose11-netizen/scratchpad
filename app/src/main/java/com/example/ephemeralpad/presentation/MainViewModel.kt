package com.example.ephemeralpad.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ephemeralpad.domain.model.DurationOption
import com.example.ephemeralpad.domain.model.Note
import com.example.ephemeralpad.domain.usecase.AddNoteUseCase
import com.example.ephemeralpad.domain.usecase.DeleteNoteUseCase
import com.example.ephemeralpad.domain.usecase.GetActiveNotesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    getActiveNotes: GetActiveNotesUseCase,
    private val addNoteUseCase: AddNoteUseCase,
    private val deleteNoteUseCase: DeleteNoteUseCase
) : ViewModel() {

    val notes: StateFlow<List<Note>> = getActiveNotes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _selectedDuration = MutableStateFlow(DurationOption.TWENTY_FOUR_HOURS)
    val selectedDuration: StateFlow<DurationOption> = _selectedDuration.asStateFlow()

    fun selectDuration(option: DurationOption) {
        _selectedDuration.value = option
    }

    fun saveNote(text: String) {
        val duration = _selectedDuration.value
        viewModelScope.launch {
            addNoteUseCase(rawText = text, duration = duration)
        }
    }

    fun burnNote(id: Long) {
        viewModelScope.launch { deleteNoteUseCase(id) }
    }
}
