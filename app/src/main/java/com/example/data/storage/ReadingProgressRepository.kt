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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Context.readingProgressDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "whisper_reading_progress"
)

data class StoredAppData(
    val lastReadPages: Map<BookId, Int> = BookId.entries.associateWith { 0 },
    val favorites: List<FavoriteItem> = emptyList(),
    val selectedFont: AppFont = AppFont.CAIRO,
    val fontScale: Float = 1.0f,
    val pagesReadToday: Int = 0,
    val minutesToday: Int = 0,
    val notificationsEnabled: Boolean = false,
    val notificationHour: Int = 9,
    val notificationMinute: Int = 0,
    val lockEnabled: Boolean = false,
    val pinHash: String? = null,
    val biometricEnabled: Boolean = false
)

class ReadingProgressRepository(private val context: Context) {

    private object Keys {
        val FAVORITES_JSON = stringPreferencesKey("favorites_json")
        val SELECTED_FONT = stringPreferencesKey("selected_font")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val STATS_DATE = stringPreferencesKey("stats_date")
        val PAGES_TODAY = intPreferencesKey("pages_today")
        val MINUTES_TODAY = intPreferencesKey("minutes_today")
        val READ_KEYS_TODAY = stringPreferencesKey("read_keys_today")
        val NOTIF_ENABLED = booleanPreferencesKey("notif_enabled")
        val NOTIF_HOUR = intPreferencesKey("notif_hour")
        val NOTIF_MINUTE = intPreferencesKey("notif_minute")
        val LOCK_ENABLED = booleanPreferencesKey("lock_enabled")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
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

            StoredAppData(
                lastReadPages = BookId.entries.associateWith { bookId ->
                    (prefs[intPreferencesKey(bookId.storageKey)] ?: 0).coerceIn(0, 49)
                },
                favorites = decodeFavorites(prefs[Keys.FAVORITES_JSON]),
                selectedFont = AppFont.fromStorage(prefs[Keys.SELECTED_FONT]),
                fontScale = (prefs[Keys.FONT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.4f),
                pagesReadToday = if (isSameDay) prefs[Keys.PAGES_TODAY] ?: 0 else 0,
                minutesToday = if (isSameDay) prefs[Keys.MINUTES_TODAY] ?: 0 else 0,
                notificationsEnabled = prefs[Keys.NOTIF_ENABLED] ?: false,
                notificationHour = (prefs[Keys.NOTIF_HOUR] ?: 9).coerceIn(0, 23),
                notificationMinute = (prefs[Keys.NOTIF_MINUTE] ?: 0).coerceIn(0, 59),
                lockEnabled = prefs[Keys.LOCK_ENABLED] ?: false,
                pinHash = prefs[Keys.PIN_HASH],
                biometricEnabled = prefs[Keys.BIOMETRIC_ENABLED] ?: false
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
                prefs[Keys.READ_KEYS_TODAY] = existingSet.joinToString(",")
                prefs[Keys.PAGES_TODAY] = existingSet.size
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

        private fun currentDateKey(): String =
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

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
    }
}
