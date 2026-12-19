package com.notein.notes.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.notein.notes.ui.theme.LocalNoteinTheme
import com.notein.notes.ui.theme.LocalStrings
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NoteCard(
    note: NoteEntity,
    showPreview: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onEdit: () -> Unit,
    onToggleLock: () -> Unit,
    onToggleImportant: () -> Unit,
    onToggleArchive: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalNoteinTheme.current
    val strings = LocalStrings.current
    var menuExpanded by remember { mutableStateOf(false) }

    val dateFormatter = remember { SimpleDateFormat("yyyy/MM/dd", Locale.getDefault()) }
    val timeFormatter = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val dateStr = remember(note.updatedAt) { dateFormatter.format(Date(note.updatedAt)) }
    val timeStr = remember(note.updatedAt) { timeFormatter.format(Date(note.updatedAt)) }

    GlowingCard(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (note.isLocked) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = theme.accent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = note.title.ifBlank { strings.newNote },
                        style = MaterialTheme.typography.titleMedium,
                        color = theme.textPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }

                if (showPreview) {
                    Spacer(Modifier.height(5.dp))
                    val previewText = if (note.isLocked) {
                        strings.lockedPreviewHidden
                    } else {
                        note.content.replace("\n", " ").trim().ifBlank { "..." }
                    }
                    Text(
                        text = previewText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (note.isLocked) theme.accent.copy(alpha = 0.85f) else theme.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(theme.accent.copy(alpha = 0.14f))
                            .border(0.8.dp, theme.accent.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = note.category,
                            style = MaterialTheme.typography.labelMedium,
                            color = theme.accent
                        )
                    }

                    Text(
                        text = "$dateStr  $timeStr",
                        style = MaterialTheme.typography.labelMedium,
                        color = theme.textSecondary
                    )
                }
            }

            Spacer(Modifier.width(8.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = if (note.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                        contentDescription = null,
                        tint = if (note.isFavorite) theme.accent else theme.textSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Box {
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = null,
                            tint = theme.textSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        modifier = Modifier.background(theme.cardBackground)
                    ) {
                        DropdownMenuItem(
                            text = { Text(strings.actionEdit, color = theme.textPrimary) },
                            onClick = { menuExpanded = false; onEdit() }
                        )
                        DropdownMenuItem(
                            text = { Text(strings.actionShare, color = theme.textPrimary) },
                            onClick = { menuExpanded = false; onShare() }
                        )
                        DropdownMenuItem(
                            text = {
                                Text(
                                    if (note.isLocked) strings.actionUnlock else strings.actionLock,
                                    color = theme.textPrimary
                                )
                            },
                            onClick = { menuExpanded = false; onToggleLock() }
                        )
                        DropdownMenuItem(
                            text = {
                                Text(
                                    if (note.isImportant) strings.actionUnmarkImportant else strings.actionMarkImportant,
                                    color = theme.textPrimary
                                )
                            },
                            onClick = { menuExpanded = false; onToggleImportant() }
                        )
                        DropdownMenuItem(
                            text = {
                                Text(
                                    if (note.isArchived) strings.actionUnarchive else strings.actionArchive,
                                    color = theme.textPrimary
                                )
                            },
                            onClick = { menuExpanded = false; onToggleArchive() }
                        )
                        DropdownMenuItem(
                            text = { Text(strings.actionDelete, color = theme.danger) },
                            onClick = { menuExpanded = false; onDelete() }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Card wrapper with a subtle native entrance animation (fade + rise).
 */
@Composable
fun AnimatedNoteCard(
    note: NoteEntity,
    showPreview: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onEdit: () -> Unit,
    onToggleLock: () -> Unit,
    onToggleImportant: () -> Unit,
    onToggleArchive: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var visible by remember(note.id) { mutableStateOf(false) }
    LaunchedEffect(note.id) { visible = true }
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(280)) + slideInVertically(tween(280)) { it / 6 },
        modifier = modifier
    ) {
        NoteCard(
            note = note,
            showPreview = showPreview,
            onClick = onClick,
            onToggleFavorite = onToggleFavorite,
            onEdit = onEdit,
            onToggleLock = onToggleLock,
            onToggleImportant = onToggleImportant,
            onToggleArchive = onToggleArchive,
            onShare = onShare,
            onDelete = onDelete
        )
    }
}
