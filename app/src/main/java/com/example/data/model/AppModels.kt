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

/**
 * Developer contact links are fixed constants in code (not user-editable).
 * Update these values before publishing if needed.
 */
object DeveloperContact {
    const val DEVELOPER_NAME = "عدي"
    const val INSTAGRAM_URL = "https://instagram.com/hams.alzelal"
    const val WHATSAPP_NUMBER = "962790000000"
    const val WHATSAPP_URL = "https://wa.me/$WHATSAPP_NUMBER"
    const val OTHER_CONTACT_URL = "mailto:oday@hamsalzelal.app"
}
