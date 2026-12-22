package com.example.data.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class BookId(val storageKey: String) {
    PSYCHOLOGY("page_psychology"),
    MYSTERY("page_mystery"),
    MEMORIES("page_memories"),
    MOTIVATION("page_motivation"),
    DISTRUST("page_distrust")
}

data class BookPage(
    val number: Int,
    val title: String,
    val body: String,
    val reflection: String
)

data class Book(
    val id: BookId,
    val title: String,
    val description: String,
    val tagline: String,
    val icon: ImageVector,
    val accentColor: Color,
    val pages: List<BookPage>
)
