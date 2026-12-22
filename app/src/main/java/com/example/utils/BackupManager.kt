// مدير النسخ الاحتياطي المحلي (تصدير واستيراد JSON عبر Storage Access Framework بدون إنترنت) — همس الظلال
package com.example.utils

import android.content.Context
import android.net.Uri
import com.example.data.model.AppFont
import com.example.data.model.BookId
import com.example.data.model.FavoriteItem
import com.example.data.model.FavoriteType
import com.example.data.model.JournalEntry
import com.example.data.storage.StoredAppData
import com.example.ui.theme.GlowPalette
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter

data class BackupData(
    val version: Int,
    val lastReadPages: Map<BookId, Int>,
    val favorites: List<FavoriteItem>,
    val journalEntries: List<JournalEntry>,
    val selectedFont: AppFont,
    val fontScale: Float,
    val dailyGoalPages: Int,
    val weeklyPages: Map<String, Int>,
    val pagesReadToday: Int,
    val minutesToday: Int,
    val dreamsInterpretedCount: Int,
    val streakDays: Int,
    val welcomeCompleted: Boolean,
    val notificationsEnabled: Boolean,
    val notificationHour: Int,
    val notificationMinute: Int,
    val absenceReminderEnabled: Boolean,
    val glowPalette: GlowPalette = GlowPalette.VIOLET,
    val readPoemIds: Set<String> = emptySet(),
    val settingsOpened: Boolean = false,
    val unlockedAchievementIds: Set<String> = emptySet()
)

object BackupManager {
    const val BACKUP_FILENAME = "shadow_backup.json"
    private const val BACKUP_VERSION = 1
    private const val APP_SIGNATURE = "hams_al_zilal"
    private const val MAX_BACKUP_BYTES = 5 * 1024 * 1024 // 5 MB safety limit

