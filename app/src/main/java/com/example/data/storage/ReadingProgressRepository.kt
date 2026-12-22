package com.example.data.storage

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppFont
import com.example.data.model.BookId
import com.example.data.model.FavoriteItem
import com.example.data.model.FavoriteType
import com.example.data.model.JournalEntry
import com.example.ui.theme.GlowPalette
import com.example.utils.BackupData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val Context.readingProgressDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "whisper_reading_progress"
)

data class StoredAppData(
    val lastReadPages: Map<BookId, Int> = BookId.entries.associateWith { 0 },
    val favorites: List<FavoriteItem> = emptyList(),
    val journalEntries: List<JournalEntry> = emptyList(),
    val selectedFont: AppFont = AppFont.CAIRO,
    val fontScale: Float = 1.0f,
    val pagesReadToday: Int = 0,
    val minutesToday: Int = 0,
    val dailyGoalPages: Int = 10,
    val weeklyPages: Map<String, Int> = emptyMap(),
    val dreamsInterpretedCount: Int = 0,
    val streakDays: Int = 1,
    val welcomeCompleted: Boolean = false,
    val notificationsEnabled: Boolean = false,
    val notificationHour: Int = 9,
    val notificationMinute: Int = 0,
    val absenceReminderEnabled: Boolean = true,
    val lockEnabled: Boolean = false,
    val pinHash: String? = null,
    val biometricEnabled: Boolean = false,
    val glowPalette: GlowPalette = GlowPalette.VIOLET,
    val readPoemIds: Set<String> = emptySet(),
    val settingsOpened: Boolean = false,
    val unlockedAchievementIds: Set<String> = emptySet()
)

class ReadingProgressRepository(private val context: Context) {

    private object Keys {
        val FAVORITES_JSON = stringPreferencesKey("favorites_json")
        val JOURNAL_ENCRYPTED = stringPreferencesKey("journal_entries_encrypted")
        val SELECTED_FONT = stringPreferencesKey("selected_font")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val STATS_DATE = stringPreferencesKey("stats_date")
        val PAGES_TODAY = intPreferencesKey("pages_today")
        val MINUTES_TODAY = intPreferencesKey("minutes_today")
        val READ_KEYS_TODAY = stringPreferencesKey("read_keys_today")
        val DAILY_GOAL_PAGES = intPreferencesKey("daily_goal_pages")
        val WEEKLY_PAGES_JSON = stringPreferencesKey("weekly_pages_json")
        val DREAMS_INTERPRETED = intPreferencesKey("dreams_interpreted")
        val STREAK_DAYS = intPreferencesKey("streak_days")
        val LAST_ACTIVE_DATE = stringPreferencesKey("last_active_date")
        val WELCOME_COMPLETED = booleanPreferencesKey("welcome_completed")
        val NOTIF_ENABLED = booleanPreferencesKey("notif_enabled")
        val NOTIF_HOUR = intPreferencesKey("notif_hour")
        val NOTIF_MINUTE = intPreferencesKey("notif_minute")
        val ABSENCE_REMINDER_ENABLED = booleanPreferencesKey("absence_reminder_enabled")
        val LOCK_ENABLED = booleanPreferencesKey("lock_enabled")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
        val GLOW_PALETTE = stringPreferencesKey("glow_palette")
        val READ_POEM_IDS = stringPreferencesKey("read_poem_ids")
        val SETTINGS_OPENED = booleanPreferencesKey("settings_opened")
        val UNLOCKED_ACHIEVEMENT_IDS = stringPreferencesKey("unlocked_achievement_ids")
    }

    val appDataFlow: Flow<StoredAppData> = context.readingProgressDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            val today = currentDateKey()
            val storedDate = prefs[Keys.STATS_DATE]
            val isSameDay = storedDate == today
            val pagesToday = if (isSameDay) prefs[Keys.PAGES_TODAY] ?: 0 else 0
            val weeklyMap = decodeWeeklyPages(prefs[Keys.WEEKLY_PAGES_JSON]).toMutableMap().apply {
                if (pagesToday > 0) this[today] = pagesToday
            }

