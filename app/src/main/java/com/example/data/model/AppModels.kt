package com.example.data.model

enum class AppFont(val displayName: String, val storageValue: String) {
    CAIRO("Cairo", "cairo"),
    TAJAWAL("Tajawal", "tajawal"),
    AMIRI("Amiri", "amiri");

    companion object {
        fun fromStorage(value: String?): AppFont =
            entries.firstOrNull { it.storageValue == value } ?: CAIRO
    }
}

enum class FavoriteType(val storageValue: String) {
    BOOK_PAGE("book_page"),
    QUOTE("quote"),
    REAL_FIGURE("real_figure"),
    ANIME("anime"),
    DREAM("dream"),
    POETRY("poetry");

    companion object {
        fun fromStorage(value: String?): FavoriteType =
            entries.firstOrNull { it.storageValue == value } ?: QUOTE
    }
}

data class FavoriteItem(
    val id: String,
    val type: FavoriteType,
    val title: String,
    val body: String,
    val secondary: String? = null
)
