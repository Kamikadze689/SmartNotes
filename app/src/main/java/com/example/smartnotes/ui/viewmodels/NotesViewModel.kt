package com.example.smartnotes.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartnotes.data.model.Note
import com.example.smartnotes.data.repository.NotesRepository
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotesViewModel @Inject constructor(
    private val repository: NotesRepository
) : ViewModel() {
    private val _notes = MutableStateFlow<List<Note>>(emptyList())
    val notes: StateFlow<List<Note>> = _notes.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadNotes()
    }

    fun loadNotes() {
        viewModelScope.launch {
            _isLoading.value = true
            val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return@launch
            _notes.value = repository.getNotes(userId)
            _isLoading.value = false
        }
    }

    fun saveNote(note: Note) {
        viewModelScope.launch {
            _isLoading.value = true
            val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return@launch
            repository.saveNote(note.copy(userId = userId))
            loadNotes()  
        }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                repository.deleteNote(noteId)
                loadNotes()  
            } catch (e: Exception) {
                 
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }
}