            StoredAppData(
                lastReadPages = BookId.entries.associateWith { bookId ->
                    (prefs[intPreferencesKey(bookId.storageKey)] ?: 0).coerceIn(0, 49)
                },
                favorites = decodeFavorites(prefs[Keys.FAVORITES_JSON]),
                journalEntries = decodeJournalEntries(prefs[Keys.JOURNAL_ENCRYPTED]),
                selectedFont = AppFont.fromStorage(prefs[Keys.SELECTED_FONT]),
                fontScale = (prefs[Keys.FONT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.4f),
                pagesReadToday = pagesToday,
                minutesToday = if (isSameDay) prefs[Keys.MINUTES_TODAY] ?: 0 else 0,
                dailyGoalPages = (prefs[Keys.DAILY_GOAL_PAGES] ?: 10).coerceIn(5, 30),
                weeklyPages = weeklyMap,
                dreamsInterpretedCount = prefs[Keys.DREAMS_INTERPRETED] ?: 0,
                streakDays = (prefs[Keys.STREAK_DAYS] ?: 1).coerceAtLeast(1),
                welcomeCompleted = prefs[Keys.WELCOME_COMPLETED] ?: false,
                notificationsEnabled = prefs[Keys.NOTIF_ENABLED] ?: false,
                notificationHour = (prefs[Keys.NOTIF_HOUR] ?: 9).coerceIn(0, 23),
                notificationMinute = (prefs[Keys.NOTIF_MINUTE] ?: 0).coerceIn(0, 59),
                absenceReminderEnabled = prefs[Keys.ABSENCE_REMINDER_ENABLED] ?: true,
                lockEnabled = prefs[Keys.LOCK_ENABLED] ?: false,
                pinHash = prefs[Keys.PIN_HASH],
                biometricEnabled = prefs[Keys.BIOMETRIC_ENABLED] ?: false,
                glowPalette = GlowPalette.fromStorage(prefs[Keys.GLOW_PALETTE]),
                readPoemIds = decodeCsvSet(prefs[Keys.READ_POEM_IDS]),
                settingsOpened = prefs[Keys.SETTINGS_OPENED] ?: false,
                unlockedAchievementIds = decodeCsvSet(prefs[Keys.UNLOCKED_ACHIEVEMENT_IDS])
            )
        }

    suspend fun saveLastPage(bookId: BookId, pageIndex: Int) {
        val clamped = pageIndex.coerceIn(0, 49)
        val today = currentDateKey()
        val pageToken = "${bookId.name}:$clamped"

        context.readingProgressDataStore.edit { prefs ->
            prefs[intPreferencesKey(bookId.storageKey)] = clamped

            val storedDate = prefs[Keys.STATS_DATE]
            val existingSet = if (storedDate == today) {
                prefs[Keys.READ_KEYS_TODAY]?.split(",")?.filter { it.isNotBlank() }?.toMutableSet()
                    ?: mutableSetOf()
            } else {
                prefs[Keys.STATS_DATE] = today
                prefs[Keys.MINUTES_TODAY] = 0
                mutableSetOf()
            }
            if (existingSet.add(pageToken)) {
                val count = existingSet.size
                prefs[Keys.READ_KEYS_TODAY] = existingSet.joinToString(",")
                prefs[Keys.PAGES_TODAY] = count

                val weekly = decodeWeeklyPages(prefs[Keys.WEEKLY_PAGES_JSON]).toMutableMap()
                weekly[today] = count
                prefs[Keys.WEEKLY_PAGES_JSON] = encodeWeeklyPages(pruneWeekly(weekly))
            }
        }
    }

    suspend fun incrementMinutesToday() {
        val today = currentDateKey()
        context.readingProgressDataStore.edit { prefs ->
            if (prefs[Keys.STATS_DATE] != today) {
                prefs[Keys.STATS_DATE] = today
                prefs[Keys.PAGES_TODAY] = 0
                prefs[Keys.READ_KEYS_TODAY] = ""
                prefs[Keys.MINUTES_TODAY] = 1
            } else {
                val current = prefs[Keys.MINUTES_TODAY] ?: 0
                prefs[Keys.MINUTES_TODAY] = current + 1
            }
        }
    }

