// شاشة الإعدادات — المرحلة الثالثة (إحصائيات أسبوعية + هدف القراءة + تذكير الغياب + إعادة الترحيب) — همس الظلال
package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.app.TimePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.model.AppFont
import com.example.data.storage.ReadingProgressRepository
import com.example.ui.components.BreathingGlowText
import com.example.ui.components.CosmicBackdrop
import com.example.ui.theme.CardMidnight
import com.example.ui.theme.CardMidnightElevated
import com.example.ui.theme.GlowPalette
import com.example.ui.theme.LocalThemeColors
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.TrackDark
import com.example.utils.BackupManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

private val SettingsCardShape = RoundedCornerShape(24.dp)
private val StatTileShape = RoundedCornerShape(16.dp)
private val GoalOptions = listOf(5, 10, 20, 30)

@Composable
fun SettingsScreen(
    selectedFont: AppFont,
    fontScale: Float,
    selectedPalette: GlowPalette,
    dailyGoalPages: Int,
    weeklyPages: Map<String, Int>,
    notificationsEnabled: Boolean,
    notificationHour: Int,
    notificationMinute: Int,
    absenceReminderEnabled: Boolean,
    lockEnabled: Boolean,
    biometricEnabled: Boolean,
    completedBooksCount: Int,
    totalBooksCount: Int,
    totalPagesRead: Int,
    savedFavoritesCount: Int,
    dreamsInterpretedCount: Int,
    streakDays: Int,
    unlockedAchievementsCount: Int,
    totalAchievementsCount: Int,
    onSelectFont: (AppFont) -> Unit,
    onAdjustFontScale: (Float) -> Unit,
    onSelectPalette: (GlowPalette) -> Unit,
    onOpenAchievements: () -> Unit,
    onSelectDailyGoal: (Int) -> Unit,
    onSetNotificationEnabled: (Boolean) -> Unit,
    onSetNotificationTime: (Int, Int) -> Unit,
    onSetAbsenceReminderEnabled: (Boolean) -> Unit,
    onShowWelcomeAgain: () -> Unit,
    onEnableLockWithPin: (String) -> Unit,
    onDisableLock: () -> Unit,
    onSetBiometricEnabled: (Boolean) -> Unit,
    onExportBackupJson: () -> String,
    onImportBackupJson: suspend (String) -> Boolean,
    onClearAllData: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val themeColors = LocalThemeColors.current
    val GlowBright = themeColors.glowBright
    val GlowDeep = themeColors.glowDeep
    val GlowSoft = themeColors.glowSoft
    val SubtleBorder = themeColors.subtleBorder
    val SubtleGlass = themeColors.subtleGlass

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val listState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    var showClearDialog by remember { mutableStateOf(false) }
    var showPinSetupDialog by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }

    val biometricAvailable = remember(context) {
        val manager = BiometricManager.from(context)
        manager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) ==
            BiometricManager.BIOMETRIC_SUCCESS
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onSetNotificationEnabled(true)
        } else {
            onSetNotificationEnabled(false)
            Toast.makeText(
                context,
                context.getString(R.string.settings_notification_denied),
                Toast.LENGTH_LONG
            ).show()
        }
    }

    val showNoFileManagerToast = {
        Toast.makeText(
            context,
            context.getString(R.string.settings_backup_no_file_manager),
            Toast.LENGTH_LONG
        ).show()
    }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode != Activity.RESULT_OK) return@rememberLauncherForActivityResult
        val uri = result.data?.data ?: return@rememberLauncherForActivityResult
        coroutineScope.launch {
            val ok = try {
                val json = withContext(Dispatchers.Default) { onExportBackupJson() }
                withContext(Dispatchers.IO) {
                    BackupManager.writeToUri(context, uri, json)
                }
            } catch (_: Exception) {
                false
            }
            Toast.makeText(
                context,
                context.getString(
                    if (ok) R.string.settings_backup_export_success
                    else R.string.settings_backup_export_failed
                ),
                Toast.LENGTH_LONG
            ).show()
        }
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode != Activity.RESULT_OK) return@rememberLauncherForActivityResult
        val uri = result.data?.data ?: return@rememberLauncherForActivityResult
        coroutineScope.launch {
            val ok = try {
                val raw = withContext(Dispatchers.IO) {
                    BackupManager.readFromUri(context, uri)
                }
                raw != null && onImportBackupJson(raw)
            } catch (_: Exception) {
                false
            }
            Toast.makeText(
                context,
                context.getString(
                    if (ok) R.string.settings_backup_import_success
                    else R.string.settings_backup_import_invalid
                ),
                Toast.LENGTH_LONG
            ).show()
        }
    }

    val weeklySeries = remember(weeklyPages) {
        val keys = ReadingProgressRepository.lastSevenDateKeys()
        keys.map { key ->
            val label = ReadingProgressRepository.dayShortLabel(key)
            Pair(label, weeklyPages[key] ?: 0)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        CosmicBackdrop(showHeroMist = false)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
                .padding(top = statusTop + 6.dp, bottom = navBottom + 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("settings_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back_button),
                        tint = PrimaryText
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                BreathingGlowText(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.headlineMedium,
                    glowColor = GlowBright,
                    textColor = PrimaryText,
                    textAlign = TextAlign.Start
                )
            }

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("settings_lazy_list"),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Developer Contact Section (static text only — exact phone preserved)
                item(key = "developer_contact") {
                    SettingsCard {
                        Text(
                            text = "تواصل مع المطور عدي",
                            style = MaterialTheme.typography.titleMedium,
                            color = GlowSoft
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "إذا كنت تريد اقتراح ميزة أو إضافة",
                            style = MaterialTheme.typography.bodySmall,
                            color = SecondaryText
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "واتساب: +639464340589",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PrimaryText
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "إنستغرام: @g_iyu",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PrimaryText
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "تواصل آخر: @hams_al_zilal",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PrimaryText
                        )
                    }
                }

                // 1b. Theme Palette Customization (6 glowing dark themes)
                item(key = "theme_palette") {
                    SettingsCard {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Palette,
                                contentDescription = null,
                                tint = GlowSoft,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = stringResource(R.string.settings_theme_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = PrimaryText
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.settings_theme_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = SecondaryText
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GlowPalette.entries.forEach { palette ->
                                val isSelected = palette == selectedPalette
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("palette_option_${palette.storageValue}")
                                        .clip(CircleShape)
                                        .background(
                                            if (isSelected) palette.glowBright.copy(alpha = 0.20f)
                                            else Color.Transparent
                                        )
                                        .clickable { onSelectPalette(palette) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(if (isSelected) 38.dp else 32.dp)
                                            .clip(CircleShape)
                                            .background(
                                                Brush.radialGradient(
                                                    colors = listOf(palette.glowSoft, palette.glowBright, palette.glowDeep)
                                                )
                                            )
                                            .border(
                                                width = if (isSelected) 2.5.dp else 1.dp,
                                                color = if (isSelected) PrimaryText else palette.glowSoft.copy(alpha = 0.55f),
                                                shape = CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = palette.displayName,
                                                tint = Color(0xFF0A0612),
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "اللون الحالي: ${selectedPalette.displayName}",
                            style = MaterialTheme.typography.labelLarge,
                            color = GlowSoft
                        )
                    }
                }

                // 1c. Achievements Shortcut Card
                item(key = "achievements_shortcut") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 64.dp)
                            .testTag("settings_open_achievements_button")
                            .clip(SettingsCardShape)
                            .background(CardMidnightElevated.copy(alpha = 0.92f))
                            .border(1.2.dp, GlowBright.copy(alpha = 0.55f), SettingsCardShape)
                            .clickable(onClick = onOpenAchievements)
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(GlowDeep.copy(alpha = 0.35f))
                                    .border(1.dp, GlowBright.copy(alpha = 0.55f), RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEvents,
                                    contentDescription = null,
                                    tint = GlowBright,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = stringResource(R.string.achievements_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PrimaryText
                                )
                                Text(
                                    text = stringResource(
                                        R.string.achievements_summary_format,
                                        unlockedAchievementsCount,
                                        totalAchievementsCount
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = GlowSoft
                                )
                            }
                        }
                        Text(
                            text = stringResource(R.string.achievements_open_from_settings),
                            style = MaterialTheme.typography.labelMedium,
                            color = GlowSoft
                        )
                    }
                }

                // 2. Daily Reading Challenge Goal & Weekly Bar Chart
                item(key = "reading_challenge") {
                    SettingsCard {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Flag,
                                contentDescription = null,
                                tint = GlowSoft,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = stringResource(R.string.challenge_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = PrimaryText
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.challenge_goal_label),
                            style = MaterialTheme.typography.labelSmall,
                            color = SecondaryText
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GoalOptions.forEach { goal ->
                                val selected = goal == dailyGoalPages
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("goal_option_$goal")
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (selected) GlowDeep.copy(alpha = 0.65f) else CardMidnight)
                                        .border(
                                            width = 1.dp,
                                            color = if (selected) GlowBright else SubtleBorder,
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                        .clickable { onSelectDailyGoal(goal) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = stringResource(R.string.challenge_pages_unit, goal),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) PrimaryText else SecondaryText
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = stringResource(R.string.challenge_weekly_chart_title),
                            style = MaterialTheme.typography.labelMedium,
                            color = GlowSoft
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        WeeklyBarChart(
                            series = weeklySeries,
                            goal = dailyGoalPages
                        )
                    }
                }

                // 3. Expanded Reading & Usage Statistics Section
                item(key = "expanded_stats") {
                    SettingsCard {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Analytics,
                                contentDescription = null,
                                tint = GlowSoft,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = stringResource(R.string.stats_section_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = PrimaryText
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StatTile(
                                icon = Icons.Rounded.Book,
                                label = stringResource(R.string.stats_books_completed),
                                value = stringResource(R.string.stats_books_value, completedBooksCount, totalBooksCount),
                                modifier = Modifier.weight(1f)
                            )
                            StatTile(
                                icon = Icons.Rounded.MenuBook,
                                label = stringResource(R.string.stats_pages_read),
                                value = "$totalPagesRead",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StatTile(
                                icon = Icons.Rounded.Star,
                                label = stringResource(R.string.stats_saved_favorites),
                                value = "$savedFavoritesCount",
                                modifier = Modifier.weight(1f)
                            )
                            StatTile(
                                icon = Icons.Rounded.NightsStay,
                                label = stringResource(R.string.stats_dreams_interpreted),
                                value = "$dreamsInterpretedCount",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        StatTile(
                            icon = Icons.Rounded.LocalFireDepartment,
                            label = stringResource(R.string.stats_streak_days),
                            value = stringResource(R.string.stats_days_value, streakDays),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // 4. Font & Text Size Section
                item(key = "font_controls") {
                    SettingsCard {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TextFields,
                                contentDescription = null,
                                tint = GlowSoft,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = stringResource(R.string.font_section_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = PrimaryText
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AppFont.entries.forEach { font ->
                                val selected = font == selectedFont
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("font_option_${font.storageValue}")
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (selected) GlowDeep.copy(alpha = 0.62f) else CardMidnight)
                                        .border(
                                            width = 1.dp,
                                            color = if (selected) GlowBright else SubtleBorder,
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                        .clickable { onSelectFont(font) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = font.displayName,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) PrimaryText else SecondaryText
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(
                                onClick = { onAdjustFontScale(-0.08f) },
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(SubtleGlass)
                                    .border(1.dp, SubtleBorder, RoundedCornerShape(12.dp))
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Remove,
                                    contentDescription = stringResource(R.string.cd_font_decrease),
                                    tint = PrimaryText
                                )
                            }
                            Text(
                                text = "${(fontScale * 100).toInt()}%",
                                style = MaterialTheme.typography.titleMedium,
                                color = GlowSoft
                            )
                            IconButton(
                                onClick = { onAdjustFontScale(0.08f) },
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(SubtleGlass)
                                    .border(1.dp, SubtleBorder, RoundedCornerShape(12.dp))
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = stringResource(R.string.cd_font_increase),
                                    tint = PrimaryText
                                )
                            }
                        }
                    }
                }

                // 5. Daily Advice Notification & Absence Reminder Section
                item(key = "notifications") {
                    SettingsCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Notifications,
                                    contentDescription = null,
                                    tint = GlowSoft,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        text = stringResource(R.string.settings_notifications_title),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = PrimaryText
                                    )
                                    Text(
                                        text = stringResource(R.string.settings_notifications_subtitle),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SecondaryText
                                    )
                                }
                            }
                            Switch(
                                checked = notificationsEnabled,
                                onCheckedChange = { wantEnable ->
                                    if (wantEnable) {
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                            val hasPerm = ContextCompat.checkSelfPermission(
                                                context,
                                                Manifest.permission.POST_NOTIFICATIONS
                                            ) == PackageManager.PERMISSION_GRANTED
                                            if (hasPerm) {
                                                onSetNotificationEnabled(true)
                                            } else {
                                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                            }
                                        } else {
                                            onSetNotificationEnabled(true)
                                        }
                                    } else {
                                        onSetNotificationEnabled(false)
                                    }
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = PrimaryText,
                                    checkedTrackColor = GlowBright,
                                    uncheckedThumbColor = SecondaryText,
                                    uncheckedTrackColor = CardMidnight
                                ),
                                modifier = Modifier.testTag("settings_notif_switch")
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        val formattedTime = String.format(Locale.US, "%02d:%02d", notificationHour, notificationMinute)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(CardMidnight)
                                .border(1.dp, SubtleBorder, RoundedCornerShape(14.dp))
                                .clickable {
                                    TimePickerDialog(
                                        context,
                                        { _, h, m -> onSetNotificationTime(h, m) },
                                        notificationHour,
                                        notificationMinute,
                                        true
                                    ).show()
                                }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = GlowSoft,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = stringResource(R.string.settings_notification_time, formattedTime),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = PrimaryText
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // تذكير الغياب (3 أيام)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsActive,
                                    contentDescription = null,
                                    tint = GlowSoft,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        text = stringResource(R.string.settings_absence_title),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = PrimaryText
                                    )
                                    Text(
                                        text = stringResource(R.string.settings_absence_subtitle),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SecondaryText
                                    )
                                }
                            }
                            Switch(
                                checked = absenceReminderEnabled,
                                onCheckedChange = onSetAbsenceReminderEnabled,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = PrimaryText,
                                    checkedTrackColor = GlowBright,
                                    uncheckedThumbColor = SecondaryText,
                                    uncheckedTrackColor = CardMidnight
                                ),
                                modifier = Modifier.testTag("settings_absence_switch")
                            )
                        }
                    }
                }

                // 6. Privacy Lock Section (Optional PIN / Biometric — protects App + Journal)
                item(key = "privacy_lock") {
                    SettingsCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = GlowSoft,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        text = stringResource(R.string.settings_privacy_title),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = PrimaryText
                                    )
                                    Text(
                                        text = stringResource(R.string.settings_privacy_subtitle),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SecondaryText
                                    )
                                }
                            }
                            Switch(
                                checked = lockEnabled,
                                onCheckedChange = { enable ->
                                    if (enable) {
                                        pinInput = ""
                                        showPinSetupDialog = true
                                    } else {
                                        onDisableLock()
                                    }
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = PrimaryText,
                                    checkedTrackColor = GlowBright,
                                    uncheckedThumbColor = SecondaryText,
                                    uncheckedTrackColor = CardMidnight
                                ),
                                modifier = Modifier.testTag("settings_lock_switch")
                            )
                        }

                        if (lockEnabled) {
                            Spacer(modifier = Modifier.height(10.dp))
                            if (biometricAvailable) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Fingerprint,
                                            contentDescription = null,
                                            tint = GlowSoft,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = stringResource(R.string.settings_biometric_title),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = PrimaryText
                                        )
                                    }
                                    Switch(
                                        checked = biometricEnabled,
                                        onCheckedChange = onSetBiometricEnabled,
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = PrimaryText,
                                            checkedTrackColor = GlowBright
                                        )
                                    )
                                }
                            }
                            TextButton(
                                onClick = {
                                    pinInput = ""
                                    showPinSetupDialog = true
                                }
                            ) {
                                Text(stringResource(R.string.settings_change_pin), color = GlowSoft)
                            }
                        }
                    }
                }

                // 7. Offline JSON Backup Section (Export / Import via SAF)
                item(key = "backup_section") {
                    SettingsCard {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FileUpload,
                                contentDescription = null,
                                tint = GlowSoft,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = stringResource(R.string.settings_backup_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = PrimaryText
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.settings_backup_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = SecondaryText
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("settings_export_backup_button")
                                .clip(RoundedCornerShape(16.dp))
                                .background(GlowDeep.copy(alpha = 0.58f))
                                .border(1.dp, GlowBright.copy(alpha = 0.72f), RoundedCornerShape(16.dp))
                                .clickable {
                                    try {
                                        val createIntent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                                            addCategory(Intent.CATEGORY_OPENABLE)
                                            type = "application/json"
                                            putExtra(Intent.EXTRA_TITLE, BackupManager.BACKUP_FILENAME)
                                            addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
                                        }
                                        if (createIntent.resolveActivity(context.packageManager) == null) {
                                            showNoFileManagerToast()
                                            return@clickable
                                        }
                                        val chooser = Intent.createChooser(
                                            createIntent,
                                            context.getString(R.string.settings_backup_chooser_export)
                                        )
                                        exportBackupLauncher.launch(chooser)
                                    } catch (_: Exception) {
                                        showNoFileManagerToast()
                                    }
                                }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FileUpload,
                                    contentDescription = null,
                                    tint = PrimaryText,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = stringResource(R.string.settings_backup_export),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = PrimaryText
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("settings_import_backup_button")
                                .clip(RoundedCornerShape(16.dp))
                                .background(CardMidnight)
                                .border(1.dp, GlowSoft.copy(alpha = 0.48f), RoundedCornerShape(16.dp))
                                .clickable {
                                    try {
                                        val openIntent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                                            addCategory(Intent.CATEGORY_OPENABLE)
                                            type = "application/json"
                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                            putExtra(
                                                Intent.EXTRA_MIME_TYPES,
                                                arrayOf("application/json", "text/plain", "*/*")
                                            )
                                        }
                                        val resolvedIntent = if (openIntent.resolveActivity(context.packageManager) != null) {
                                            openIntent
                                        } else {
                                            val fallbackIntent = Intent(Intent.ACTION_GET_CONTENT).apply {
                                                addCategory(Intent.CATEGORY_OPENABLE)
                                                type = "*/*"
                                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                            }
                                            if (fallbackIntent.resolveActivity(context.packageManager) != null) {
                                                fallbackIntent
                                            } else {
                                                null
                                            }
                                        }
                                        if (resolvedIntent == null) {
                                            showNoFileManagerToast()
                                            return@clickable
                                        }
                                        val chooser = Intent.createChooser(
                                            resolvedIntent,
                                            context.getString(R.string.settings_backup_chooser_import)
                                        )
                                        importBackupLauncher.launch(chooser)
                                    } catch (_: Exception) {
                                        showNoFileManagerToast()
                                    }
                                }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FileDownload,
                                    contentDescription = null,
                                    tint = GlowSoft,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = stringResource(R.string.settings_backup_import),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = PrimaryText
                                )
                            }
                        }
                    }
                }

                // 8. Re-show Welcome Screen Button
                item(key = "replay_welcome") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("settings_show_welcome_button")
                            .clip(RoundedCornerShape(20.dp))
                            .background(GlowDeep.copy(alpha = 0.28f))
                            .border(1.dp, GlowBright.copy(alpha = 0.50f), RoundedCornerShape(20.dp))
                            .clickable {
                                onShowWelcomeAgain()
                                Toast.makeText(
                                    context,
                                    context.getString(R.string.settings_welcome_reset_done),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = GlowSoft
                            )
                            Text(
                                text = stringResource(R.string.settings_show_welcome_again),
                                style = MaterialTheme.typography.labelLarge,
                                color = PrimaryText
                            )
                        }
                    }
                }

                // 8. Clear My Data
                item(key = "clear_data") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("settings_clear_data_button")
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0x28E53935))
                            .border(1.dp, Color(0x66EF5350), RoundedCornerShape(20.dp))
                            .clickable { showClearDialog = true }
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteForever,
                                contentDescription = null,
                                tint = Color(0xFFFF8A80)
                            )
                            Text(
                                text = stringResource(R.string.settings_clear_data),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFFFFCDD2)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = CardMidnightElevated,
            title = {
                Text(
                    text = stringResource(R.string.settings_clear_confirm_title),
                    color = PrimaryText
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.settings_clear_confirm_body),
                    color = SecondaryText
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showClearDialog = false
                        onClearAllData()
                        Toast.makeText(
                            context,
                            context.getString(R.string.settings_data_cleared),
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828))
                ) {
                    Text(stringResource(R.string.settings_clear_confirm_yes), color = PrimaryText)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text(stringResource(R.string.settings_cancel), color = GlowSoft)
                }
            }
        )
    }

    if (showPinSetupDialog) {
        AlertDialog(
            onDismissRequest = { showPinSetupDialog = false },
            containerColor = CardMidnightElevated,
            title = {
                Text(
                    text = stringResource(R.string.lock_setup_title),
                    color = PrimaryText
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(R.string.lock_setup_subtitle),
                        color = SecondaryText
                    )
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) pinInput = it },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (pinInput.length == 4) {
                            onEnableLockWithPin(pinInput)
                            showPinSetupDialog = false
                        }
                    },
                    enabled = pinInput.length == 4,
                    colors = ButtonDefaults.buttonColors(containerColor = GlowBright)
                ) {
                    Text(stringResource(R.string.lock_save), color = PrimaryText)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPinSetupDialog = false }) {
                    Text(stringResource(R.string.settings_cancel), color = GlowSoft)
                }
            }
        )
    }
}

