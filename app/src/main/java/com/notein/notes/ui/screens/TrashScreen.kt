package com.notein.notes.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Restore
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.notein.notes.data.model.NoteEntity
import com.notein.notes.ui.components.GlowingCard
import com.notein.notes.ui.components.GlowingDialog
import com.notein.notes.ui.components.GlowingDivider
import com.notein.notes.ui.components.GlowingOutlineButton
import com.notein.notes.ui.components.GlowingPrimaryButton
import com.notein.notes.ui.theme.LocalNoteinTheme
import com.notein.notes.ui.theme.LocalStrings
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TrashScreen(
    deletedNotes: List<NoteEntity>,
    autoCleanupDays: Int,
    onUpdateAutoCleanupDays: (Int) -> Unit,
    onRestoreNote: (NoteEntity) -> Unit,
    onDeletePermanently: (NoteEntity) -> Unit,
    onRestoreAll: () -> Unit,
    onDeleteAll: () -> Unit,
    onBack: () -> Unit
) {
    val theme = LocalNoteinTheme.current
    val strings = LocalStrings.current
    val sdf = remember { SimpleDateFormat("yyyy/MM/dd  HH:mm", Locale.getDefault()) }

    var confirmDeleteAll by remember { mutableStateOf(false) }
    var noteToDelete by remember { mutableStateOf<NoteEntity?>(null) }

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
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = strings.trashScreenTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = theme.accent,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = strings.trashSubtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = theme.textSecondary
                )
            }
        }

        // Auto-cleanup chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = strings.autoCleanupLabel,
                color = theme.textSecondary,
                style = MaterialTheme.typography.labelMedium
            )
            listOf(
                0 to strings.autoCleanupNever,
                7 to strings.days7,
                30 to strings.days30
            ).forEach { (days, label) ->
                val selected = autoCleanupDays == days
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) theme.accent.copy(alpha = 0.16f) else theme.cardBackground)
                        .border(1.dp, if (selected) theme.accent else theme.accent.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                        .clickable { onUpdateAutoCleanupDays(days) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(label, color = if (selected) theme.accent else theme.textSecondary, style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        GlowingDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 1.5.dp)

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(deletedNotes, key = { it.id }) { note ->
                GlowingCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = note.title.ifBlank { strings.newNote },
                                style = MaterialTheme.typography.titleMedium,
                                color = theme.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (note.isLocked) strings.lockedPreviewHidden else note.content.replace("\n", " "),
                                style = MaterialTheme.typography.bodyMedium,
                                color = theme.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = sdf.format(Date(note.deletedAt ?: note.updatedAt)),
                                style = MaterialTheme.typography.labelMedium,
                                color = theme.textSecondary
                            )
                        }
                        IconButton(onClick = { onRestoreNote(note) }) {
                            Icon(Icons.Rounded.Restore, contentDescription = null, tint = theme.accent)
                        }
                        IconButton(onClick = { noteToDelete = note }) {
                            Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = theme.danger)
                        }
                    }
                }
            }
        }

        if (deletedNotes.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlowingPrimaryButton(
                    text = strings.restoreAll,
                    icon = Icons.Rounded.Restore,
                    onClick = onRestoreAll,
                    modifier = Modifier.fillMaxWidth()
                )
                GlowingOutlineButton(
                    text = strings.deleteAll,
                    icon = Icons.Rounded.DeleteForever,
                    borderColor = theme.danger,
                    onClick = { confirmDeleteAll = true },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (confirmDeleteAll) {
        GlowingDialog(onDismiss = { confirmDeleteAll = false }, title = strings.deleteAll) {
            Text(strings.confirmDeleteAll, color = theme.textPrimary)
            Spacer(Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = { confirmDeleteAll = false }) {
                    Text(strings.cancel, color = theme.textSecondary)
                }
                Spacer(Modifier.width(8.dp))
                GlowingPrimaryButton(
                    text = strings.confirm,
                    containerColor = theme.danger,
                    onClick = {
                        confirmDeleteAll = false
                        onDeleteAll()
                    }
                )
            }
        }
    }

    noteToDelete?.let { target ->
        GlowingDialog(onDismiss = { noteToDelete = null }, title = target.title.ifBlank { strings.newNote }) {
            Text(strings.confirmDeleteAll, color = theme.textPrimary)
            Spacer(Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = { noteToDelete = null }) {
                    Text(strings.cancel, color = theme.textSecondary)
                }
                Spacer(Modifier.width(8.dp))
                GlowingPrimaryButton(
                    text = strings.confirm,
                    containerColor = theme.danger,
                    onClick = {
                        onDeletePermanently(target)
                        noteToDelete = null
                    }
                )
            }
        }
    }
}
