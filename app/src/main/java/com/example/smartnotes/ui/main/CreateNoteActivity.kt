package com.example.smartnotes.ui.main

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.smartnotes.databinding.ActivityCreateNoteBinding
import com.example.smartnotes.data.model.Note
import com.example.smartnotes.ui.viewmodels.NotesViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CreateNoteActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCreateNoteBinding
    private val viewModel: NotesViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateNoteBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnSave.setOnClickListener {
            val title = binding.etTitle.text.toString()
            val content = binding.etContent.text.toString()

            when {
                title.isEmpty() -> binding.etTitle.error = "Введите заголовок"
                content.isEmpty() -> binding.etContent.error = "Введите текст заметки"
                else -> {
                    viewModel.saveNote(Note(title = title, content = content))
                    finish()  
                }
            }
        }
    }
}