package com.example.data.model

data class ShadowCard(
    val id: Int,
    val symbol: String,
    val reflection: String,
    val question: String
)

data class JournalEntry(
    val id: String,
    val title: String,
    val body: String,
    val dateLabel: String,
    val timestamp: Long
)