@Composable
private fun WeeklyBarChart(
    series: List<Pair<String, Int>>,
    goal: Int
) {
    val themeColors = LocalThemeColors.current
    val GlowBright = themeColors.glowBright
    val GlowDeep = themeColors.glowDeep
    val GlowSoft = themeColors.glowSoft
    val SubtleBorder = themeColors.subtleBorder
    val maxVal = remember(series, goal) {
        maxOf(goal, series.maxOfOrNull { it.second } ?: 1, 1)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(StatTileShape)
            .background(CardMidnight)
            .border(1.dp, SubtleBorder, StatTileShape)
            .padding(horizontal = 12.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp)
        ) {
            if (series.isEmpty()) return@Canvas
            val barCount = series.size
            val gap = size.width * 0.04f
            val totalGap = gap * (barCount - 1)
            val barWidth = ((size.width - totalGap) / barCount).coerceAtLeast(8f)
            val goalY = size.height * (1f - (goal.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f))

            // خط الهدف اليومي المتقطع بشكل خفيف
            drawLine(
                color = GlowSoft.copy(alpha = 0.28f),
                start = Offset(0f, goalY),
                end = Offset(size.width, goalY),
                strokeWidth = 2f
            )

            series.forEachIndexed { idx, (_, count) ->
                val x = idx * (barWidth + gap)
                // خلفية العمود
                drawRoundRect(
                    color = TrackDark,
                    topLeft = Offset(x, 0f),
                    size = Size(barWidth, size.height),
                    cornerRadius = CornerRadius(12f, 12f)
                )
                // قيمة العمود
                val fraction = (count.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
                val barHeight = (size.height * fraction).coerceAtLeast(if (count > 0) 10f else 0f)
                if (barHeight > 0f) {
                    val brush = Brush.verticalGradient(
                        colors = if (count >= goal) {
                            listOf(GlowSoft, GlowBright)
                        } else {
                            listOf(GlowBright.copy(alpha = 0.78f), GlowDeep)
                        }
                    )
                    drawRoundRect(
                        brush = brush,
                        topLeft = Offset(x, size.height - barHeight),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            series.forEach { (label, count) ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "$count",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (count >= goal) GlowBright else GlowSoft
                    )
                    Text(
                        text = label.take(3),
                        style = MaterialTheme.typography.labelSmall,
                        color = SecondaryText,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun StatTile(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val themeColors = LocalThemeColors.current
    val GlowSoft = themeColors.glowSoft
    val SubtleBorder = themeColors.subtleBorder
    Row(
        modifier = modifier
            .clip(StatTileShape)
            .background(CardMidnight)
            .border(1.dp, SubtleBorder, StatTileShape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = GlowSoft,
            modifier = Modifier.size(20.dp)
        )
        Column {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = PrimaryText
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = SecondaryText
            )
        }
    }
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    val SubtleBorder = LocalThemeColors.current.subtleBorder
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(SettingsCardShape)
            .background(CardMidnightElevated.copy(alpha = 0.92f))
            .border(1.dp, SubtleBorder, SettingsCardShape)
            .padding(18.dp)
    ) {
        content()
    }
}
