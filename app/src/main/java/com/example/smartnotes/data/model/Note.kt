package com.example.smartnotes.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import java.util.Date

@Parcelize
data class Note(
    val id: String = "",
    val title: String = "",
    val content: String = "",
    val userId: String = "",
    val createdAt: Date = Date(),
    val updatedAt: Date = Date()
) : Parcelable {
     
    fun isBlank() = title.isBlank() && content.isBlank()
}