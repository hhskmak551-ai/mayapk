package com.notein.notes.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.notein.notes.data.model.NoteEntity
import com.notein.notes.security.CryptoManager
import com.notein.notes.ui.components.GlowingCard
import com.notein.notes.ui.components.GlowingDivider
import com.notein.notes.ui.components.NoteCard
import com.notein.notes.ui.theme.LocalNoteinTheme
import com.notein.notes.ui.theme.LocalStrings

@Composable
fun ArchiveScreen(
    archivedNotes: List<NoteEntity>,
    unlockedNoteIds: Set<Long>,
    showNotePreview: Boolean,
    onNoteClick: (NoteEntity) -> Unit,
    onEditNote: (NoteEntity) -> Unit,
    onToggleFavorite: (NoteEntity) -> Unit,
    onToggleLock: (NoteEntity) -> Unit,
    onToggleImportant: (NoteEntity) -> Unit,
    onRestoreArchive: (NoteEntity) -> Unit,
    onShareNote: (NoteEntity) -> Unit,
    onDeleteNote: (NoteEntity) -> Unit
) {
    val theme = LocalNoteinTheme.current
    val strings = LocalStrings.current
    var search by remember { mutableStateOf("") }

    val filtered = remember(archivedNotes, search, unlockedNoteIds) {
        val q = search.trim().lowercase()
        if (q.isEmpty()) archivedNotes
        else archivedNotes.filter { note ->
            val content = when {
                !note.isLocked -> note.content
                unlockedNoteIds.contains(note.id) -> CryptoManager.decryptText(note.content)
                else -> ""
            }
            note.title.lowercase().contains(q) || note.category.lowercase().contains(q) || content.lowercase().contains(q)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Rounded.Archive, null, tint = theme.accent)
            Text(
                text = strings.navArchive,
                style = MaterialTheme.typography.headlineMedium,
                color = theme.accent,
                fontWeight = FontWeight.Bold
            )
        }

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text(strings.searchPlaceholder, color = theme.textSecondary) },
            leadingIcon = { Icon(Icons.Rounded.Search, null, tint = theme.accent) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = theme.accent,
                unfocusedBorderColor = theme.accent.copy(alpha = 0.4f),
                cursorColor = theme.accent
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )

        Spacer(Modifier.height(10.dp))
        GlowingDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 1.5.dp)

        if (filtered.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                GlowingCard(modifier = Modifier.fillMaxWidth()) {
                    Text(strings.emptyNotesTitle, color = theme.accent, style = MaterialTheme.typography.titleMedium)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 130.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered, key = { it.id }) { note ->
                    NoteCard(
                        note = note,
                        showPreview = showNotePreview,
                        onClick = { onNoteClick(note) },
                        onToggleFavorite = { onToggleFavorite(note) },
                        onEdit = { onEditNote(note) },
                        onToggleLock = { onToggleLock(note) },
                        onToggleImportant = { onToggleImportant(note) },
                        onToggleArchive = { onRestoreArchive(note) },
                        onShare = { onShareNote(note) },
                        onDelete = { onDeleteNote(note) }
                    )
                }
            }
        }
    }
}

@Composable
fun FavoritesScreen(
    favoriteNotes: List<NoteEntity>,
    unlockedNoteIds: Set<Long>,
    showNotePreview: Boolean,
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
    var search by remember { mutableStateOf("") }

    val filtered = remember(favoriteNotes, search, unlockedNoteIds) {
        val q = search.trim().lowercase()
        if (q.isEmpty()) favoriteNotes
        else favoriteNotes.filter { note ->
            val content = when {
                !note.isLocked -> note.content
                unlockedNoteIds.contains(note.id) -> CryptoManager.decryptText(note.content)
                else -> ""
            }
            note.title.lowercase().contains(q) || note.category.lowercase().contains(q) || content.lowercase().contains(q)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Rounded.Star, null, tint = theme.accent)
            Text(
                text = strings.navFavorites,
                style = MaterialTheme.typography.headlineMedium,
                color = theme.accent,
                fontWeight = FontWeight.Bold
            )
        }

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text(strings.searchPlaceholder, color = theme.textSecondary) },
            leadingIcon = { Icon(Icons.Rounded.Search, null, tint = theme.accent) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = theme.accent,
                unfocusedBorderColor = theme.accent.copy(alpha = 0.4f),
                cursorColor = theme.accent
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )

        Spacer(Modifier.height(10.dp))
        GlowingDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 1.5.dp)

        if (filtered.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                GlowingCard(modifier = Modifier.fillMaxWidth()) {
                    Text(strings.emptyNotesTitle, color = theme.accent, style = MaterialTheme.typography.titleMedium)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 130.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered, key = { it.id }) { note ->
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
        }
    }
}
