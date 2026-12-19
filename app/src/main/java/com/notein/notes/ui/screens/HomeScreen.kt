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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.notein.notes.data.model.NoteEntity
import com.notein.notes.data.preferences.SortOrder
import com.notein.notes.ui.components.AnimatedNoteCard
import com.notein.notes.ui.components.GlowingCard
import com.notein.notes.ui.components.GlowingDivider
import com.notein.notes.ui.components.NoteinLogo
import com.notein.notes.ui.theme.LocalNoteinTheme
import com.notein.notes.ui.theme.LocalStrings

enum class HomeCategoryTab { ALL, FAVORITES, IMPORTANT, ARCHIVED }

@Composable
fun HomeScreen(
    activeNotes: List<NoteEntity>,
    favoriteNotes: List<NoteEntity>,
    archivedNotes: List<NoteEntity>,
    sortOrder: SortOrder,
    onChangeSortOrder: (SortOrder) -> Unit,
    showNotePreview: Boolean,
    onOpenSearch: () -> Unit,
    onOpenTrash: () -> Unit,
    onOpenColors: () -> Unit,
    onOpenBackup: () -> Unit,
    onCreateNote: () -> Unit,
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

    var selectedTab by remember { mutableStateOf(HomeCategoryTab.ALL) }
    var moreExpanded by remember { mutableStateOf(false) }
    var sortExpanded by remember { mutableStateOf(false) }

    val displayedNotes = remember(selectedTab, activeNotes, favoriteNotes, archivedNotes, sortOrder) {
        val base = when (selectedTab) {
            HomeCategoryTab.ALL -> activeNotes
            HomeCategoryTab.FAVORITES -> favoriteNotes
            HomeCategoryTab.IMPORTANT -> activeNotes.filter { it.isImportant }
            HomeCategoryTab.ARCHIVED -> archivedNotes
        }
        when (sortOrder) {
            SortOrder.UPDATED_DESC -> base.sortedByDescending { it.updatedAt }
            SortOrder.CREATED_DESC -> base.sortedByDescending { it.createdAt }
            SortOrder.TITLE_ASC -> base.sortedBy { it.title.lowercase() }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
            .statusBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NoteinLogo(size = 46.dp)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.appTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = theme.accent,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = strings.appSubtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = theme.textSecondary
                    )
                }
                IconButton(onClick = onOpenSearch) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = strings.searchPlaceholder,
                        tint = theme.accent
                    )
                }
                Box {
                    IconButton(onClick = { sortExpanded = true }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Sort,
                            contentDescription = strings.defaultSort,
                            tint = theme.accent
                        )
                    }
                    DropdownMenu(
                        expanded = sortExpanded,
                        onDismissRequest = { sortExpanded = false },
                        modifier = Modifier.background(theme.cardBackground)
                    ) {
                        listOf(
                            SortOrder.UPDATED_DESC to strings.sortUpdated,
                            SortOrder.CREATED_DESC to strings.sortCreated,
                            SortOrder.TITLE_ASC to strings.sortTitle
                        ).forEach { (order, label) ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = label,
                                        color = if (sortOrder == order) theme.accent else theme.textPrimary,
                                        fontWeight = if (sortOrder == order) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                onClick = {
                                    sortExpanded = false
                                    onChangeSortOrder(order)
                                }
                            )
                        }
                    }
                }
                Box {
                    IconButton(onClick = { moreExpanded = true }) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = null,
                            tint = theme.accent
                        )
                    }
                    DropdownMenu(
                        expanded = moreExpanded,
                        onDismissRequest = { moreExpanded = false },
                        modifier = Modifier.background(theme.cardBackground)
                    ) {
                        DropdownMenuItem(
                            text = { Text(strings.trashManagement, color = theme.textPrimary) },
                            leadingIcon = {
                                Icon(Icons.Rounded.DeleteOutline, null, tint = theme.accent)
                            },
                            onClick = { moreExpanded = false; onOpenTrash() }
                        )
                        DropdownMenuItem(
                            text = { Text(strings.borderColor, color = theme.textPrimary) },
                            onClick = { moreExpanded = false; onOpenColors() }
                        )
                        DropdownMenuItem(
                            text = { Text(strings.backup, color = theme.textPrimary) },
                            onClick = { moreExpanded = false; onOpenBackup() }
                        )
                    }
                }
            }

            // Category Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val tabs = listOf(
                    Triple(HomeCategoryTab.ALL, strings.tabAll, Icons.Rounded.Description),
                    Triple(HomeCategoryTab.FAVORITES, strings.tabFavorites, Icons.Rounded.Star),
                    Triple(HomeCategoryTab.IMPORTANT, strings.tabImportant, Icons.Rounded.Bookmark),
                    Triple(HomeCategoryTab.ARCHIVED, strings.tabArchived, Icons.Rounded.Archive)
                )
                tabs.forEach { (tab, label, icon) ->
                    val selected = tab == selectedTab
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (selected) theme.accent.copy(alpha = 0.16f) else theme.cardBackground
                            )
                            .border(
                                width = if (selected) 1.3.dp else 0.8.dp,
                                color = if (selected) theme.accent else theme.accent.copy(alpha = 0.25f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { selectedTab = tab }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (selected) theme.accent else theme.textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = label,
                            color = if (selected) theme.accent else theme.textSecondary,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            GlowingDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 1.5.dp)
            Spacer(Modifier.height(8.dp))

            if (displayedNotes.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    GlowingCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(28.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            NoteinLogo(size = 68.dp)
                            Spacer(Modifier.height(16.dp))
                            Text(
                                text = strings.emptyNotesTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = theme.accent
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = strings.emptyNotesSubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = theme.textSecondary
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 136.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(displayedNotes, key = { it.id }) { note ->
                        AnimatedNoteCard(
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

        // Glowing FAB
        FloatingActionButton(
            onClick = onCreateNote,
            shape = CircleShape,
            containerColor = theme.accent,
            contentColor = if (theme.isDark) Color(0xFF05070B) else Color.White,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 8.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 22.dp, bottom = 102.dp)
                .drawBehind {
                    if (theme.glowIntensity > 0.02f) {
                        drawCircle(
                            color = theme.glowColor.copy(alpha = 0.45f * theme.glowIntensity),
                            radius = size.minDimension * 0.65f
                        )
                    }
                }
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = strings.newNote,
                modifier = Modifier.size(30.dp)
            )
        }
    }
}
