package com.example.ui.screens

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.example.R
import com.example.ui.components.BreathingGlowText
import com.example.ui.components.CosmicBackdrop
import com.example.ui.theme.CardMidnightElevated
import com.example.ui.theme.GlowBright
import com.example.ui.theme.GlowDeep
import com.example.ui.theme.GlowSoft
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SubtleBorder

@Composable
fun LockScreen(
    biometricEnabled: Boolean,
    onVerifyPin: (String) -> Boolean,
    onBiometricSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var entered by remember { mutableStateOf("") }
    var hasError by remember { mutableStateOf(false) }

    val canUseBiometric = remember(context, biometricEnabled) {
        biometricEnabled &&
            context is FragmentActivity &&
            BiometricManager.from(context).canAuthenticate(
                BiometricManager.Authenticators.BIOMETRIC_STRONG
            ) == BiometricManager.BIOMETRIC_SUCCESS
    }

    fun launchBiometric() {
        val activity = context as? FragmentActivity ?: return
        val executor = ContextCompat.getMainExecutor(context)
        val prompt = BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    onBiometricSuccess()
                }
            }
        )
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle(context.getString(R.string.lock_biometric_prompt_title))
            .setSubtitle(context.getString(R.string.lock_biometric_prompt_subtitle))
            .setNegativeButtonText(context.getString(R.string.lock_biometric_cancel))
            .build()
        prompt.authenticate(info)
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CosmicBackdrop(showHeroMist = false)

        Column(
            modifier = Modifier
                .widthIn(max = 360.dp)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(GlowDeep.copy(alpha = 0.35f))
                    .border(1.2.dp, GlowBright.copy(alpha = 0.6f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Lock, contentDescription = null, tint = GlowSoft, modifier = Modifier.size(28.dp))
            }

            Spacer(modifier = Modifier.height(14.dp))

            BreathingGlowText(
                text = stringResource(R.string.lock_title),
                style = MaterialTheme.typography.headlineMedium,
                glowColor = GlowBright,
                textColor = PrimaryText,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (hasError) stringResource(R.string.lock_wrong_pin) else stringResource(R.string.lock_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = if (hasError) Color(0xFFFF8A80) else SecondaryText,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(22.dp))

            // 4 PIN dots
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                repeat(4) { i ->
                    val filled = i < entered.length
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(if (filled) GlowBright else Color.Transparent)
                            .border(1.5.dp, if (hasError) Color(0xFFFF8A80) else GlowSoft, CircleShape)
                    )
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("bio", "0", "del")
            )

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                rows.forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        row.forEach { key ->
                            when (key) {
                                "bio" -> {
                                    if (canUseBiometric) {
                                        KeypadButton(onClick = ::launchBiometric) {
                                            Icon(
                                                Icons.Rounded.Fingerprint,
                                                contentDescription = stringResource(R.string.lock_use_biometric),
                                                tint = GlowSoft,
                                                modifier = Modifier.size(28.dp)
                                            )
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.size(64.dp))
                                    }
                                }

                                "del" -> {
                                    KeypadButton(
                                        onClick = {
                                            if (entered.isNotEmpty()) {
                                                entered = entered.dropLast(1)
                                                hasError = false
                                            }
                                        }
                                    ) {
                                        Icon(
                                            Icons.AutoMirrored.Rounded.Backspace,
                                            contentDescription = null,
                                            tint = PrimaryText,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }

                                else -> {
                                    KeypadButton(
                                        onClick = {
                                            if (entered.length < 4) {
                                                hasError = false
                                                val next = entered + key
                                                entered = next
                                                if (next.length == 4) {
                                                    if (!onVerifyPin(next)) {
                                                        hasError = true
                                                        entered = ""
                                                    }
                                                }
                                            }
                                        }
                                    ) {
                                        Text(
                                            text = key,
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = PrimaryText
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KeypadButton(
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .size(64.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(CardMidnightElevated.copy(alpha = 0.88f))
            .border(1.dp, SubtleBorder, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}
