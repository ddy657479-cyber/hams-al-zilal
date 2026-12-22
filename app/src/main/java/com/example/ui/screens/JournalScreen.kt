// شاشة مذكرات الظل (مشفّرة محلياً + إضافة/تعديل/حذف + قفل PIN/بصمة) — همس الظلال
package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.JournalEntry
import com.example.ui.components.BreathingGlowText
import com.example.ui.components.CosmicBackdrop
import com.example.ui.theme.CardMidnight
import com.example.ui.theme.CardMidnightElevated
import com.example.ui.theme.GlowBright
import com.example.ui.theme.GlowDeep
import com.example.ui.theme.GlowSoft
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.ReflectionViolet
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.SubtleGlass

private val JournalCardShape = RoundedCornerShape(22.dp)
private val JournalCardBrush = Brush.verticalGradient(
    colors = listOf(CardMidnightElevated, CardMidnight)
)

@Composable
fun JournalScreen(
    entries: List<JournalEntry>,
    fontScale: Float,
    lockRequired: Boolean,
    biometricEnabled: Boolean,
    onVerifyPin: (String) -> Boolean,
    onBiometricSuccess: () -> Unit,
    onSaveEntry: (id: String?, title: String, body: String) -> Unit,
    onDeleteEntry: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    // بوابة القفل (PIN / بصمة) عند تفعيل قفل الخصوصية في الإعدادات
    if (lockRequired) {
        LockScreen(
            biometricEnabled = biometricEnabled,
            onVerifyPin = onVerifyPin,
            onBiometricSuccess = onBiometricSuccess,
            modifier = modifier
        )
        return
    }

    val listState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    var showEditor by remember { mutableStateOf(false) }
    var editingEntry by remember { mutableStateOf<JournalEntry?>(null) }
    var titleInput by remember { mutableStateOf("") }
    var bodyInput by remember { mutableStateOf("") }
    var pendingDelete by remember { mutableStateOf<JournalEntry?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        CosmicBackdrop(showHeroMist = false)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
                .padding(top = statusTop + 6.dp, bottom = navBottom + 10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("journal_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back_button),
                            tint = PrimaryText
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        BreathingGlowText(
                            text = stringResource(R.string.journal_title),
                            style = MaterialTheme.typography.headlineMedium,
                            glowColor = GlowBright,
                            textColor = PrimaryText,
                            textAlign = TextAlign.Start
                        )
                        Text(
                            text = stringResource(R.string.journal_subtitle),
                            style = MaterialTheme.typography.labelSmall,
                            color = SecondaryText
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(GlowDeep.copy(alpha = 0.30f))
                        .border(1.dp, SubtleBorder, RoundedCornerShape(12.dp))
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = GlowSoft,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = stringResource(R.string.journal_encrypted_badge),
                        style = MaterialTheme.typography.labelSmall,
                        color = GlowSoft
                    )
                }
            }

            if (entries.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(70.dp)
                                .clip(CircleShape)
                                .background(GlowDeep.copy(alpha = 0.25f))
                                .border(1.dp, GlowSoft.copy(alpha = 0.4f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EditNote,
                                contentDescription = null,
                                tint = GlowSoft,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                        Text(
                            text = stringResource(R.string.journal_empty_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = PrimaryText,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = stringResource(R.string.journal_empty_body),
                            style = MaterialTheme.typography.bodySmall,
                            color = SecondaryText,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .testTag("journal_lazy_list"),
                    contentPadding = PaddingValues(
                        start = 18.dp,
                        end = 18.dp,
                        top = 10.dp,
                        bottom = 86.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = entries,
                        key = { it.id }
                    ) { entry ->
                        JournalEntryCard(
                            entry = entry,
                            fontScale = fontScale,
                            onEdit = {
                                editingEntry = entry
                                titleInput = entry.title
                                bodyInput = entry.body
                                showEditor = true
                            },
                            onDelete = { pendingDelete = entry }
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = {
                editingEntry = null
                titleInput = ""
                bodyInput = ""
                showEditor = true
            },
            containerColor = GlowBright,
            contentColor = PrimaryText,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 22.dp, bottom = navBottom + 24.dp)
                .testTag("journal_add_fab")
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = stringResource(R.string.journal_new_entry)
            )
        }
    }

    if (showEditor) {
        AlertDialog(
            onDismissRequest = { showEditor = false },
            containerColor = CardMidnightElevated,
            title = {
                Text(
                    text = stringResource(
                        if (editingEntry == null) R.string.journal_new_entry
                        else R.string.journal_edit_entry
                    ),
                    color = PrimaryText
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = titleInput,
                        onValueChange = { titleInput = it },
                        singleLine = true,
                        placeholder = {
                            Text(
                                text = stringResource(R.string.journal_title_hint),
                                color = SecondaryText
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = PrimaryText,
                            unfocusedTextColor = PrimaryText,
                            focusedBorderColor = GlowBright,
                            unfocusedBorderColor = SubtleBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("journal_title_input")
                    )
                    OutlinedTextField(
                        value = bodyInput,
                        onValueChange = { bodyInput = it },
                        minLines = 5,
                        maxLines = 9,
                        placeholder = {
                            Text(
                                text = stringResource(R.string.journal_body_hint),
                                color = SecondaryText
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = PrimaryText,
                            unfocusedTextColor = PrimaryText,
                            focusedBorderColor = GlowBright,
                            unfocusedBorderColor = SubtleBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("journal_body_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (bodyInput.isNotBlank()) {
                            onSaveEntry(editingEntry?.id, titleInput, bodyInput)
                            showEditor = false
                        }
                    },
                    enabled = bodyInput.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = GlowBright)
                ) {
                    Text(stringResource(R.string.journal_save), color = PrimaryText)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditor = false }) {
                    Text(stringResource(R.string.settings_cancel), color = GlowSoft)
                }
            }
        )
    }

    val entryToDelete = pendingDelete
    if (entryToDelete != null) {
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = CardMidnightElevated,
            title = {
                Text(stringResource(R.string.journal_delete_confirm_title), color = PrimaryText)
            },
            text = {
                Text(stringResource(R.string.journal_delete_confirm_body), color = SecondaryText)
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteEntry(entryToDelete.id)
                        pendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828))
                ) {
                    Text(stringResource(R.string.journal_delete), color = PrimaryText)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text(stringResource(R.string.settings_cancel), color = GlowSoft)
                }
            }
        )
    }
}

@Composable
private fun JournalEntryCard(
    entry: JournalEntry,
    fontScale: Float,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(JournalCardShape)
            .background(JournalCardBrush)
            .border(1.dp, SubtleBorder, JournalCardShape)
            .clickable(onClick = onEdit)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = entry.dateLabel,
                style = MaterialTheme.typography.labelSmall,
                color = GlowSoft
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(SubtleGlass)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = stringResource(R.string.cd_edit_journal),
                        tint = GlowSoft,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(SubtleGlass)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_delete_journal),
                        tint = Color(0xFFFF8A80),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        if (entry.title.isNotBlank()) {
            Text(
                text = entry.title,
                style = MaterialTheme.typography.titleMedium,
                color = PrimaryText
            )
        }

        Text(
            text = entry.body,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = (15f * fontScale).sp,
                lineHeight = (24f * fontScale).sp
            ),
            color = ReflectionViolet.copy(alpha = 0.92f)
        )
    }
}