    suspend fun setDailyGoalPages(goal: Int) {
        val validGoal = if (goal in listOf(5, 10, 20, 30)) goal else 10
        context.readingProgressDataStore.edit { prefs ->
            prefs[Keys.DAILY_GOAL_PAGES] = validGoal
        }
    }

    suspend fun setWelcomeCompleted(completed: Boolean) {
        context.readingProgressDataStore.edit { prefs ->
            prefs[Keys.WELCOME_COMPLETED] = completed
        }
    }

    suspend fun setAbsenceReminderEnabled(enabled: Boolean) {
        context.readingProgressDataStore.edit { prefs ->
            prefs[Keys.ABSENCE_REMINDER_ENABLED] = enabled
        }
    }

    suspend fun saveJournalEntry(entry: JournalEntry) {
        context.readingProgressDataStore.edit { prefs ->
            val current = decodeJournalEntries(prefs[Keys.JOURNAL_ENCRYPTED]).toMutableList()
            val idx = current.indexOfFirst { it.id == entry.id }
            if (idx >= 0) {
                current[idx] = entry
            } else {
                current.add(0, entry)
            }
            prefs[Keys.JOURNAL_ENCRYPTED] = encodeJournalEntries(current)
        }
    }

    suspend fun deleteJournalEntry(id: String) {
        context.readingProgressDataStore.edit { prefs ->
            val filtered = decodeJournalEntries(prefs[Keys.JOURNAL_ENCRYPTED]).filterNot { it.id == id }
            prefs[Keys.JOURNAL_ENCRYPTED] = encodeJournalEntries(filtered)
        }
    }

    suspend fun incrementDreamsInterpreted() {
        context.readingProgressDataStore.edit { prefs ->
            val current = prefs[Keys.DREAMS_INTERPRETED] ?: 0
            prefs[Keys.DREAMS_INTERPRETED] = current + 1
        }
    }

    suspend fun recordDailyVisit() {
        val today = currentDateKey()
        val yesterday = yesterdayDateKey()
        context.readingProgressDataStore.edit { prefs ->
            val lastActive = prefs[Keys.LAST_ACTIVE_DATE]
            if (lastActive == today) return@edit
            val currentStreak = prefs[Keys.STREAK_DAYS] ?: 0
            val nextStreak = if (lastActive == yesterday) currentStreak + 1 else 1
            prefs[Keys.LAST_ACTIVE_DATE] = today
            prefs[Keys.STREAK_DAYS] = nextStreak.coerceAtLeast(1)
        }
    }

    suspend fun toggleFavorite(item: FavoriteItem) {
        context.readingProgressDataStore.edit { prefs ->
            val current = decodeFavorites(prefs[Keys.FAVORITES_JSON]).toMutableList()
            val idx = current.indexOfFirst { it.id == item.id }
            if (idx >= 0) {
                current.removeAt(idx)
            } else {
                current.add(0, item)
            }
            prefs[Keys.FAVORITES_JSON] = encodeFavorites(current)
        }
    }

    suspend fun removeFavorite(id: String) {
        context.readingProgressDataStore.edit { prefs ->
            val filtered = decodeFavorites(prefs[Keys.FAVORITES_JSON]).filterNot { it.id == id }
            prefs[Keys.FAVORITES_JSON] = encodeFavorites(filtered)
        }
    }

    suspend fun setFont(font: AppFont) {
        context.readingProgressDataStore.edit { prefs ->
            prefs[Keys.SELECTED_FONT] = font.storageValue
        }
    }

    suspend fun setFontScale(scale: Float) {
        context.readingProgressDataStore.edit { prefs ->
            prefs[Keys.FONT_SCALE] = scale.coerceIn(0.85f, 1.4f)
        }
    }

