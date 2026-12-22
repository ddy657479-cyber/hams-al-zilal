package com.example.ui.screens

import android.Manifest
import android.app.TimePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.model.AppFont
import com.example.data.model.DeveloperContact
import com.example.ui.components.BreathingGlowText
import com.example.ui.components.CosmicBackdrop
import com.example.ui.theme.CardMidnight
import com.example.ui.theme.CardMidnightElevated
import com.example.ui.theme.GlowBright
import com.example.ui.theme.GlowDeep
import com.example.ui.theme.GlowSoft
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.SubtleGlass
import java.util.Locale

@Composable
fun SettingsScreen(
    selectedFont: AppFont,
    fontScale: Float,
    notificationsEnabled: Boolean,
    notificationHour: Int,
    notificationMinute: Int,
    lockEnabled: Boolean,
    biometricEnabled: Boolean,
    onSelectFont: (AppFont) -> Unit,
    onAdjustFontScale: (Float) -> Unit,
    onSetNotificationEnabled: (Boolean) -> Unit,
    onSetNotificationTime: (Int, Int) -> Unit,
    onEnableLockWithPin: (String) -> Unit,
    onDisableLock: () -> Unit,
    onSetBiometricEnabled: (Boolean) -> Unit,
    onClearAllData: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val scrollState = rememberScrollState()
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

    fun openExternalUrl(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, context.getString(R.string.contact_open_error), Toast.LENGTH_SHORT).show()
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
            // Top bar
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
                    textAlign = TextAlign.Start,
                    maxBlurPx = 24f
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Developer Contact Section (immutable constants in code)
                SettingsCard {
                    Text(
                        text = stringResource(R.string.settings_contact_header),
                        style = MaterialTheme.typography.titleMedium,
                        color = GlowSoft
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.settings_contact_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = SecondaryText
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ContactActionChip(
                            label = stringResource(R.string.contact_instagram),
                            icon = Icons.Rounded.PhotoCamera,
                            onClick = { openExternalUrl(DeveloperContact.INSTAGRAM_URL) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("contact_instagram_button")
                        )
                        ContactActionChip(
                            label = stringResource(R.string.contact_whatsapp),
                            icon = Icons.Rounded.Chat,
                            onClick = { openExternalUrl(DeveloperContact.WHATSAPP_URL) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("contact_whatsapp_button")
                        )
                        ContactActionChip(
                            label = stringResource(R.string.contact_other),
                            icon = Icons.Rounded.Link,
                            onClick = { openExternalUrl(DeveloperContact.OTHER_CONTACT_URL) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("contact_other_button")
                        )
                    }
                }

                // 2. Font & Text Size Section
                SettingsCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.TextFields, contentDescription = null, tint = GlowSoft, modifier = Modifier.size(20.dp))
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
                                    .border(1.dp, if (selected) GlowBright else SubtleBorder, RoundedCornerShape(14.dp))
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
                            Icon(Icons.Rounded.Remove, contentDescription = stringResource(R.string.cd_font_decrease), tint = PrimaryText)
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
                            Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.cd_font_increase), tint = PrimaryText)
                        }
                    }
                }

                // 3. Daily Advice Notification Section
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
                            Icon(Icons.Rounded.Notifications, contentDescription = null, tint = GlowSoft, modifier = Modifier.size(20.dp))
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
                            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = GlowSoft, modifier = Modifier.size(18.dp))
                            Text(
                                text = stringResource(R.string.settings_notification_time, formattedTime),
                                style = MaterialTheme.typography.labelLarge,
                                color = PrimaryText
                            )
                        }
                    }
                }

                // 4. Privacy Lock Section (Optional PIN / Biometric)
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
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = GlowSoft, modifier = Modifier.size(20.dp))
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
                                    Icon(Icons.Rounded.Fingerprint, contentDescription = null, tint = GlowSoft, modifier = Modifier.size(20.dp))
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
                        TextButton(onClick = {
                            pinInput = ""
                            showPinSetupDialog = true
                        }) {
                            Text(stringResource(R.string.settings_change_pin), color = GlowSoft)
                        }
                    }
                }

                // 5. Clear My Data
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
                        Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = Color(0xFFFF8A80))
                        Text(
                            text = stringResource(R.string.settings_clear_data),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFFFCDD2)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = CardMidnightElevated,
            title = { Text(stringResource(R.string.settings_clear_confirm_title), color = PrimaryText) },
            text = { Text(stringResource(R.string.settings_clear_confirm_body), color = SecondaryText) },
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
            title = { Text(stringResource(R.string.lock_setup_title), color = PrimaryText) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(stringResource(R.string.lock_setup_subtitle), color = SecondaryText)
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
private fun SettingsCard(content: @Composable () -> Unit) {
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(CardMidnightElevated.copy(alpha = 0.9f))
            .border(1.dp, SubtleBorder, shape)
            .padding(18.dp)
    ) {
        content()
    }
}

@Composable
private fun ContactActionChip(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .heightIn(min = 64.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(GlowDeep.copy(alpha = 0.25f))
            .border(1.dp, GlowBright.copy(alpha = 0.42f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = label, tint = GlowSoft, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = PrimaryText,
            maxLines = 1
        )
    }
}
