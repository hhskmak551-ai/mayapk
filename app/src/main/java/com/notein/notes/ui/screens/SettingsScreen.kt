package com.notein.notes.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.CheckBoxOutlineBlank
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.RoundedCorner
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material.icons.rounded.StarRate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.notein.notes.config.DeveloperConfig
import com.notein.notes.data.backup.ExportFormat
import com.notein.notes.data.model.NoteEntity
import com.notein.notes.data.preferences.AppLanguage
import com.notein.notes.data.preferences.AppSettings
import com.notein.notes.data.preferences.BorderColorPreset
import com.notein.notes.data.preferences.CardStyle
import com.notein.notes.data.preferences.DefaultNoteBehavior
import com.notein.notes.data.preferences.SortOrder
import com.notein.notes.data.preferences.ThemeMode
import com.notein.notes.ui.components.GlowingCard
import com.notein.notes.ui.components.GlowingDialog
import com.notein.notes.ui.components.GlowingPrimaryButton
import com.notein.notes.ui.theme.LocalNoteinTheme
import com.notein.notes.ui.theme.LocalStrings

@Composable
fun SettingsScreen(
    settings: AppSettings,
    hasPin: Boolean,
    allNotes: List<NoteEntity>,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onOpenColorSelection: () -> Unit,
    onOpenBackup: () -> Unit,
    onOpenTrash: () -> Unit,
    onOpenAbout: () -> Unit,
    onRequestCreateOrChangePin: (Boolean) -> Unit,
    onExportNotes: (List<NoteEntity>, ExportFormat, Uri) -> Unit,
    onImportFile: (Uri, String?) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val theme = LocalNoteinTheme.current
    val strings = LocalStrings.current
    val context = LocalContext.current

    var showExportFormatDialog by remember { mutableStateOf(false) }
    var pendingExportFormat by remember { mutableStateOf(ExportFormat.JSON) }
    var pendingExportNotes by remember { mutableStateOf<List<NoteEntity>>(emptyList()) }
    var showExportSelection by remember { mutableStateOf(false) }
    var selectedExportIds by remember { mutableStateOf<Set<Long>>(emptySet()) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("*/*")
    ) { uri ->
        if (uri != null) {
            onExportNotes(pendingExportNotes, pendingExportFormat, uri)
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onImportFile(uri, uri.lastPathSegment)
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
            Icon(Icons.Rounded.Settings, null, tint = theme.accent)
            Text(
                text = strings.settingsTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = theme.accent,
                fontWeight = FontWeight.Bold
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // APPEARANCE
            SectionHeader(strings.sectionAppearance)

            GlowingCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.DarkMode, null, tint = theme.accent)
                    Text(strings.darkMode, color = theme.textPrimary, style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        ThemeMode.DARK to strings.darkMode,
                        ThemeMode.LIGHT to strings.lightMode,
                        ThemeMode.SYSTEM to strings.followSystem
                    ).forEach { (mode, label) ->
                        val selected = settings.themeMode == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) theme.accent.copy(alpha = 0.18f) else theme.cardBackgroundAlt)
                                .border(1.dp, if (selected) theme.accent else theme.accent.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                                .clickable { onUpdateSettings { it.copy(themeMode = mode) } }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(label, color = if (selected) theme.accent else theme.textSecondary, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                        }
                    }
                }
            }

            // Border Color + Quick Swatches + Link to Color Screen
            GlowingCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = onOpenColorSelection,
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.ColorLens, null, tint = theme.accent)
                        Text(strings.borderColor, color = theme.textPrimary, style = MaterialTheme.typography.titleMedium)
                    }
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(theme.accent)
                            .border(1.5.dp, Color.White, CircleShape)
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    listOf(
                        BorderColorPreset.GOLD,
                        BorderColorPreset.BLUE,
                        BorderColorPreset.PURPLE,
                        BorderColorPreset.CYAN,
                        BorderColorPreset.GREEN,
                        BorderColorPreset.RED,
                        BorderColorPreset.PINK
                    ).forEach { preset ->
                        val c = Color(preset.defaultArgb.toInt())
                        val selected = settings.borderColorPreset == preset
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(c)
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) Color.White else Color.White.copy(alpha = 0.35f),
                                    shape = CircleShape
                                )
                                .clickable {
                                    onUpdateSettings { it.copy(borderColorPreset = preset) }
                                }
                        )
                    }
                }
            }

            // Glow Intensity, Corner Radius, Font Size
            GlowingCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
                SliderSettingRow(
                    icon = Icons.Rounded.AutoAwesome,
                    label = "${strings.glowIntensity}: ${(settings.glowIntensity * 100).toInt()}%",
                    value = settings.glowIntensity,
                    range = 0f..1f,
                    onValueChange = { v -> onUpdateSettings { it.copy(glowIntensity = v) } }
                )
                Spacer(Modifier.height(8.dp))
                SliderSettingRow(
                    icon = Icons.Rounded.RoundedCorner,
                    label = "${strings.cornerRadius}: ${settings.cornerRadiusDp.toInt()}dp",
                    value = settings.cornerRadiusDp,
                    range = 8f..28f,
                    onValueChange = { v -> onUpdateSettings { it.copy(cornerRadiusDp = v) } }
                )
                Spacer(Modifier.height(8.dp))
                SliderSettingRow(
                    icon = Icons.Rounded.FormatSize,
                    label = "${strings.fontSize}: ${(settings.fontSizeScale * 100).toInt()}%",
                    value = settings.fontSizeScale,
                    range = 0.85f..1.35f,
                    onValueChange = { v -> onUpdateSettings { it.copy(fontSizeScale = v) } }
                )
            }

            // Card Style
            GlowingCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
                Text(strings.cardStyle, color = theme.textPrimary, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        CardStyle.GLOW_GRADIENT to "Glow",
                        CardStyle.MINIMAL_OUTLINE to "Minimal",
                        CardStyle.GLASS_DARK to "Glass"
                    ).forEach { (style, label) ->
                        val selected = settings.cardStyle == style
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) theme.accent.copy(alpha = 0.18f) else theme.cardBackgroundAlt)
                                .border(1.dp, if (selected) theme.accent else theme.accent.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                                .clickable { onUpdateSettings { it.copy(cardStyle = style) } }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(label, color = if (selected) theme.accent else theme.textSecondary, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            // NOTES
            SectionHeader(strings.sectionNotes)
            GlowingCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
                SwitchSettingRow(
                    icon = Icons.Rounded.Save,
                    label = strings.autoSave,
                    checked = settings.autoSaveEnabled,
                    onCheckedChange = { c -> onUpdateSettings { it.copy(autoSaveEnabled = c) } }
                )
                Spacer(Modifier.height(8.dp))
                SwitchSettingRow(
                    icon = Icons.Rounded.Info,
                    label = strings.notePreview,
                    checked = settings.showNotePreview,
                    onCheckedChange = { c -> onUpdateSettings { it.copy(showNotePreview = c) } }
                )
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Sort, null, tint = theme.accent, modifier = Modifier.size(20.dp))
                    Text(strings.defaultSort, color = theme.textPrimary, style = MaterialTheme.typography.bodyMedium)
                }
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        SortOrder.UPDATED_DESC to strings.sortUpdated,
                        SortOrder.CREATED_DESC to strings.sortCreated,
                        SortOrder.TITLE_ASC to strings.sortTitle
                    ).forEach { (ord, label) ->
                        val selected = settings.defaultSortOrder == ord
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) theme.accent.copy(alpha = 0.18f) else theme.cardBackgroundAlt)
                                .border(1.dp, if (selected) theme.accent else theme.accent.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                                .clickable { onUpdateSettings { it.copy(defaultSortOrder = ord) } }
                                .padding(vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(label, color = if (selected) theme.accent else theme.textSecondary, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        DefaultNoteBehavior.OPEN_VIEW to strings.openViewLabel,
                        DefaultNoteBehavior.OPEN_EDITOR to strings.openEditorLabel
                    ).forEach { (beh, label) ->
                        val selected = settings.defaultNoteBehavior == beh
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) theme.accent.copy(alpha = 0.18f) else theme.cardBackgroundAlt)
                                .border(1.dp, if (selected) theme.accent else theme.accent.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                                .clickable { onUpdateSettings { it.copy(defaultNoteBehavior = beh) } }
                                .padding(vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(label, color = if (selected) theme.accent else theme.textSecondary, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            // SECURITY
            SectionHeader(strings.sectionSecurity)
            GlowingCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
                ActionSettingRow(
                    icon = Icons.Rounded.Lock,
                    label = if (hasPin) strings.changePin else strings.createPin,
                    onClick = { onRequestCreateOrChangePin(false) }
                )
                Spacer(Modifier.height(8.dp))
                SwitchSettingRow(
                    icon = Icons.Rounded.Fingerprint,
                    label = strings.biometricUnlock,
                    checked = settings.biometricEnabled,
                    onCheckedChange = { c -> onUpdateSettings { it.copy(biometricEnabled = c) } }
                )
                Spacer(Modifier.height(8.dp))
                SwitchSettingRow(
                    icon = Icons.Rounded.Lock,
                    label = strings.autoLock,
                    checked = settings.autoLockEnabled,
                    onCheckedChange = { c -> onUpdateSettings { it.copy(autoLockEnabled = c) } }
                )
                Spacer(Modifier.height(8.dp))
                SwitchSettingRow(
                    icon = Icons.Rounded.Lock,
                    label = strings.appLock,
                    checked = settings.appLockEnabled,
                    onCheckedChange = { c ->
                        if (c && !hasPin) {
                            onRequestCreateOrChangePin(true)
                        } else {
                            onUpdateSettings { it.copy(appLockEnabled = c) }
                        }
                    }
                )
            }

            // DATA MANAGEMENT
            SectionHeader(strings.sectionData)
            GlowingCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
                ActionSettingRow(icon = Icons.Rounded.Backup, label = strings.backup, onClick = onOpenBackup)
                Spacer(Modifier.height(8.dp))
                ActionSettingRow(
                    icon = Icons.Rounded.FileDownload,
                    label = strings.importData,
                    onClick = { importLauncher.launch(arrayOf("*/*")) }
                )
                Spacer(Modifier.height(8.dp))
                ActionSettingRow(
                    icon = Icons.Rounded.FileUpload,
                    label = strings.exportSelectedTitle,
                    onClick = {
                        if (allNotes.isEmpty()) {
                            onShowMessage(strings.emptyNotesTitle)
                        } else {
                            selectedExportIds = allNotes.map { it.id }.toSet()
                            showExportSelection = true
                        }
                    }
                )
                Spacer(Modifier.height(8.dp))
                ActionSettingRow(icon = Icons.Rounded.DeleteOutline, label = strings.trashManagement, onClick = onOpenTrash)
            }

            // LANGUAGE
            SectionHeader(strings.sectionLanguage)
            GlowingCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Language, null, tint = theme.accent)
                    Text(strings.sectionLanguage, color = theme.textPrimary, style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(AppLanguage.AR to strings.languageAr, AppLanguage.EN to strings.languageEn).forEach { (lang, label) ->
                        val selected = settings.language == lang
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) theme.accent.copy(alpha = 0.18f) else theme.cardBackgroundAlt)
                                .border(1.dp, if (selected) theme.accent else theme.accent.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                                .clickable { onUpdateSettings { it.copy(language = lang) } }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(label, color = if (selected) theme.accent else theme.textSecondary, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // ABOUT
            SectionHeader(strings.sectionAbout)
            GlowingCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
                ActionSettingRow(icon = Icons.Rounded.Info, label = strings.aboutApp, onClick = onOpenAbout)
                Spacer(Modifier.height(8.dp))
                ActionSettingRow(
                    icon = Icons.Rounded.Share,
                    label = strings.shareApp,
                    onClick = {
                        val i = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "${DeveloperConfig.APP_NAME_AR} - ${DeveloperConfig.APP_NAME_EN}")
                        }
                        context.startActivity(Intent.createChooser(i, strings.shareApp))
                    }
                )
                Spacer(Modifier.height(8.dp))
                ActionSettingRow(
                    icon = Icons.Rounded.StarRate,
                    label = strings.rateApp,
                    onClick = {
                        if (DeveloperConfig.PLAY_STORE_URL.isBlank()) {
                            onShowMessage("${DeveloperConfig.APP_NAME_EN} v${DeveloperConfig.VERSION_NAME}")
                        } else {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(DeveloperConfig.PLAY_STORE_URL)))
                        }
                    }
                )
            }

            Spacer(Modifier.height(104.dp))
        }
    }

    if (showExportSelection) {
        GlowingDialog(onDismiss = { showExportSelection = false }, title = strings.selectNotesTitle) {
            val allSelected = allNotes.isNotEmpty() && selectedExportIds.size == allNotes.size
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable {
                        selectedExportIds = if (allSelected) emptySet() else allNotes.map { it.id }.toSet()
                    }
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (allSelected) Icons.Rounded.CheckBox else Icons.Rounded.CheckBoxOutlineBlank,
                    contentDescription = null,
                    tint = theme.accent
                )
                Text(strings.selectAll, color = theme.accent, style = MaterialTheme.typography.titleMedium)
            }
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 300.dp)
            ) {
                items(allNotes, key = { it.id }) { note ->
                    val selected = selectedExportIds.contains(note.id)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                selectedExportIds = if (selected) selectedExportIds - note.id else selectedExportIds + note.id
                            }
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (selected) Icons.Rounded.CheckBox else Icons.Rounded.CheckBoxOutlineBlank,
                            contentDescription = null,
                            tint = if (selected) theme.accent else theme.textSecondary
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = note.title.ifBlank { strings.newNote },
                                color = theme.textPrimary,
                                style = MaterialTheme.typography.bodyLarge,
                                maxLines = 1
                            )
                            Text(
                                text = note.category,
                                color = theme.textSecondary,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                        if (note.isLocked) {
                            Icon(Icons.Rounded.Lock, null, tint = theme.accent, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                androidx.compose.material3.TextButton(onClick = { showExportSelection = false }) {
                    Text(strings.cancel, color = theme.textSecondary)
                }
                Spacer(Modifier.width(8.dp))
                GlowingPrimaryButton(
                    text = String.format(strings.exportSelectedAction, selectedExportIds.size),
                    enabled = selectedExportIds.isNotEmpty(),
                    onClick = {
                        pendingExportNotes = allNotes.filter { selectedExportIds.contains(it.id) }
                        showExportSelection = false
                        showExportFormatDialog = true
                    }
                )
            }
        }
    }

    if (showExportFormatDialog) {
        GlowingDialog(onDismiss = { showExportFormatDialog = false }, title = strings.exportData) {
            ExportFormat.entries.forEach { format ->
                GlowingPrimaryButton(
                    text = format.name,
                    onClick = {
                        showExportFormatDialog = false
                        pendingExportFormat = format
                        exportLauncher.launch("notein_export_${System.currentTimeMillis()}.${format.extension}")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    val theme = LocalNoteinTheme.current
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = theme.accent,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
    )
}

@Composable
private fun SwitchSettingRow(
    icon: ImageVector,
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val theme = LocalNoteinTheme.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
            Icon(icon, null, tint = theme.accent, modifier = Modifier.size(20.dp))
            Text(label, color = theme.textPrimary, style = MaterialTheme.typography.bodyLarge)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = theme.accent,
                checkedTrackColor = theme.accent.copy(alpha = 0.4f)
            )
        )
    }
}

@Composable
private fun ActionSettingRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    val theme = LocalNoteinTheme.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(icon, null, tint = theme.accent, modifier = Modifier.size(20.dp))
            Text(label, color = theme.textPrimary, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
private fun SliderSettingRow(
    icon: ImageVector,
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    val theme = LocalNoteinTheme.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(icon, null, tint = theme.accent, modifier = Modifier.size(18.dp))
            Text(label, color = theme.textPrimary, style = MaterialTheme.typography.bodyMedium)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = theme.accent,
                activeTrackColor = theme.accent
            )
        )
    }
}
