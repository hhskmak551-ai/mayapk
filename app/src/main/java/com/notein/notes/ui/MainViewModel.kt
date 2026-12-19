package com.notein.notes.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.notein.notes.data.backup.BackupInspection
import com.notein.notes.data.backup.BackupManager
import com.notein.notes.data.backup.ExportFormat
import com.notein.notes.data.backup.ImportExportManager
import com.notein.notes.data.backup.NoteinBackupPackage
import com.notein.notes.data.backup.RestoreMode
import com.notein.notes.data.local.NoteinDatabase
import com.notein.notes.data.model.NoteEntity
import com.notein.notes.data.model.TaskEntity
import com.notein.notes.data.preferences.AppSettings
import com.notein.notes.data.preferences.SettingsRepository
import com.notein.notes.data.preferences.SortOrder
import com.notein.notes.data.repository.NoteinRepository
import com.notein.notes.security.CryptoManager
import com.notein.notes.work.TaskReminderWorker
import com.notein.notes.work.TrashCleanupWorker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = NoteinDatabase.getInstance(application)
    val settingsRepository = SettingsRepository(application)
    val repository = NoteinRepository(db)
    val backupManager = BackupManager(application, db, settingsRepository)
    val importExportManager = ImportExportManager(application, db)

    val settings: StateFlow<AppSettings> = settingsRepository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    val hasPin: StateFlow<Boolean> = settingsRepository.hasPinFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val activeNotes: StateFlow<List<NoteEntity>> = combine(
        repository.observeActiveNotes(),
        settings
    ) { notes, s -> sortNotes(notes, s.defaultSortOrder) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val favoriteNotes: StateFlow<List<NoteEntity>> = combine(
        repository.observeFavoriteNotes(),
        settings
    ) { notes, s -> sortNotes(notes, s.defaultSortOrder) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val archivedNotes: StateFlow<List<NoteEntity>> = combine(
        repository.observeArchivedNotes(),
        settings
    ) { notes, s -> sortNotes(notes, s.defaultSortOrder) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val deletedNotes: StateFlow<List<NoteEntity>> = repository.observeDeletedNotes()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val tasks: StateFlow<List<TaskEntity>> = repository.observeTasks()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val categories = repository.observeCategories()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _unlockedNoteIds = MutableStateFlow<Set<Long>>(emptySet())
    val unlockedNoteIds: StateFlow<Set<Long>> = _unlockedNoteIds.asStateFlow()

    private val _appUnlocked = MutableStateFlow(false)
    val appUnlocked: StateFlow<Boolean> = _appUnlocked.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val settingsMutex = Mutex()

    init {
        TrashCleanupWorker.schedulePeriodic(application)
        viewModelScope.launch {
            repository.cleanupOldTrash(settings.value.trashAutoCleanupDays)
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun postMessage(msg: String) {
        _statusMessage.value = msg
    }

    fun markAppUnlocked() {
        _appUnlocked.value = true
    }

    fun markNoteUnlocked(noteId: Long) {
        _unlockedNoteIds.value = _unlockedNoteIds.value + noteId
    }

    fun lockAllSessionNotes() {
        if (settings.value.autoLockEnabled) {
            _unlockedNoteIds.value = emptySet()
            if (settings.value.appLockEnabled) {
                _appUnlocked.value = false
            }
        }
    }

    private fun sortNotes(notes: List<NoteEntity>, order: SortOrder): List<NoteEntity> {
        return when (order) {
            SortOrder.UPDATED_DESC -> notes.sortedByDescending { it.updatedAt }
            SortOrder.CREATED_DESC -> notes.sortedByDescending { it.createdAt }
            SortOrder.TITLE_ASC -> notes.sortedBy { it.title.lowercase() }
        }
    }

    fun updateSettings(transform: (AppSettings) -> AppSettings) {
        viewModelScope.launch {
            settingsMutex.withLock {
                val before = settingsRepository.settingsFlow.first()
                val next = transform(before)
                // Enabling the app-wide lock while the app is already open should not
                // immediately lock the user out; the next backgrounding will lock it.
                if (next.appLockEnabled && !before.appLockEnabled) {
                    _appUnlocked.value = true
                }
                settingsRepository.saveFullSettings(next)
            }
        }
    }

    suspend fun verifyPin(pin: String): Boolean {
        val record = settingsRepository.getPinRecord() ?: return false
        return withContext(Dispatchers.Default) {
            CryptoManager.verifyPin(pin, record.first, record.second)
        }
    }

    fun saveNewPin(pin: String, onSaved: (() -> Unit)? = null) {
        viewModelScope.launch {
            val (hash, salt) = withContext(Dispatchers.Default) { CryptoManager.createPinHash(pin) }
            settingsRepository.savePinRecord(hash, salt)
            onSaved?.invoke()
        }
    }

    suspend fun saveNote(
        id: Long?,
        title: String,
        content: String,
        category: String = "عام",
        isLocked: Boolean = false
    ): Long {
        return repository.saveNote(
            id = id,
            title = title.trim(),
            plainContent = content,
            category = category,
            isLocked = isLocked
        )
    }

    fun toggleFavorite(note: NoteEntity) {
        viewModelScope.launch { repository.toggleFavorite(note) }
    }

    fun toggleImportant(note: NoteEntity) {
        viewModelScope.launch { repository.toggleImportant(note) }
    }

    fun toggleArchive(note: NoteEntity) {
        viewModelScope.launch { repository.toggleArchive(note) }
    }

    fun setNoteLocked(note: NoteEntity, lock: Boolean) {
        viewModelScope.launch {
            repository.setNoteLocked(note, lock)
            if (lock) {
                _unlockedNoteIds.value = _unlockedNoteIds.value - note.id
            } else {
                _unlockedNoteIds.value = _unlockedNoteIds.value + note.id
            }
        }
    }

    fun moveToTrash(note: NoteEntity) {
        viewModelScope.launch { repository.moveToTrash(note) }
    }

    fun duplicateNote(note: NoteEntity, suffix: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.duplicateNote(note, suffix)
            onDone()
        }
    }

    fun restoreFromTrash(note: NoteEntity) {
        viewModelScope.launch { repository.restoreFromTrash(note) }
    }

    fun deletePermanently(note: NoteEntity) {
        viewModelScope.launch { repository.deletePermanently(note) }
    }

    fun restoreAllFromTrash() {
        viewModelScope.launch { repository.restoreAllFromTrash() }
    }

    fun emptyTrash() {
        viewModelScope.launch { repository.emptyTrash() }
    }

    fun saveTask(task: TaskEntity) {
        viewModelScope.launch {
            val id = repository.saveTask(task)
            val savedId = if (task.id > 0L) task.id else id
            if (task.reminderEnabled && task.dueDateMillis != null && !task.isCompleted) {
                TaskReminderWorker.schedule(
                    getApplication(),
                    savedId,
                    task.title,
                    task.description,
                    task.dueDateMillis
                )
            } else {
                TaskReminderWorker.cancel(getApplication(), savedId)
            }
        }
    }

    fun toggleTaskCompleted(task: TaskEntity) {
        viewModelScope.launch {
            val updated = task.copy(isCompleted = !task.isCompleted, updatedAt = System.currentTimeMillis())
            repository.updateTask(updated)
            if (updated.isCompleted) {
                TaskReminderWorker.cancel(getApplication(), updated.id)
            }
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            TaskReminderWorker.cancel(getApplication(), task.id)
            repository.deleteTask(task)
        }
    }

    fun createBackup(uri: Uri, asZip: Boolean = false, onComplete: (Result<BackupInspection>) -> Unit) {
        viewModelScope.launch {
            val result = backupManager.writeBackupToUri(uri, asZip)
            onComplete(result)
        }
    }

    fun inspectBackup(uri: Uri, onComplete: (Result<BackupInspection>) -> Unit) {
        viewModelScope.launch {
            val result = backupManager.inspectBackupUri(uri)
            onComplete(result)
        }
    }

    fun restoreBackup(pkg: NoteinBackupPackage, mode: RestoreMode, onComplete: (Result<Int>) -> Unit) {
        viewModelScope.launch {
            val result = backupManager.restoreBackup(pkg, mode)
            onComplete(result)
        }
    }

    fun exportNotes(notes: List<NoteEntity>, format: ExportFormat, uri: Uri, onComplete: (Result<Int>) -> Unit) {
        viewModelScope.launch {
            val result = importExportManager.exportNotesToUri(notes, format, uri)
            onComplete(result)
        }
    }

    fun importNotes(uri: Uri, fileNameHint: String?, onComplete: (Result<Int>) -> Unit) {
        viewModelScope.launch {
            val result = importExportManager.importFromUri(uri, fileNameHint)
            onComplete(result)
        }
    }
}
