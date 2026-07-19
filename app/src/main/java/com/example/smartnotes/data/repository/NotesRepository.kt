package com.example.smartnotes.data.repository

import com.example.smartnotes.data.model.Note
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.util.*

class NotesRepository(private val db: FirebaseFirestore) {
    suspend fun getNotes(userId: String): List<Note> {
        return db.collection("notes")
            .whereEqualTo("userId", userId)
            .get()
            .await()
            .toObjects(Note::class.java)
    }

    suspend fun saveNote(note: Note) {
        val noteRef = if (note.id.isEmpty()) {
            db.collection("notes").document()
        } else {
            db.collection("notes").document(note.id)
        }

        noteRef.set(
            note.copy(
                id = noteRef.id,
                updatedAt = Date()
            )
        ).await()  
    }

    suspend fun deleteNote(noteId: String) {
        try {
            db.collection("notes").document(noteId).delete().await()
        } catch (e: Exception) {
            throw e  
        }
    }
}