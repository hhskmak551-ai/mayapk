package com.notein.notes.data.backup

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import com.notein.notes.data.local.NoteinDatabase
import com.notein.notes.data.model.CategoryEntity
import com.notein.notes.data.model.NoteEntity
import com.notein.notes.data.model.TaskEntity
import com.notein.notes.data.preferences.SettingsRepository
import com.notein.notes.security.CryptoManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

class BackupManager(
    private val context: Context,
    private val db: NoteinDatabase,
    private val settingsRepository: SettingsRepository
) {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    suspend fun createBackupPackage(): NoteinBackupPackage = withContext(Dispatchers.IO) {
        val notes = db.noteDao().getAllNotesOnce().map { n ->
            NoteBackupDto(
                id = n.id,
                title = n.title,
                content = if (n.isLocked) CryptoManager.decryptText(n.content) else n.content,
                category = n.category,
                isFavorite = n.isFavorite,
                isImportant = n.isImportant,
                isArchived = n.isArchived,
                isDeleted = n.isDeleted,
                isLocked = n.isLocked,
                createdAt = n.createdAt,
                updatedAt = n.updatedAt,
                deletedAt = n.deletedAt
            )
        }
        val categories = db.categoryDao().getAllCategoriesOnce().map { c ->
            CategoryBackupDto(id = c.id, name = c.name, createdAt = c.createdAt)
        }
        val tasks = db.taskDao().getAllTasksOnce().map { t ->
            TaskBackupDto(
                id = t.id,
                title = t.title,
                description = t.description,
                dueDateMillis = t.dueDateMillis,
                priority = t.priority,
                isCompleted = t.isCompleted,
                reminderEnabled = t.reminderEnabled,
                createdAt = t.createdAt,
                updatedAt = t.updatedAt
            )
        }
        val settings = settingsRepository.settingsFlow.first()
        NoteinBackupPackage(
            createdAt = System.currentTimeMillis(),
            notes = notes,
            categories = categories,
            tasks = tasks,
            settings = settings
        )
    }

    suspend fun writeBackupToUri(uri: Uri, asZip: Boolean = false): Result<BackupInspection> = withContext(Dispatchers.IO) {
        runCatching {
            val pkg = createBackupPackage()
            val jsonBytes = json.encodeToString(pkg).toByteArray(Charsets.UTF_8)
            val outputBytes = if (asZip) {
                ByteArrayOutputStream().use { baos ->
                    ZipOutputStream(baos).use { zos ->
                        zos.putNextEntry(ZipEntry("notein_backup.json"))
                        zos.write(jsonBytes)
                        zos.closeEntry()
                    }
                    baos.toByteArray()
                }
            } else {
                jsonBytes
            }

            context.contentResolver.openOutputStream(uri)?.use { os ->
                os.write(outputBytes)
                os.flush()
            } ?: error("Cannot open output stream")

            val size = outputBytes.size.toLong()
            settingsRepository.updateSettings {
                it.copy(
                    lastBackupTimestamp = pkg.createdAt,
                    lastBackupNoteCount = pkg.notes.size,
                    lastBackupSizeBytes = size
                )
            }
            BackupInspection(
                backupPackage = pkg,
                noteCount = pkg.notes.size,
                taskCount = pkg.tasks.size,
                createdAt = pkg.createdAt,
                sizeBytes = size
            )
        }
    }

    suspend fun inspectBackupUri(uri: Uri): Result<BackupInspection> = withContext(Dispatchers.IO) {
        runCatching {
            val rawBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: error("Cannot read backup file")
            val jsonText = extractJsonFromBytes(rawBytes)
            val pkg = json.decodeFromString<NoteinBackupPackage>(jsonText)
            require(pkg.app == "Notein") { "Invalid Notein backup file" }
            BackupInspection(
                backupPackage = pkg,
                noteCount = pkg.notes.size,
                taskCount = pkg.tasks.size,
                createdAt = pkg.createdAt,
                sizeBytes = rawBytes.size.toLong()
            )
        }
    }

    private fun extractJsonFromBytes(rawBytes: ByteArray): String {
        // Check ZIP magic bytes PK\x03\x04
        if (rawBytes.size >= 4 && rawBytes[0] == 0x50.toByte() && rawBytes[1] == 0x4B.toByte()) {
            ZipInputStream(ByteArrayInputStream(rawBytes)).use { zis ->
                var entry = zis.nextEntry
                while (entry != null) {
                    if (entry.name.endsWith(".json", ignoreCase = true)) {
                        return zis.readBytes().toString(Charsets.UTF_8)
                    }
                    entry = zis.nextEntry
                }
            }
            error("No JSON backup found inside ZIP")
        }
        return rawBytes.toString(Charsets.UTF_8)
    }

    suspend fun restoreBackup(pkg: NoteinBackupPackage, mode: RestoreMode): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            if (mode == RestoreMode.REPLACE) {
                // Create automatic local safety backup before wiping existing data
                val safetyPkg = createBackupPackage()
                val backupDir = File(context.filesDir, "backups").apply { mkdirs() }
                val safetyFile = File(backupDir, "safety_backup_${System.currentTimeMillis()}.json")
                safetyFile.writeText(json.encodeToString(safetyPkg), Charsets.UTF_8)
            }

            // Without a PIN on this device, restored locked notes would be impossible to open.
            // In that case keep them accessible until the user creates a PIN and locks them again.
            val hasPinOnDevice = settingsRepository.getPinRecord() != null

            db.withTransaction {
                if (mode == RestoreMode.REPLACE) {
                    db.noteDao().clearAllNotes()
                    db.categoryDao().clearAllCategories()
                    db.taskDao().clearAllTasks()
                }

                val existingNotes = if (mode == RestoreMode.MERGE) db.noteDao().getAllNotesOnce() else emptyList()
                val existingFingerprints = existingNotes.map { "${it.title}|${it.createdAt}" }.toHashSet()

                val notesToInsert = pkg.notes.mapNotNull { dto ->
                    val fp = "${dto.title}|${dto.createdAt}"
                    if (mode == RestoreMode.MERGE && existingFingerprints.contains(fp)) {
                        null
                    } else {
                        val keepLock = dto.isLocked && hasPinOnDevice
                        NoteEntity(
                            id = 0,
                            title = dto.title,
                            content = if (keepLock) CryptoManager.encryptText(dto.content) else dto.content,
                            category = dto.category,
                            isFavorite = dto.isFavorite,
                            isImportant = dto.isImportant,
                            isArchived = dto.isArchived,
                            isDeleted = dto.isDeleted,
                            isLocked = keepLock,
                            createdAt = dto.createdAt,
                            updatedAt = dto.updatedAt,
                            deletedAt = dto.deletedAt
                        )
                    }
                }
                if (notesToInsert.isNotEmpty()) {
                    db.noteDao().insertNotes(notesToInsert)
                }

                val existingCategories = if (mode == RestoreMode.MERGE) {
                    db.categoryDao().getAllCategoriesOnce().map { it.name }.toHashSet()
                } else emptySet()

                val categoriesToInsert = pkg.categories
                    .filter { !existingCategories.contains(it.name) }
                    .map { CategoryEntity(id = 0, name = it.name, createdAt = it.createdAt) }
                if (categoriesToInsert.isNotEmpty()) {
                    db.categoryDao().insertCategories(categoriesToInsert)
                }

                val existingTaskKeys = if (mode == RestoreMode.MERGE) {
                    db.taskDao().getAllTasksOnce().map { "${it.title}|${it.createdAt}" }.toHashSet()
                } else emptySet()

                val tasksToInsert = pkg.tasks
                    .filter { !existingTaskKeys.contains("${it.title}|${it.createdAt}") }
                    .map {
                        TaskEntity(
                            id = 0,
                            title = it.title,
                            description = it.description,
                            dueDateMillis = it.dueDateMillis,
                            priority = it.priority,
                            isCompleted = it.isCompleted,
                            reminderEnabled = it.reminderEnabled,
                            createdAt = it.createdAt,
                            updatedAt = it.updatedAt
                        )
                    }
                if (tasksToInsert.isNotEmpty()) {
                    db.taskDao().insertTasks(tasksToInsert)
                }
            }

            if (mode == RestoreMode.REPLACE && pkg.settings != null) {
                settingsRepository.saveFullSettings(pkg.settings)
            }
            pkg.notes.size
        }
    }
}
