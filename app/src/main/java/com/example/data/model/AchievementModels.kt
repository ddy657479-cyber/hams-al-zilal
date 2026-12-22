// نموذج ومنطق الإنجازات (10 إنجازات محلية بدون إنترنت) — همس الظلال
package com.example.data.model

import androidx.compose.runtime.Immutable

enum class AchievementId(
    val storageValue: String,
    val title: String,
    val description: String,
    val emoji: String,
    val target: Int
) {
    THE_BEGINNING(
        storageValue = "the_beginning",
        title = "البداية",
        description = "افتح التطبيق لأول مرة",
        emoji = "🌙",
        target = 1
    ),
    FIRST_BOOK(
        storageValue = "first_book",
        title = "أول كتاب",
        description = "أكمل كتاباً كاملاً (50 صفحة)",
        emoji = "📘",
        target = 1
    ),
    AVID_READER(
        storageValue = "avid_reader",
        title = "قارئ نهم",
        description = "اقرأ 100 صفحة",
        emoji = "📖",
        target = 100
    ),
    READING_ADDICT(
        storageValue = "reading_addict",
        title = "مدمن قراءة",
        description = "اقرأ 500 صفحة",
        emoji = "🔥",
        target = 500
    ),
    WEEK_STREAK(
        storageValue = "week_streak",
        title = "أسبوع متواصل",
        description = "7 أيام متتالية من القراءة",
        emoji = "⚡",
        target = 7
    ),
    MONTH_OF_SHADOWS(
        storageValue = "month_of_shadows",
        title = "شهر من الظلال",
        description = "30 يوماً متتالية",
        emoji = "👑",
        target = 30
    ),
    WORD_KEEPER(
        storageValue = "word_keeper",
        title = "حافظ الكلمات",
        description = "احفظ 10 اقتباسات في المفضلة",
        emoji = "⭐",
        target = 10
    ),
    DREAM_INTERPRETER(
        storageValue = "dream_interpreter",
        title = "مفسر الأحلام",
        description = "فسّر 5 أحلام",
        emoji = "🔮",
        target = 5
    ),
    SHADOW_POET(
        storageValue = "shadow_poet",
        title = "شاعر الظل",
        description = "اقرأ 50 قصيدة شعر",
        emoji = "🪶",
        target = 50
    ),
    DEVELOPER_WHISPER(
        storageValue = "developer_whisper",
        title = "همسة المطور",
        description = "افتح الإعدادات",
        emoji = "⚙️",
        target = 1
    );

    companion object {
        fun fromStorage(value: String): AchievementId? =
            entries.firstOrNull { it.storageValue == value }
    }
}

@Immutable
data class AchievementStatus(
    val id: AchievementId,
    val current: Int,
    val isUnlocked: Boolean
) {
    val progressFraction: Float
        get() = if (id.target <= 0) 0f else (current.toFloat() / id.target.toFloat()).coerceIn(0f, 1f)
}

fun evaluateAchievements(
    completedBooksCount: Int,
    totalPagesRead: Int,
    streakDays: Int,
    favoritesCount: Int,
    dreamsInterpretedCount: Int,
    poemsReadCount: Int,
    settingsOpened: Boolean,
    persistedUnlockedIds: Set<String> = emptySet()
): List<AchievementStatus> {
    return AchievementId.entries.map { id ->
        val currentValue = when (id) {
            AchievementId.THE_BEGINNING -> 1
            AchievementId.FIRST_BOOK -> completedBooksCount
            AchievementId.AVID_READER -> totalPagesRead
            AchievementId.READING_ADDICT -> totalPagesRead
            AchievementId.WEEK_STREAK -> streakDays
            AchievementId.MONTH_OF_SHADOWS -> streakDays
            AchievementId.WORD_KEEPER -> favoritesCount
            AchievementId.DREAM_INTERPRETER -> dreamsInterpretedCount
            AchievementId.SHADOW_POET -> poemsReadCount
            AchievementId.DEVELOPER_WHISPER -> if (settingsOpened) 1 else 0
        }.coerceAtLeast(0)

        val unlocked = currentValue >= id.target || persistedUnlockedIds.contains(id.storageValue)
        AchievementStatus(
            id = id,
            current = if (unlocked) maxOf(currentValue, id.target) else currentValue,
            isUnlocked = unlocked
        )
    }
}