    suspend fun setNotificationSettings(enabled: Boolean, hour: Int, minute: Int) {
        context.readingProgressDataStore.edit { prefs ->
            prefs[Keys.NOTIF_ENABLED] = enabled
            prefs[Keys.NOTIF_HOUR] = hour.coerceIn(0, 23)
            prefs[Keys.NOTIF_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun setLockSettings(enabled: Boolean, rawPin: String?, biometricEnabled: Boolean) {
        context.readingProgressDataStore.edit { prefs ->
            prefs[Keys.LOCK_ENABLED] = enabled
            if (rawPin != null && rawPin.length == 4) {
                prefs[Keys.PIN_HASH] = sha256(rawPin)
            }
            prefs[Keys.BIOMETRIC_ENABLED] = biometricEnabled
        }
    }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        context.readingProgressDataStore.edit { prefs ->
            prefs[Keys.BIOMETRIC_ENABLED] = enabled
        }
    }

    suspend fun setGlowPalette(palette: GlowPalette) {
        context.readingProgressDataStore.edit { prefs ->
            prefs[Keys.GLOW_PALETTE] = palette.storageValue
        }
    }

    suspend fun markPoemRead(poemId: String) {
        if (poemId.isBlank()) return
        context.readingProgressDataStore.edit { prefs ->
            val current = decodeCsvSet(prefs[Keys.READ_POEM_IDS]).toMutableSet()
            if (current.add(poemId)) {
                prefs[Keys.READ_POEM_IDS] = current.joinToString(",")
            }
        }
    }

    suspend fun markSettingsOpened() {
        context.readingProgressDataStore.edit { prefs ->
            if (prefs[Keys.SETTINGS_OPENED] != true) {
                prefs[Keys.SETTINGS_OPENED] = true
            }
        }
    }

    suspend fun addUnlockedAchievements(ids: Set<String>) {
        if (ids.isEmpty()) return
        context.readingProgressDataStore.edit { prefs ->
            val current = decodeCsvSet(prefs[Keys.UNLOCKED_ACHIEVEMENT_IDS]).toMutableSet()
            if (current.addAll(ids)) {
                prefs[Keys.UNLOCKED_ACHIEVEMENT_IDS] = current.joinToString(",")
            }
        }
    }

    private fun decodeCsvSet(raw: String?): Set<String> =
        raw?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }?.toSet() ?: emptySet()

    suspend fun restoreFromBackup(backup: BackupData) {
        val today = currentDateKey()
        context.readingProgressDataStore.edit { prefs ->
            backup.lastReadPages.forEach { (bookId, page) ->
                prefs[intPreferencesKey(bookId.storageKey)] = page.coerceIn(0, 49)
            }
            prefs[Keys.FAVORITES_JSON] = encodeFavorites(backup.favorites)
            prefs[Keys.JOURNAL_ENCRYPTED] = encodeJournalEntries(backup.journalEntries)
            prefs[Keys.SELECTED_FONT] = backup.selectedFont.storageValue
            prefs[Keys.FONT_SCALE] = backup.fontScale.coerceIn(0.85f, 1.4f)
            prefs[Keys.GLOW_PALETTE] = backup.glowPalette.storageValue
            prefs[Keys.DAILY_GOAL_PAGES] = if (backup.dailyGoalPages in listOf(5, 10, 20, 30)) backup.dailyGoalPages else 10
            prefs[Keys.WEEKLY_PAGES_JSON] = encodeWeeklyPages(pruneWeekly(backup.weeklyPages))
            prefs[Keys.STATS_DATE] = today
            prefs[Keys.PAGES_TODAY] = backup.pagesReadToday.coerceAtLeast(0)
            prefs[Keys.MINUTES_TODAY] = backup.minutesToday.coerceAtLeast(0)
            prefs[Keys.DREAMS_INTERPRETED] = backup.dreamsInterpretedCount.coerceAtLeast(0)
            prefs[Keys.STREAK_DAYS] = backup.streakDays.coerceAtLeast(1)
            prefs[Keys.WELCOME_COMPLETED] = backup.welcomeCompleted
            prefs[Keys.NOTIF_ENABLED] = backup.notificationsEnabled
            prefs[Keys.NOTIF_HOUR] = backup.notificationHour.coerceIn(0, 23)
            prefs[Keys.NOTIF_MINUTE] = backup.notificationMinute.coerceIn(0, 59)
            prefs[Keys.ABSENCE_REMINDER_ENABLED] = backup.absenceReminderEnabled
            prefs[Keys.READ_POEM_IDS] = backup.readPoemIds.joinToString(",")
            prefs[Keys.SETTINGS_OPENED] = backup.settingsOpened
            prefs[Keys.UNLOCKED_ACHIEVEMENT_IDS] = backup.unlockedAchievementIds.joinToString(",")
        }
    }

    suspend fun clearAllData() {
        context.readingProgressDataStore.edit { prefs ->
            prefs.clear()
        }
    }

    companion object {
        fun sha256(input: String): String {
            val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
            return bytes.joinToString("") { "%02x".format(it) }
        }

        fun currentDateKey(): String =
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

        fun lastSevenDateKeys(): List<String> {
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val cal = Calendar.getInstance()
            val keys = MutableList(7) { "" }
            for (i in 6 downTo 0) {
                keys[i] = fmt.format(cal.time)
                cal.add(Calendar.DAY_OF_YEAR, -1)
            }
            return keys
        }

        fun dayShortLabel(dateKey: String): String {
            return try {
                val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(dateKey) ?: return ""
                SimpleDateFormat("EE", Locale("ar")).format(parsed)
            } catch (_: Exception) {
                ""
            }
        }

        private fun yesterdayDateKey(): String {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -1)
            return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
        }

        private fun pruneWeekly(map: Map<String, Int>): Map<String, Int> {
            val keep = lastSevenDateKeys().toSet()
            return map.filterKeys { it in keep }
        }

        private fun encodeWeeklyPages(map: Map<String, Int>): String {
            val obj = JSONObject()
            map.forEach { (k, v) -> obj.put(k, v) }
            return obj.toString()
        }

        private fun decodeWeeklyPages(json: String?): Map<String, Int> {
            if (json.isNullOrBlank()) return emptyMap()
            return try {
                val obj = JSONObject(json)
                buildMap {
                    val keys = obj.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        put(k, obj.optInt(k, 0).coerceAtLeast(0))
                    }
                }
            } catch (_: Exception) {
                emptyMap()
            }
        }

