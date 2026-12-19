package com.notein.notes.data.repository

import com.notein.notes.data.local.NoteinDatabase
import com.notein.notes.data.model.CategoryEntity
import com.notein.notes.data.model.NoteEntity
import com.notein.notes.data.model.TaskEntity
import com.notein.notes.security.CryptoManager
import kotlinx.coroutines.flow.Flow

class NoteinRepository(private val db: NoteinDatabase) {

    private val noteDao = db.noteDao()
    private val categoryDao = db.categoryDao()
    private val taskDao = db.taskDao()

    fun observeActiveNotes(): Flow<List<NoteEntity>> = noteDao.observeActiveNotes()
    fun observeFavoriteNotes(): Flow<List<NoteEntity>> = noteDao.observeFavoriteNotes()
    fun observeArchivedNotes(): Flow<List<NoteEntity>> = noteDao.observeArchivedNotes()
    fun observeDeletedNotes(): Flow<List<NoteEntity>> = noteDao.observeDeletedNotes()
    fun observeNoteById(id: Long): Flow<NoteEntity?> = noteDao.observeNoteById(id)
    fun observeCategories(): Flow<List<CategoryEntity>> = categoryDao.observeCategories()
    fun observeTasks(): Flow<List<TaskEntity>> = taskDao.observeTasks()

    suspend fun getNoteById(id: Long): NoteEntity? = noteDao.getNoteById(id)

    fun decryptNoteContentIfLocked(note: NoteEntity): String {
        return if (note.isLocked) CryptoManager.decryptText(note.content) else note.content
    }

    suspend fun saveNote(
        id: Long?,
        title: String,
        plainContent: String,
        category: String = "عام",
        isLocked: Boolean = false,
        isFavorite: Boolean = false,
        isImportant: Boolean = false
    ): Long {
        val now = System.currentTimeMillis()
        val storedContent = if (isLocked) CryptoManager.encryptText(plainContent) else plainContent
        if (id == null || id <= 0L) {
            return noteDao.insertNote(
                NoteEntity(
                    title = title,
                    content = storedContent,
                    category = category,
                    isFavorite = isFavorite,
                    isImportant = isImportant,
                    isLocked = isLocked,
                    createdAt = now,
                    updatedAt = now
                )
            )
        } else {
            val existing = noteDao.getNoteById(id) ?: return -1L
            noteDao.updateNote(
                existing.copy(
                    title = title,
                    content = storedContent,
                    category = category,
                    updatedAt = now
                )
            )
            return id
        }
    }

    suspend fun toggleFavorite(note: NoteEntity) {
        noteDao.updateNote(note.copy(isFavorite = !note.isFavorite, updatedAt = System.currentTimeMillis()))
    }

    suspend fun toggleImportant(note: NoteEntity) {
        noteDao.updateNote(note.copy(isImportant = !note.isImportant, updatedAt = System.currentTimeMillis()))
    }

    suspend fun toggleArchive(note: NoteEntity) {
        noteDao.updateNote(note.copy(isArchived = !note.isArchived, updatedAt = System.currentTimeMillis()))
    }

    /**
     * Creates an independent copy of a note. Locked notes keep their encrypted
     * payload untouched so the copy keeps the same protection level.
     */
    suspend fun duplicateNote(note: NoteEntity, suffix: String): Long {
        val now = System.currentTimeMillis()
        return noteDao.insertNote(
            note.copy(
                id = 0L,
                title = (note.title.ifBlank { "ملاحظة" } + suffix).take(240),
                isArchived = false,
                isDeleted = false,
                deletedAt = null,
                createdAt = now,
                updatedAt = now
            )
        )
    }

    suspend fun setNoteLocked(note: NoteEntity, lock: Boolean) {
        if (note.isLocked == lock) return
        val newContent = if (lock) {
            CryptoManager.encryptText(note.content)
        } else {
            CryptoManager.decryptText(note.content)
        }
        noteDao.updateNote(
            note.copy(
                isLocked = lock,
                content = newContent,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun moveToTrash(note: NoteEntity) {
        noteDao.updateNote(
            note.copy(
                isDeleted = true,
                deletedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun restoreFromTrash(note: NoteEntity) {
        noteDao.updateNote(
            note.copy(
                isDeleted = false,
                deletedAt = null,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deletePermanently(note: NoteEntity) {
        noteDao.deleteNotePermanently(note)
    }

    suspend fun restoreAllFromTrash() = noteDao.restoreAllFromTrash()
    suspend fun emptyTrash() = noteDao.emptyTrash()

    suspend fun cleanupOldTrash(days: Int) {
        if (days <= 0) return
        val cutoff = System.currentTimeMillis() - days * 24L * 60L * 60L * 1000L
        noteDao.deleteOldTrashedNotes(cutoff)
    }

    suspend fun saveTask(task: TaskEntity): Long = taskDao.insertTask(task)
    suspend fun updateTask(task: TaskEntity) = taskDao.updateTask(task)
    suspend fun deleteTask(task: TaskEntity) = taskDao.deleteTask(task)

    suspend fun addCategory(name: String): Long = categoryDao.insertCategory(CategoryEntity(name = name))
    suspend fun deleteCategory(category: CategoryEntity) = categoryDao.deleteCategory(category)

    suspend fun getAllNotesOnce(): List<NoteEntity> = noteDao.getAllNotesOnce()
    suspend fun getAllTasksOnce(): List<TaskEntity> = taskDao.getAllTasksOnce()
    suspend fun getAllCategoriesOnce(): List<CategoryEntity> = categoryDao.getAllCategoriesOnce()
}
