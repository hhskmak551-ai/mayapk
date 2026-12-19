package com.notein.notes.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.notein.notes.ui.components.GlowingDivider
import com.notein.notes.ui.theme.LocalNoteinTheme
import com.notein.notes.ui.theme.LocalStrings
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Minimal, distraction-free note editor.
 * Intentionally contains only: back, title, theme-colored divider, writing area and save.
 */
@Composable
fun NoteEditorScreen(
    initialNoteId: Long?,
    initialTitle: String,
    initialContent: String,
    isLocked: Boolean,
    autoSaveEnabled: Boolean,
    onSave: suspend (id: Long?, title: String, content: String, isLocked: Boolean) -> Long,
    onBack: () -> Unit
) {
    val theme = LocalNoteinTheme.current
    val strings = LocalStrings.current
    val scope = rememberCoroutineScope()
    val saveMutex = remember { Mutex() }

    var currentId by remember { mutableLongStateOf(initialNoteId ?: 0L) }
    var title by remember { mutableStateOf(initialTitle) }
    var content by remember { mutableStateOf(initialContent) }
    var isSaving by remember { mutableStateOf(false) }
    var lastSavedSnapshot by remember { mutableStateOf(initialTitle to initialContent) }

    val changed = (title to content) != lastSavedSnapshot

    suspend fun persist(): Long = saveMutex.withLock {
        if (title.isBlank() && content.isBlank()) return@withLock 0L
        if ((title to content) == lastSavedSnapshot && currentId > 0L) return@withLock currentId
        val savedId = withContext(NonCancellable) {
            onSave(if (currentId > 0L) currentId else null, title, content, isLocked)
        }
        if (savedId > 0L) {
            currentId = savedId
            lastSavedSnapshot = title to content
        }
        savedId
    }

    // Debounced automatic saving
    LaunchedEffect(title, content, autoSaveEnabled) {
        if (!autoSaveEnabled) {
            isSaving = false
            return@LaunchedEffect
        }
        if (title.isBlank() && content.isBlank()) {
            isSaving = false
            return@LaunchedEffect
        }
        if ((title to content) == lastSavedSnapshot) {
            isSaving = false
            return@LaunchedEffect
        }
        isSaving = true
        try {
            delay(700)
            persist()
        } finally {
            isSaving = false
        }
    }

    fun saveAndExit() {
        scope.launch {
            isSaving = true
            try {
                persist()
            } finally {
                isSaving = false
                onBack()
            }
        }
    }

    BackHandler { saveAndExit() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // Minimal Top Toolbar: back arrow, status title, save check
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = { saveAndExit() }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = null,
                    tint = theme.accent
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (currentId > 0L) strings.editNote else strings.newNote,
                    style = MaterialTheme.typography.titleMedium,
                    color = theme.textPrimary,
                    fontWeight = FontWeight.Bold
                )
                if (title.isNotBlank() || content.isNotBlank()) {
                    val statusText = when {
                        isSaving -> strings.savingStatus
                        changed -> if (autoSaveEnabled) strings.savingStatus else strings.unsavedStatus
                        else -> strings.savedStatus
                    }
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelMedium,
                        color = theme.accent.copy(alpha = 0.85f)
                    )
                }
            }

            IconButton(onClick = { saveAndExit() }) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = strings.save,
                    tint = theme.accent
                )
            }
        }

        // Title Input
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            if (title.isEmpty()) {
                Text(
                    text = strings.titlePlaceholder,
                    fontSize = (22 * theme.fontScale).sp,
                    fontWeight = FontWeight.Bold,
                    color = theme.textSecondary.copy(alpha = 0.55f)
                )
            }
            BasicTextField(
                value = title,
                onValueChange = { title = it },
                singleLine = true,
                cursorBrush = SolidColor(theme.accent),
                textStyle = TextStyle(
                    fontSize = (22 * theme.fontScale).sp,
                    fontWeight = FontWeight.Bold,
                    color = theme.textPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Thick glowing divider immediately below the title (theme-aware)
        GlowingDivider(
            modifier = Modifier.padding(horizontal = 18.dp),
            thickness = 3.5.dp
        )

        Spacer(Modifier.height(10.dp))

        // Large distraction-free writing area, fills the remaining screen and scrolls for long notes
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            val minEditorHeight = (maxHeight - 24.dp).coerceAtLeast(160.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = maxHeight)
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = minEditorHeight)
                ) {
                    if (content.isEmpty()) {
                        Text(
                            text = strings.bodyPlaceholder,
                            fontSize = (16 * theme.fontScale).sp,
                            lineHeight = (26 * theme.fontScale).sp,
                            color = theme.textSecondary.copy(alpha = 0.45f)
                        )
                    }
                    BasicTextField(
                        value = content,
                        onValueChange = { content = it },
                        cursorBrush = SolidColor(theme.accent),
                        textStyle = TextStyle(
                            fontSize = (16 * theme.fontScale).sp,
                            lineHeight = (26 * theme.fontScale).sp,
                            color = theme.textPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = minEditorHeight)
                    )
                }
            }
        }
    }
}