        private fun encodeFavorites(items: List<FavoriteItem>): String {
            val arr = JSONArray()
            items.forEach { item ->
                val obj = JSONObject()
                obj.put("id", item.id)
                obj.put("type", item.type.storageValue)
                obj.put("title", item.title)
                obj.put("body", item.body)
                if (item.secondary != null) obj.put("secondary", item.secondary)
                arr.put(obj)
            }
            return arr.toString()
        }

        private fun decodeFavorites(json: String?): List<FavoriteItem> {
            if (json.isNullOrBlank()) return emptyList()
            return try {
                val arr = JSONArray(json)
                buildList {
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        add(
                            FavoriteItem(
                                id = obj.getString("id"),
                                type = FavoriteType.fromStorage(obj.optString("type")),
                                title = obj.optString("title"),
                                body = obj.optString("body"),
                                secondary = if (obj.has("secondary")) obj.optString("secondary") else null
                            )
                        )
                    }
                }
            } catch (_: Exception) {
                emptyList()
            }
        }

        private fun encodeJournalEntries(items: List<JournalEntry>): String {
            val arr = JSONArray()
            items.forEach { entry ->
                val obj = JSONObject()
                obj.put("id", entry.id)
                obj.put("title", entry.title)
                obj.put("body", entry.body)
                obj.put("dateLabel", entry.dateLabel)
                obj.put("timestamp", entry.timestamp)
                arr.put(obj)
            }
            return JournalCryptoHelper.encrypt(arr.toString())
        }

        private fun decodeJournalEntries(encrypted: String?): List<JournalEntry> {
            val rawJson = JournalCryptoHelper.decrypt(encrypted)
            if (rawJson.isBlank()) return emptyList()
            return try {
                val arr = JSONArray(rawJson)
                buildList {
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        add(
                            JournalEntry(
                                id = obj.optString("id"),
                                title = obj.optString("title"),
                                body = obj.optString("body"),
                                dateLabel = obj.optString("dateLabel"),
                                timestamp = obj.optLong("timestamp", 0L)
                            )
                        )
                    }
                }
            } catch (_: Exception) {
                emptyList()
            }
        }
    }
}
