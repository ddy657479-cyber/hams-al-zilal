package com.example.data.model

enum class PoemCategory(val displayName: String, val storageValue: String) {
    REFLECTION("تأمل", "reflection"),
    MYSTERY("غموض", "mystery"),
    SADNESS("حزن", "sadness"),
    HOPE("أمل", "hope"),
    LOVE("حب", "love"),
    SILENCE("صمت", "silence"),
    FREEDOM("حرية", "freedom"),
    HOMELAND("وطن", "homeland"),
    PHILOSOPHY("فلسفة", "philosophy"),
    PROSE_POETRY("نثر شعري", "prose_poetry")
}

data class PoemItem(
    val id: String,
    val category: PoemCategory,
    val text: String,
    val poet: String
)
