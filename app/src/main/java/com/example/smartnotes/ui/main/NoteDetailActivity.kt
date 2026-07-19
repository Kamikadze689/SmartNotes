package com.example.smartnotes.ui.main

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.smartnotes.databinding.ActivityNoteDetailBinding
import com.example.smartnotes.data.model.Note
import com.example.smartnotes.ui.viewmodels.NotesViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class NoteDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityNoteDetailBinding
    private val viewModel: NotesViewModel by viewModels()
    private lateinit var currentNote: Note

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNoteDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        currentNote = intent?.getParcelableExtra(EXTRA_NOTE) ?: run {
            finish()
            return
        }

        displayNote()
        setupListeners()
    }

    private fun displayNote() {
        binding.etTitle.setText(currentNote.title)
        binding.etContent.setText(currentNote.content)
    }

    private fun setupListeners() {
        binding.btnSave.setOnClickListener {
            saveUpdatedNote()
        }

        binding.btnDelete.setOnClickListener {
            showDeleteConfirmationDialog()
        }
    }

    private fun saveUpdatedNote() {
        val updatedNote = currentNote.copy(
            title = binding.etTitle.text.toString(),
            content = binding.etContent.text.toString()
        )
        viewModel.saveNote(updatedNote)
        finish()
    }

    private fun showDeleteConfirmationDialog() {
        AlertDialog.Builder(this)
            .setTitle("Удаление заметки")
            .setMessage("Вы уверены, что хотите удалить эту заметку?")
            .setPositiveButton("Удалить") { _, _ ->
                viewModel.deleteNote(currentNote.id)
                finish()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    companion object {
        const val EXTRA_NOTE = "extra_note_key"

        fun getIntent(context: Context, note: Note): Intent {
            return Intent(context, NoteDetailActivity::class.java).apply {
                putExtra(EXTRA_NOTE, note)
            }
        }
    }
}