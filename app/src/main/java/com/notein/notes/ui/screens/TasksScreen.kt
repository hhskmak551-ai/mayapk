package com.notein.notes.ui.screens

import android.Manifest
import android.app.DatePickerDialog
import android.content.pm.PackageManager
import android.os.Build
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.notein.notes.data.model.TaskEntity
import com.notein.notes.ui.components.GlowingCard
import com.notein.notes.ui.components.GlowingDialog
import com.notein.notes.ui.components.GlowingDivider
import com.notein.notes.ui.components.GlowingPrimaryButton
import com.notein.notes.ui.theme.LocalNoteinTheme
import com.notein.notes.ui.theme.LocalStrings
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun TasksScreen(
    tasks: List<TaskEntity>,
    onSaveTask: (TaskEntity) -> Unit,
    onToggleCompleted: (TaskEntity) -> Unit,
    onDeleteTask: (TaskEntity) -> Unit
) {
    val theme = LocalNoteinTheme.current
    val strings = LocalStrings.current
    val context = LocalContext.current
    val sdf = remember { SimpleDateFormat("yyyy/MM/dd", Locale.getDefault()) }

    var showPendingOnly by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<TaskEntity?>(null) }
    var showTaskDialog by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { /* The reminder is already scheduled; it will be shown if permission was granted. */ }

    val total = tasks.size
    val completedCount = tasks.count { it.isCompleted }
    val pendingCount = total - completedCount
    val progress = if (total > 0) completedCount.toFloat() / total.toFloat() else 0f

    val displayed = remember(tasks, showPendingOnly) {
        if (showPendingOnly) tasks.filter { !it.isCompleted } else tasks
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
            .statusBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Rounded.CheckCircle, null, tint = theme.accent)
                Text(
                    text = strings.tasksTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = theme.accent,
                    fontWeight = FontWeight.Bold
                )
            }

            // Completion statistics card
            GlowingCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("${strings.completedLabel}: $completedCount", color = theme.success, fontWeight = FontWeight.Bold)
                    Text("${strings.pendingLabel}: $pendingCount", color = theme.accent, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    color = theme.accent,
                    trackColor = theme.cardBackgroundAlt,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(false to strings.tabAll, true to strings.pendingLabel).forEach { (pendingOnly, label) ->
                    val selected = showPendingOnly == pendingOnly
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) theme.accent.copy(alpha = 0.16f) else theme.cardBackground)
                            .border(1.dp, if (selected) theme.accent else theme.accent.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                            .clickable { showPendingOnly = pendingOnly }
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(label, color = if (selected) theme.accent else theme.textSecondary, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            GlowingDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 1.5.dp)

            if (displayed.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    GlowingCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = theme.accent,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = strings.emptyTasksTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = theme.accent,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = strings.emptyTasksSubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = theme.textSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 136.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(displayed, key = { it.id }) { task ->
                        val priorityColor = when (task.priority) {
                            2 -> theme.danger
                            1 -> theme.accent
                            else -> theme.success
                        }
                        val priorityLabel = when (task.priority) {
                            2 -> strings.priorityHigh
                            1 -> strings.priorityMedium
                            else -> strings.priorityLow
                        }
                        GlowingCard(
                            modifier = Modifier.fillMaxWidth(),
                            borderColor = if (task.isCompleted) theme.success.copy(alpha = 0.5f) else theme.accent,
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(onClick = { onToggleCompleted(task) }) {
                                    Icon(
                                        imageVector = if (task.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = null,
                                        tint = if (task.isCompleted) theme.success else theme.accent
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = task.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (task.isCompleted) theme.textSecondary else theme.textPrimary,
                                        textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                                    )
                                    if (task.description.isNotBlank()) {
                                        Spacer(Modifier.height(3.dp))
                                        Text(
                                            text = task.description,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = theme.textSecondary
                                        )
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(priorityColor.copy(alpha = 0.16f))
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(priorityLabel, color = priorityColor, style = MaterialTheme.typography.labelMedium)
                                        }
                                        if (task.dueDateMillis != null) {
                                            Text(
                                                text = sdf.format(Date(task.dueDateMillis)),
                                                color = theme.textSecondary,
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        }
                                        if (task.reminderEnabled) {
                                            Icon(Icons.Rounded.NotificationsActive, null, tint = theme.accent, modifier = Modifier.size(15.dp))
                                        }
                                    }
                                }
                                IconButton(onClick = {
                                    editingTask = task
                                    showTaskDialog = true
                                }) {
                                    Icon(Icons.Rounded.Edit, null, tint = theme.accent)
                                }
                                IconButton(onClick = { onDeleteTask(task) }) {
                                    Icon(Icons.Rounded.Delete, null, tint = theme.danger)
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = {
                editingTask = null
                showTaskDialog = true
            },
            shape = CircleShape,
            containerColor = theme.accent,
            contentColor = if (theme.isDark) Color(0xFF05070B) else Color.White,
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
            Icon(Icons.Rounded.Add, contentDescription = strings.addTask, modifier = Modifier.size(28.dp))
        }
    }

    if (showTaskDialog) {
        TaskEditorDialog(
            existing = editingTask,
            onDismiss = { showTaskDialog = false },
            onSave = { task ->
                if (task.reminderEnabled && task.dueDateMillis != null &&
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                ) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
                onSaveTask(task)
                showTaskDialog = false
            }
        )
    }
}

@Composable
private fun TaskEditorDialog(
    existing: TaskEntity?,
    onDismiss: () -> Unit,
    onSave: (TaskEntity) -> Unit
) {
    val theme = LocalNoteinTheme.current
    val strings = LocalStrings.current
    val context = LocalContext.current
    val sdf = remember { SimpleDateFormat("yyyy/MM/dd", Locale.getDefault()) }

    var title by remember { mutableStateOf(existing?.title ?: "") }
    var description by remember { mutableStateOf(existing?.description ?: "") }
    var priority by remember { mutableIntStateOf(existing?.priority ?: 1) }
    var dueDateMillis by remember { mutableStateOf(existing?.dueDateMillis) }
    var reminderEnabled by remember { mutableStateOf(existing?.reminderEnabled ?: false) }

    val reminderMissingDate = reminderEnabled && dueDateMillis == null

    GlowingDialog(
        onDismiss = onDismiss,
        title = if (existing == null) strings.addTask else strings.editTask
    ) {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(strings.taskTitleHint) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = theme.accent,
                    unfocusedBorderColor = theme.accent.copy(alpha = 0.45f),
                    focusedLabelColor = theme.accent,
                    cursorColor = theme.accent
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text(strings.taskDescHint) },
                maxLines = 3,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = theme.accent,
                    unfocusedBorderColor = theme.accent.copy(alpha = 0.45f),
                    focusedLabelColor = theme.accent,
                    cursorColor = theme.accent
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(0 to strings.priorityLow, 1 to strings.priorityMedium, 2 to strings.priorityHigh).forEach { (p, label) ->
                    val selected = priority == p
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) theme.accent.copy(alpha = 0.18f) else theme.cardBackgroundAlt)
                            .border(1.dp, if (selected) theme.accent else theme.accent.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                            .clickable { priority = p }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(label, color = if (selected) theme.accent else theme.textSecondary, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, theme.accent.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                    .clickable {
                        val cal = Calendar.getInstance()
                        if (dueDateMillis != null) cal.timeInMillis = dueDateMillis!!
                        DatePickerDialog(
                            context,
                            { _, y, m, d ->
                                val picked = Calendar.getInstance().apply {
                                    set(y, m, d, 9, 0, 0)
                                    set(Calendar.MILLISECOND, 0)
                                }
                                dueDateMillis = picked.timeInMillis
                            },
                            cal.get(Calendar.YEAR),
                            cal.get(Calendar.MONTH),
                            cal.get(Calendar.DAY_OF_MONTH)
                        ).show()
                    }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.CalendarToday, null, tint = theme.accent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = dueDateMillis?.let { sdf.format(Date(it)) } ?: strings.dueDateHint,
                        color = if (dueDateMillis == null) theme.textSecondary else theme.textPrimary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(strings.reminderLabel, color = theme.textPrimary)
                Switch(
                    checked = reminderEnabled,
                    onCheckedChange = { reminderEnabled = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = theme.accent, checkedTrackColor = theme.accent.copy(alpha = 0.4f))
                )
            }
            if (reminderMissingDate) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = strings.reminderNeedsDate,
                    color = theme.danger,
                    style = MaterialTheme.typography.labelMedium
                )
            }
            Spacer(Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDismiss) {
                    Text(strings.cancel, color = theme.textSecondary)
                }
                Spacer(Modifier.width(8.dp))
                GlowingPrimaryButton(
                    text = strings.save,
                    enabled = title.isNotBlank() && !reminderMissingDate,
                    onClick = {
                        val now = System.currentTimeMillis()
                        onSave(
                            TaskEntity(
                                id = existing?.id ?: 0L,
                                title = title.trim(),
                                description = description.trim(),
                                dueDateMillis = dueDateMillis,
                                priority = priority,
                                isCompleted = existing?.isCompleted ?: false,
                                reminderEnabled = reminderEnabled,
                                createdAt = existing?.createdAt ?: now,
                                updatedAt = now
                            )
                        )
                    }
                )
            }
        }
    }
}
