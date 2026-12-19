package com.notein.notes.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.LibraryAdd
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.notein.notes.data.model.NoteEntity
import com.notein.notes.ui.components.GlowingCard
import com.notein.notes.ui.components.GlowingDialog
import com.notein.notes.ui.components.GlowingDivider
import com.notein.notes.ui.theme.LocalNoteinTheme
import com.notein.notes.ui.theme.LocalStrings
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NoteViewScreen(
    note: NoteEntity,
    decryptedContent: String,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onShare: () -> Unit,
    onCopy: () -> Unit,
    onExport: () -> Unit,
    onToggleLock: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleImportant: () -> Unit,
    onToggleArchive: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit
) {
    val theme = LocalNoteinTheme.current
    val strings = LocalStrings.current
    var showActionMenu by remember { mutableStateOf(false) }

    val sdf = remember { SimpleDateFormat("yyyy/MM/dd  HH:mm", Locale.getDefault()) }
    val wordCount = remember(decryptedContent) {
        if (decryptedContent.isBlank()) 0
        else decryptedContent.trim().split(Regex("\\s+")).size
    }
    val charCount = remember(decryptedContent) { decryptedContent.length }
    val readingMinutes = if (wordCount == 0) 0 else maxOf(1, kotlin.math.ceil(wordCount / 200.0).toInt())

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
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, tint = theme.accent)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Rounded.Edit, contentDescription = strings.actionEdit, tint = theme.accent)
                }
                IconButton(onClick = { showActionMenu = true }) {
                    Icon(Icons.Rounded.MoreVert, contentDescription = null, tint = theme.accent)
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            GlowingCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(20.dp)
            ) {
                Text(
                    text = note.title.ifBlank { strings.newNote },
                    style = MaterialTheme.typography.headlineMedium,
                    color = theme.accent,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(10.dp))
                GlowingDivider(thickness = 3.dp)
                Spacer(Modifier.height(14.dp))
                Text(
                    text = decryptedContent,
                    style = MaterialTheme.typography.bodyLarge,
                    color = theme.textPrimary
                )
                Spacer(Modifier.height(20.dp))
                GlowingDivider(thickness = 1.dp)
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "${strings.createdAtLabel}: ${sdf.format(Date(note.createdAt))}",
                    style = MaterialTheme.typography.labelMedium,
                    color = theme.textSecondary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${strings.updatedAtLabel}: ${sdf.format(Date(note.updatedAt))}",
                    style = MaterialTheme.typography.labelMedium,
                    color = theme.textSecondary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${strings.wordCountLabel}: $wordCount  •  ${strings.charCountLabel}: $charCount  •  ${strings.readingTimeLabel}: ${String.format(strings.readingTimeMinutes, readingMinutes)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = theme.textSecondary
                )
            }

            Spacer(Modifier.height(18.dp))

            // Quick Action Panel matching reference image
            GlowingCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(12.dp)
            ) {
                ActionPanelRow(
                    icon = Icons.Rounded.Edit,
                    label = strings.actionEdit,
                    accent = theme.accent,
                    onClick = onEdit
                )
                ActionPanelRow(
                    icon = Icons.Rounded.Share,
                    label = strings.actionShare,
                    accent = theme.accent,
                    onClick = onShare
                )
                ActionPanelRow(
                    icon = if (note.isLocked) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                    label = if (note.isLocked) strings.actionUnlock else strings.actionLock,
                    accent = theme.accent,
                    onClick = onToggleLock
                )
                ActionPanelRow(
                    icon = if (note.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                    label = if (note.isFavorite) strings.actionRemoveFavorite else strings.actionAddFavorite,
                    accent = theme.accent,
                    onClick = onToggleFavorite
                )
                ActionPanelRow(
                    icon = if (note.isImportant) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    label = if (note.isImportant) strings.actionUnmarkImportant else strings.actionMarkImportant,
                    accent = theme.accent,
                    onClick = onToggleImportant
                )
                ActionPanelRow(
                    icon = Icons.Rounded.Archive,
                    label = if (note.isArchived) strings.actionUnarchive else strings.actionArchive,
                    accent = theme.accent,
                    onClick = onToggleArchive
                )
                ActionPanelRow(
                    icon = Icons.Rounded.LibraryAdd,
                    label = strings.actionDuplicate,
                    accent = theme.accent,
                    onClick = onDuplicate
                )
                ActionPanelRow(
                    icon = Icons.Rounded.Delete,
                    label = strings.actionDelete,
                    accent = theme.danger,
                    isDanger = true,
                    onClick = onDelete
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    if (showActionMenu) {
        GlowingDialog(
            onDismiss = { showActionMenu = false },
            title = note.title.ifBlank { strings.newNote }
        ) {
            ActionPanelRow(
                icon = Icons.Rounded.ContentCopy,
                label = strings.actionCopy,
                accent = theme.accent,
                onClick = { showActionMenu = false; onCopy() }
            )
            ActionPanelRow(
                icon = Icons.Rounded.LibraryAdd,
                label = strings.actionDuplicate,
                accent = theme.accent,
                onClick = { showActionMenu = false; onDuplicate() }
            )
            ActionPanelRow(
                icon = Icons.Rounded.FileUpload,
                label = strings.actionExport,
                accent = theme.accent,
                onClick = { showActionMenu = false; onExport() }
            )
            ActionPanelRow(
                icon = if (note.isImportant) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                label = if (note.isImportant) strings.actionUnmarkImportant else strings.actionMarkImportant,
                accent = theme.accent,
                onClick = { showActionMenu = false; onToggleImportant() }
            )
            ActionPanelRow(
                icon = Icons.Rounded.Share,
                label = strings.actionShare,
                accent = theme.accent,
                onClick = { showActionMenu = false; onShare() }
            )
            ActionPanelRow(
                icon = Icons.Rounded.Delete,
                label = strings.actionDelete,
                accent = theme.danger,
                isDanger = true,
                onClick = { showActionMenu = false; onDelete() }
            )
        }
    }
}

@Composable
private fun ActionPanelRow(
    icon: ImageVector,
    label: String,
    accent: Color,
    isDanger: Boolean = false,
    onClick: () -> Unit
) {
    val theme = LocalNoteinTheme.current
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(shape)
            .background(if (isDanger) theme.danger.copy(alpha = 0.12f) else theme.cardBackgroundAlt)
            .border(
                width = 1.dp,
                color = if (isDanger) theme.danger.copy(alpha = 0.65f) else accent.copy(alpha = 0.45f),
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = if (isDanger) theme.danger else theme.textPrimary
            )
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