    fun serialize(data: StoredAppData): String {
        val root = JSONObject()
        root.put("app", APP_SIGNATURE)
        root.put("version", BACKUP_VERSION)
        root.put("exportedAt", System.currentTimeMillis())

        val progressObj = JSONObject()
        data.lastReadPages.forEach { (bookId, page) ->
            progressObj.put(bookId.name, page.coerceIn(0, 49))
        }
        root.put("lastReadPages", progressObj)

        val favoritesArr = JSONArray()
        data.favorites.forEach { item ->
            favoritesArr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("type", item.type.storageValue)
                    put("title", item.title)
                    put("body", item.body)
                    if (item.secondary != null) put("secondary", item.secondary)
                }
            )
        }
        root.put("favorites", favoritesArr)

        val journalArr = JSONArray()
        data.journalEntries.forEach { entry ->
            journalArr.put(
                JSONObject().apply {
                    put("id", entry.id)
                    put("title", entry.title)
                    put("body", entry.body)
                    put("dateLabel", entry.dateLabel)
                    put("timestamp", entry.timestamp)
                }
            )
        }
        root.put("journalEntries", journalArr)

        val weeklyObj = JSONObject()
        data.weeklyPages.forEach { (dateKey, count) ->
            weeklyObj.put(dateKey, count.coerceAtLeast(0))
        }
        root.put(
            "stats",
            JSONObject().apply {
                put("pagesReadToday", data.pagesReadToday.coerceAtLeast(0))
                put("minutesToday", data.minutesToday.coerceAtLeast(0))
                put("dailyGoalPages", data.dailyGoalPages.coerceIn(5, 30))
                put("dreamsInterpretedCount", data.dreamsInterpretedCount.coerceAtLeast(0))
                put("streakDays", data.streakDays.coerceAtLeast(1))
                put("weeklyPages", weeklyObj)
            }
        )

        root.put(
            "settings",
            JSONObject().apply {
                put("selectedFont", data.selectedFont.storageValue)
                put("fontScale", data.fontScale.toDouble().coerceIn(0.85, 1.4))
                put("glowPalette", data.glowPalette.storageValue)
                put("welcomeCompleted", data.welcomeCompleted)
                put("notificationsEnabled", data.notificationsEnabled)
                put("notificationHour", data.notificationHour.coerceIn(0, 23))
                put("notificationMinute", data.notificationMinute.coerceIn(0, 59))
                put("absenceReminderEnabled", data.absenceReminderEnabled)
                put("settingsOpened", data.settingsOpened)
            }
        )

        val readPoemsArr = JSONArray()
        data.readPoemIds.forEach { readPoemsArr.put(it) }
        root.put("readPoemIds", readPoemsArr)

        val unlockedArr = JSONArray()
        data.unlockedAchievementIds.forEach { unlockedArr.put(it) }
        root.put("unlockedAchievementIds", unlockedArr)

        return root.toString(2)
    }

    fun parse(jsonString: String): BackupData? {
        if (jsonString.isBlank() || jsonString.toByteArray(Charsets.UTF_8).size > MAX_BACKUP_BYTES) {
            return null
        }
        return try {
            val root = JSONObject(jsonString)
            val app = root.optString("app")
            val version = root.optInt("version", -1)
            if (app != APP_SIGNATURE || version !in 1..BACKUP_VERSION) {
                return null
            }

            // Reading progress
            val progressObj = root.optJSONObject("lastReadPages") ?: JSONObject()
            val lastReadPages = BookId.entries.associateWith { bookId ->
                progressObj.optInt(bookId.name, 0).coerceIn(0, 49)
            }

            // Favorites (including saved poetry, quotes, book pages, dreams)
            val favoritesArr = root.optJSONArray("favorites") ?: JSONArray()
            val favorites = buildList {
                for (i in 0 until favoritesArr.length()) {
                    val obj = favoritesArr.optJSONObject(i) ?: continue
                    val id = obj.optString("id")
                    val body = obj.optString("body")
                    if (id.isBlank() || body.isBlank()) continue
                    add(
                        FavoriteItem(
                            id = id,
                            type = FavoriteType.fromStorage(obj.optString("type")),
                            title = obj.optString("title"),
                            body = body,
                            secondary = if (obj.has("secondary") && !obj.isNull("secondary")) {
                                obj.optString("secondary")
                            } else {
                                null
                            }
                        )
                    )
                }
            }

            // Journal entries
            val journalArr = root.optJSONArray("journalEntries") ?: JSONArray()
            val journalEntries = buildList {
                for (i in 0 until journalArr.length()) {
                    val obj = journalArr.optJSONObject(i) ?: continue
                    val id = obj.optString("id")
                    val body = obj.optString("body")
                    if (id.isBlank() || body.isBlank()) continue
                    add(
                        JournalEntry(
                            id = id,
                            title = obj.optString("title"),
                            body = body,
                            dateLabel = obj.optString("dateLabel"),
                            timestamp = obj.optLong("timestamp", 0L).coerceAtLeast(0L)
                        )
                    )
                }
            }

            // Stats
            val statsObj = root.optJSONObject("stats") ?: JSONObject()
            val weeklyObj = statsObj.optJSONObject("weeklyPages") ?: JSONObject()
            val weeklyPages = buildMap {
                val keys = weeklyObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    if (key.matches(Regex("\\d{4}-\\d{2}-\\d{2}"))) {
                        put(key, weeklyObj.optInt(key, 0).coerceAtLeast(0))
                    }
                }
            }

            val rawGoal = statsObj.optInt("dailyGoalPages", 10)
            val safeGoal = if (rawGoal in listOf(5, 10, 20, 30)) rawGoal else 10

            // Settings
            val settingsObj = root.optJSONObject("settings") ?: JSONObject()

            val readPoemsArr = root.optJSONArray("readPoemIds") ?: JSONArray()
            val readPoemIds = buildSet {
                for (i in 0 until readPoemsArr.length()) {
                    val id = readPoemsArr.optString(i)
                    if (id.isNotBlank()) add(id)
                }
            }

            val unlockedArr = root.optJSONArray("unlockedAchievementIds") ?: JSONArray()
            val unlockedIds = buildSet {
                for (i in 0 until unlockedArr.length()) {
                    val id = unlockedArr.optString(i)
                    if (id.isNotBlank()) add(id)
                }
            }

            BackupData(
                version = version,
                lastReadPages = lastReadPages,
                favorites = favorites,
                journalEntries = journalEntries,
                selectedFont = AppFont.fromStorage(settingsObj.optString("selectedFont")),
                fontScale = settingsObj.optDouble("fontScale", 1.0).toFloat().coerceIn(0.85f, 1.4f),
                dailyGoalPages = safeGoal,
                weeklyPages = weeklyPages,
                pagesReadToday = statsObj.optInt("pagesReadToday", 0).coerceAtLeast(0),
                minutesToday = statsObj.optInt("minutesToday", 0).coerceAtLeast(0),
                dreamsInterpretedCount = statsObj.optInt("dreamsInterpretedCount", 0).coerceAtLeast(0),
                streakDays = statsObj.optInt("streakDays", 1).coerceAtLeast(1),
                welcomeCompleted = settingsObj.optBoolean("welcomeCompleted", true),
                notificationsEnabled = settingsObj.optBoolean("notificationsEnabled", false),
                notificationHour = settingsObj.optInt("notificationHour", 9).coerceIn(0, 23),
                notificationMinute = settingsObj.optInt("notificationMinute", 0).coerceIn(0, 59),
                absenceReminderEnabled = settingsObj.optBoolean("absenceReminderEnabled", true),
                glowPalette = GlowPalette.fromStorage(settingsObj.optString("glowPalette")),
                readPoemIds = readPoemIds,
                settingsOpened = settingsObj.optBoolean("settingsOpened", false),
                unlockedAchievementIds = unlockedIds
            )
        } catch (_: Exception) {
            null
        }
    }

    fun writeToUri(context: Context, uri: Uri, jsonContent: String): Boolean {
        return try {
            val stream = try {
                context.contentResolver.openOutputStream(uri, "wt")
            } catch (_: Exception) {
                context.contentResolver.openOutputStream(uri)
            }
            stream?.use { out ->
                OutputStreamWriter(out, Charsets.UTF_8).use { writer ->
                    writer.write(jsonContent)
                    writer.flush()
                }
                true
            } ?: false
        } catch (_: Exception) {
            false
        }
    }

    fun readFromUri(context: Context, uri: Uri): String? {
        return try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { reader ->
                    val sb = StringBuilder()
                    val buffer = CharArray(4096)
                    var totalChars = 0
                    while (true) {
                        val read = reader.read(buffer)
                        if (read == -1) break
                        totalChars += read
                        if (totalChars > MAX_BACKUP_BYTES) return null
                        sb.appendRange(buffer, 0, read)
                    }
                    sb.toString()
                }
            }
        } catch (_: Exception) {
            null
        }
    }
}
