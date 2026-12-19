package com.notein.notes.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.notein.notes.data.backup.BackupInspection
import com.notein.notes.data.backup.NoteinBackupPackage
import com.notein.notes.data.backup.RestoreMode
import com.notein.notes.data.preferences.AppSettings
import com.notein.notes.ui.components.GlowingCard
import com.notein.notes.ui.components.GlowingDialog
import com.notein.notes.ui.components.GlowingOutlineButton
import com.notein.notes.ui.components.GlowingPrimaryButton
import com.notein.notes.ui.theme.LocalNoteinTheme
import com.notein.notes.ui.theme.LocalStrings
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun BackupScreen(
    settings: AppSettings,
    onCreateBackup: (Uri, Boolean, (Result<BackupInspection>) -> Unit) -> Unit,
    onInspectBackup: (Uri, (Result<BackupInspection>) -> Unit) -> Unit,
    onRestoreBackup: (NoteinBackupPackage, RestoreMode, (Result<Int>) -> Unit) -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    val theme = LocalNoteinTheme.current
    val strings = LocalStrings.current
    val sdf = remember { SimpleDateFormat("yyyy/MM/dd - HH:mm", Locale.getDefault()) }
    val dateSdf = remember { SimpleDateFormat("yyyy/MM/dd", Locale.getDefault()) }
    val timeSdf = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }

    var showSuccessAnim by remember { mutableStateOf(settings.lastBackupTimestamp > 0L) }
    var pendingFormatDialog by remember { mutableStateOf(false) }
    var pendingZip by remember { mutableStateOf(false) }
    var inspectedBackup by remember { mutableStateOf<BackupInspection?>(null) }

    val iconScale by animateFloatAsState(
        targetValue = if (showSuccessAnim) 1.08f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "cloudScale"
    )

    val createLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        if (uri != null) {
            onCreateBackup(uri, pendingZip) { result ->
                result.onSuccess {
                    showSuccessAnim = true
                    onShowMessage(strings.backupSuccessMsg)
                }.onFailure { err ->
                    onShowMessage(err.localizedMessage ?: "Backup failed")
                }
            }
        }
    }

    val openLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onInspectBackup(uri) { result ->
                result.onSuccess { inspection ->
                    inspectedBackup = inspection
                }.onFailure { err ->
                    onShowMessage(err.localizedMessage ?: "Invalid backup file")
                }
            }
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
                text = strings.backupScreenTitle,
                style = MaterialTheme.typography.titleLarge,
                color = theme.accent,
                fontWeight = FontWeight.Bold
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .size(120.dp)
                    .scale(iconScale)
                    .drawBehind {
                        drawCircle(
                            color = theme.accent.copy(alpha = 0.25f * theme.glowIntensity),
                            radius = size.minDimension * 0.6f
                        )
                    }
                    .background(theme.cardBackground, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.CloudDone,
                    contentDescription = null,
                    tint = theme.accent,
                    modifier = Modifier.size(64.dp)
                )
            }

            Text(
                text = if (settings.lastBackupTimestamp > 0L) strings.backupSuccessMsg else strings.backupScreenTitle,
                style = MaterialTheme.typography.titleMedium,
                color = theme.textPrimary,
                textAlign = TextAlign.Center
            )

            GlowingCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
                val lastDate = if (settings.lastBackupTimestamp > 0L) {
                    dateSdf.format(Date(settings.lastBackupTimestamp))
                } else "—"
                val lastTime = if (settings.lastBackupTimestamp > 0L) {
                    timeSdf.format(Date(settings.lastBackupTimestamp))
                } else "—"
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(strings.lastBackupLabel, color = theme.textSecondary)
                    Text(if (settings.lastBackupTimestamp > 0L) strings.backupSuccessMsg else "—", color = theme.textPrimary, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(strings.lastBackupDate, color = theme.textSecondary)
                    Text(lastDate, color = theme.textPrimary, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(strings.lastBackupTime, color = theme.textSecondary)
                    Text(lastTime, color = theme.textPrimary, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(strings.notesCountLabel, color = theme.textSecondary)
                    Text("${settings.lastBackupNoteCount}", color = theme.accent, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(strings.fileSizeLabel, color = theme.textSecondary)
                    Text(formatBackupSize(settings.lastBackupSizeBytes), color = theme.textPrimary)
                }
            }

            GlowingPrimaryButton(
                text = strings.createBackupBtn,
                icon = Icons.Rounded.CloudUpload,
                onClick = { pendingFormatDialog = true },
                modifier = Modifier.fillMaxWidth()
            )

            GlowingOutlineButton(
                text = strings.restoreBackupBtn,
                icon = Icons.Rounded.History,
                onClick = {
                    openLauncher.launch(arrayOf("application/json", "application/zip", "application/octet-stream", "*/*"))
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (pendingFormatDialog) {
        GlowingDialog(onDismiss = { pendingFormatDialog = false }, title = strings.createBackupBtn) {
            GlowingPrimaryButton(
                text = "JSON (.json)",
                onClick = {
                    pendingFormatDialog = false
                    pendingZip = false
                    createLauncher.launch("notein_backup_${System.currentTimeMillis()}.json")
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            GlowingOutlineButton(
                text = "ZIP Archive (.zip)",
                onClick = {
                    pendingFormatDialog = false
                    pendingZip = true
                    createLauncher.launch("notein_backup_${System.currentTimeMillis()}.zip")
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    inspectedBackup?.let { info ->
        GlowingDialog(onDismiss = { inspectedBackup = null }, title = strings.restoreBackupBtn) {
            Text("${strings.notesCountLabel}: ${info.noteCount}", color = theme.textPrimary)
            Spacer(Modifier.height(4.dp))
            Text("${strings.tasksTitle}: ${info.taskCount}", color = theme.textPrimary)
            Spacer(Modifier.height(4.dp))
            Text("${strings.lastBackupLabel}: ${sdf.format(Date(info.createdAt))}", color = theme.textSecondary)
            Spacer(Modifier.height(4.dp))
            Text("${strings.fileSizeLabel}: ${formatBackupSize(info.sizeBytes)}", color = theme.textSecondary)
            Spacer(Modifier.height(16.dp))
            GlowingPrimaryButton(
                text = strings.restoreMerge,
                onClick = {
                    val pkg = info.backupPackage
                    inspectedBackup = null
                    onRestoreBackup(pkg, RestoreMode.MERGE) { res ->
                        res.onSuccess { count ->
                            onShowMessage(String.format(strings.restoredMergeCount, count))
                        }.onFailure { err -> onShowMessage(err.localizedMessage ?: "Restore error") }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            GlowingOutlineButton(
                text = strings.restoreReplace,
                borderColor = theme.danger,
                onClick = {
                    val pkg = info.backupPackage
                    inspectedBackup = null
                    onRestoreBackup(pkg, RestoreMode.REPLACE) { res ->
                        res.onSuccess { count ->
                            onShowMessage(String.format(strings.restoredReplaceCount, count))
                        }.onFailure { err -> onShowMessage(err.localizedMessage ?: "Restore error") }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = { inspectedBackup = null }, modifier = Modifier.align(Alignment.End)) {
                Text(strings.cancel, color = theme.textSecondary)
            }
        }
    }
}

private fun formatBackupSize(bytes: Long): String {
    if (bytes <= 0L) return "—"
    val kb = bytes / 1024.0
    return if (kb >= 1024.0) {
        String.format(Locale.US, "%.2f MB", kb / 1024.0)
    } else {
        String.format(Locale.US, "%.1f KB", kb)
    }
}
