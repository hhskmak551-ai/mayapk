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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.notein.notes.data.model.NoteEntity
import com.notein.notes.data.model.TaskEntity
import com.notein.notes.security.CryptoManager
import com.notein.notes.ui.components.GlowingCard
import com.notein.notes.ui.components.NoteCard
import com.notein.notes.ui.theme.LocalNoteinTheme
import com.notein.notes.ui.theme.LocalStrings

enum class SearchFilter { ALL, NOTES, TASKS }

@Composable
fun SearchScreen(
    notes: List<NoteEntity>,
    tasks: List<TaskEntity>,
    unlockedNoteIds: Set<Long>,
    showNotePreview: Boolean,
    onBack: () -> Unit,
    onNoteClick: (NoteEntity) -> Unit,
    onEditNote: (NoteEntity) -> Unit,
    onToggleFavorite: (NoteEntity) -> Unit,
    onToggleLock: (NoteEntity) -> Unit,
    onToggleImportant: (NoteEntity) -> Unit,
    onToggleArchive: (NoteEntity) -> Unit,
    onShareNote: (NoteEntity) -> Unit,
    onDeleteNote: (NoteEntity) -> Unit
) {
    val theme = LocalNoteinTheme.current
    val strings = LocalStrings.current

    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(SearchFilter.ALL) }

    val matchedNotes = remember(query, notes, unlockedNoteIds) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) notes
        else notes.filter { note ->
            val titleMatch = note.title.lowercase().contains(q)
            val categoryMatch = note.category.lowercase().contains(q)
            // Never expose locked content in search unless unlocked in this session
            val contentMatch = if (!note.isLocked) {
                note.content.lowercase().contains(q)
            } else if (unlockedNoteIds.contains(note.id)) {
                CryptoManager.decryptText(note.content).lowercase().contains(q)
            } else false
            titleMatch || categoryMatch || contentMatch
        }
    }

    val matchedTasks = remember(query, tasks) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) tasks
        else tasks.filter {
            it.title.lowercase().contains(q) || it.description.lowercase().contains(q)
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
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(strings.searchPlaceholder, color = theme.textSecondary) },
                leadingIcon = { Icon(Icons.Rounded.Search, null, tint = theme.accent) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Close, null, tint = theme.textSecondary)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = theme.accent,
                    unfocusedBorderColor = theme.accent.copy(alpha = 0.45f),
                    cursorColor = theme.accent,
                    focusedContainerColor = theme.cardBackground,
                    unfocusedContainerColor = theme.cardBackground
                ),
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                SearchFilter.ALL to strings.tabAll,
                SearchFilter.NOTES to strings.navNotes,
                SearchFilter.TASKS to strings.navTasks
            ).forEach { (f, label) ->
                val selected = filter == f
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) theme.accent.copy(alpha = 0.16f) else theme.cardBackground)
                        .border(1.dp, if (selected) theme.accent else theme.accent.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                        .clickable { filter = f }
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = label,
                        color = if (selected) theme.accent else theme.textSecondary,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (filter == SearchFilter.ALL || filter == SearchFilter.NOTES) {
                items(matchedNotes, key = { "n_${it.id}" }) { note ->
                    NoteCard(
                        note = note,
                        showPreview = showNotePreview,
                        onClick = { onNoteClick(note) },
                        onToggleFavorite = { onToggleFavorite(note) },
                        onEdit = { onEditNote(note) },
                        onToggleLock = { onToggleLock(note) },
                        onToggleImportant = { onToggleImportant(note) },
                        onToggleArchive = { onToggleArchive(note) },
                        onShare = { onShareNote(note) },
                        onDelete = { onDeleteNote(note) }
                    )
                }
            }
            if (filter == SearchFilter.ALL || filter == SearchFilter.TASKS) {
                items(matchedTasks, key = { "t_${it.id}" }) { task ->
                    GlowingCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = task.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = theme.accent
                        )
                        if (task.description.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = task.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = theme.textSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}
