package com.notein.notes.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.HeadsetMic
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.notein.notes.config.DeveloperConfig
import com.notein.notes.data.preferences.AppLanguage
import com.notein.notes.ui.components.GlowingCard
import com.notein.notes.ui.components.GlowingDivider
import com.notein.notes.ui.components.NoteinLogo
import com.notein.notes.ui.theme.LocalNoteinTheme
import com.notein.notes.ui.theme.LocalStrings

@Composable
fun AboutScreen(
    language: AppLanguage,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    val theme = LocalNoteinTheme.current
    val strings = LocalStrings.current
    val context = LocalContext.current

    fun openUrlOrNotice(url: String) {
        if (url.isBlank()) {
            onShowMessage(strings.linkNotConfigured)
            return
        }
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }.onFailure {
            onShowMessage(strings.linkNotConfigured)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, null, tint = theme.accent)
            }
            Text(
                text = strings.aboutApp,
                style = MaterialTheme.typography.titleLarge,
                color = theme.accent,
                fontWeight = FontWeight.Bold
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(Modifier.height(6.dp))
            NoteinLogo(size = 86.dp)
            Text(
                text = "${DeveloperConfig.APP_NAME_AR} - ${DeveloperConfig.APP_NAME_EN}",
                style = MaterialTheme.typography.headlineMedium,
                color = theme.accent,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${strings.versionLabel}: ${DeveloperConfig.VERSION_NAME}",
                style = MaterialTheme.typography.bodyMedium,
                color = theme.textSecondary
            )
            Text(
                text = if (language == AppLanguage.AR) DeveloperConfig.DEVELOPER_NAME_AR else DeveloperConfig.DEVELOPER_NAME_EN,
                style = MaterialTheme.typography.titleMedium,
                color = theme.textPrimary
            )
            Text(
                text = strings.tagline,
                style = MaterialTheme.typography.bodyMedium,
                color = theme.textSecondary,
                textAlign = TextAlign.Center
            )

            GlowingDivider(thickness = 2.dp)

            AboutLinkCard(
                icon = Icons.Rounded.Language,
                label = strings.developerWebsite,
                onClick = { openUrlOrNotice(DeveloperConfig.DEVELOPER_WEBSITE_URL) }
            )
            AboutLinkCard(
                icon = Icons.Rounded.Person,
                label = strings.developerPage,
                onClick = { openUrlOrNotice(DeveloperConfig.DEVELOPER_PAGE_URL) }
            )
            AboutLinkCard(
                icon = Icons.Rounded.HeadsetMic,
                label = strings.support,
                onClick = { openUrlOrNotice(DeveloperConfig.SUPPORT_CONTACT) }
            )
            AboutLinkCard(
                icon = Icons.Rounded.Policy,
                label = strings.privacyPolicy,
                onClick = { openUrlOrNotice(DeveloperConfig.PRIVACY_POLICY_URL) }
            )
            AboutLinkCard(
                icon = Icons.Rounded.Share,
                label = strings.shareApp,
                onClick = {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(
                            Intent.EXTRA_TEXT,
                            listOf(
                                "${DeveloperConfig.APP_NAME_AR} - ${DeveloperConfig.APP_NAME_EN}",
                                DeveloperConfig.PLAY_STORE_URL
                            ).filter { it.isNotBlank() }.joinToString("\n")
                        )
                    }
                    context.startActivity(Intent.createChooser(shareIntent, strings.shareApp))
                }
            )

            Spacer(Modifier.height(16.dp))
            Text(
                text = "© 2026 ${DeveloperConfig.APP_NAME_EN}",
                style = MaterialTheme.typography.labelMedium,
                color = theme.textSecondary
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun AboutLinkCard(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    val theme = LocalNoteinTheme.current
    GlowingCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.titleMedium, color = theme.textPrimary)
            Icon(icon, contentDescription = null, tint = theme.accent)
        }
    }
}
