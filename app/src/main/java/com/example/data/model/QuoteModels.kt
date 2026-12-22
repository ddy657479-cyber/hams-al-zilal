package com.example.data.model

data class QuoteItem(
    val id: Int,
    val text: String,
    val author: String,
    val source: String? = null
)
