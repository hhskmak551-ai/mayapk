package com.notein.notes.data.backup

import com.notein.notes.data.preferences.AppSettings
import kotlinx.serialization.Serializable

@Serializable
data class NoteBackupDto(
    val id: Long = 0,
    val title: String,
    val content: String,
    val category: String = "عام",
    val isFavorite: Boolean = false,
    val isImportant: Boolean = false,
    val isArchived: Boolean = false,
    val isDeleted: Boolean = false,
    val isLocked: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val deletedAt: Long? = null
)

@Serializable
data class CategoryBackupDto(
    val id: Long = 0,
    val name: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
data class TaskBackupDto(
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val dueDateMillis: Long? = null,
    val priority: Int = 1,
    val isCompleted: Boolean = false,
    val reminderEnabled: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Serializable
data class NoteinBackupPackage(
    val app: String = "Notein",
    val schemaVersion: Int = 1,
    val createdAt: Long = System.currentTimeMillis(),
    val notes: List<NoteBackupDto> = emptyList(),
    val categories: List<CategoryBackupDto> = emptyList(),
    val tasks: List<TaskBackupDto> = emptyList(),
    val settings: AppSettings? = null
)

data class BackupInspection(
    val backupPackage: NoteinBackupPackage,
    val noteCount: Int,
    val taskCount: Int,
    val createdAt: Long,
    val sizeBytes: Long
)

enum class RestoreMode { MERGE, REPLACE }
