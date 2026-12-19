package com.notein.notes.ui

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.fragment.app.FragmentActivity
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.notein.notes.data.backup.ExportFormat
import com.notein.notes.data.model.NoteEntity
import com.notein.notes.data.preferences.DefaultNoteBehavior
import com.notein.notes.security.BiometricHelper
import com.notein.notes.ui.components.BottomNavTab
import com.notein.notes.ui.components.GlowingCard
import com.notein.notes.ui.components.GlowingDialog
import com.notein.notes.ui.components.GlowingPrimaryButton
import com.notein.notes.ui.components.NoteinBottomBar
import com.notein.notes.ui.components.PinDialog
import com.notein.notes.ui.screens.AboutScreen
import com.notein.notes.ui.screens.ArchiveScreen
import com.notein.notes.ui.screens.BackupScreen
import com.notein.notes.ui.screens.ColorSelectionScreen
import com.notein.notes.ui.screens.FavoritesScreen
import com.notein.notes.ui.screens.HomeScreen
import com.notein.notes.ui.screens.NoteEditorScreen
import com.notein.notes.ui.screens.NoteViewScreen
import com.notein.notes.ui.screens.SearchScreen
import com.notein.notes.ui.screens.SettingsScreen
import com.notein.notes.ui.screens.SplashScreen
import com.notein.notes.ui.screens.TasksScreen
import com.notein.notes.ui.screens.TrashScreen
import com.notein.notes.ui.theme.LocalNoteinTheme
import com.notein.notes.ui.theme.LocalStrings
import com.notein.notes.ui.theme.NoteinTheme
import kotlinx.coroutines.launch

private object Routes {
    const val SPLASH = "splash"
    const val HOME = "home"
    const val ARCHIVE = "archive"
    const val TASKS = "tasks"
    const val FAVORITES = "favorites"
    const val SETTINGS = "settings"
    const val SEARCH = "search"
    const val TRASH = "trash"
    const val COLORS = "colors"
    const val BACKUP = "backup"
    const val ABOUT = "about"
    const val EDITOR = "editor/{noteId}"
    const val VIEW = "view/{noteId}"

    fun editor(noteId: Long = 0L) = "editor/$noteId"
    fun view(noteId: Long) = "view/$noteId"
}

private enum class PinFlowStep { VERIFY_OLD, NEW, CONFIRM }

@Composable
fun NoteinApp(viewModel: MainViewModel) {
    val settings by viewModel.settings.collectAsState()
    val hasPin by viewModel.hasPin.collectAsState()
    val activeNotes by viewModel.activeNotes.collectAsState()
    val favoriteNotes by viewModel.favoriteNotes.collectAsState()
    val archivedNotes by viewModel.archivedNotes.collectAsState()
    val deletedNotes by viewModel.deletedNotes.collectAsState()
    val tasks by viewModel.tasks.collectAsState()
    val unlockedNoteIds by viewModel.unlockedNoteIds.collectAsState()
    val appUnlocked by viewModel.appUnlocked.collectAsState()
    val statusMessage by viewModel.statusMessage.collectAsState()

    NoteinTheme(settings = settings) {
        val theme = LocalNoteinTheme.current
        val strings = LocalStrings.current
        val context = LocalContext.current
        val activity = context as? FragmentActivity
        val scope = rememberCoroutineScope()
        val navController = rememberNavController()
        val snackbarHostState = remember { SnackbarHostState() }
        val view = LocalView.current

        // Keep system bar icons readable in both dark and light themes.
        SideEffect {
            if (!view.isInEditMode) {
                val window = (view.context as? Activity)?.window
                if (window != null) {
                    val controller = WindowCompat.getInsetsController(window, view)
                    controller.isAppearanceLightStatusBars = !theme.isDark
                    controller.isAppearanceLightNavigationBars = !theme.isDark
                }
            }
        }

        var pendingUnlockAction by remember { mutableStateOf<((NoteEntity) -> Unit)?>(null) }
        var pendingLockedNote by remember { mutableStateOf<NoteEntity?>(null) }
        var unlockAttempt by remember { mutableIntStateOf(0) }
        var appLockAttempt by remember { mutableIntStateOf(0) }
        var pinError by remember { mutableStateOf<String?>(null) }

        var pinFlowStep by remember { mutableStateOf<PinFlowStep?>(null) }
        var newPinFirst by remember { mutableStateOf<String?>(null) }
        var pinFlowNonce by remember { mutableIntStateOf(0) }
        var pinAfterCreate by remember { mutableStateOf<(() -> Unit)?>(null) }

        var noteToExport by remember { mutableStateOf<NoteEntity?>(null) }
        var noteExportFormat by remember { mutableStateOf(ExportFormat.TXT) }

        val singleExportLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.CreateDocument("*/*")
        ) { uri ->
            val target = noteToExport
            if (uri != null && target != null) {
                viewModel.exportNotes(listOf(target), noteExportFormat, uri) { res ->
                    res.onSuccess {
                        viewModel.postMessage(String.format(strings.exportedCount, 1))
                    }.onFailure {
                        viewModel.postMessage(it.localizedMessage ?: "Export error")
                    }
                }
            }
            noteToExport = null
        }

        LaunchedEffect(statusMessage) {
            statusMessage?.let {
                snackbarHostState.showSnackbar(it)
                viewModel.clearStatusMessage()
            }
        }

        fun requestPinCreation(afterCreate: (() -> Unit)? = null) {
            pinAfterCreate = afterCreate
            newPinFirst = null
            pinError = null
            pinFlowNonce++
            pinFlowStep = PinFlowStep.NEW
        }

        fun requestPinChange(afterCreate: (() -> Unit)? = null) {
            pinAfterCreate = afterCreate
            newPinFirst = null
            pinError = null
            pinFlowNonce++
            pinFlowStep = if (hasPin) PinFlowStep.VERIFY_OLD else PinFlowStep.NEW
        }

        fun shareNote(note: NoteEntity) {
            val body = viewModel.repository.decryptNoteContentIfLocked(note)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, note.title)
                putExtra(Intent.EXTRA_TEXT, "${note.title}\n\n$body")
            }
            context.startActivity(Intent.createChooser(intent, strings.actionShare))
        }

        fun copyNote(note: NoteEntity) {
            val body = viewModel.repository.decryptNoteContentIfLocked(note)
            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText(note.title, "${note.title}\n\n$body"))
            viewModel.postMessage(strings.copiedMessage)
        }

        fun requireNoteUnlock(note: NoteEntity, onUnlocked: (NoteEntity) -> Unit) {
            if (!note.isLocked || unlockedNoteIds.contains(note.id)) {
                onUnlocked(note)
                return
            }
            if (!hasPin) {
                requestPinCreation {
                    viewModel.markNoteUnlocked(note.id)
                    onUnlocked(note)
                }
                return
            }
            pendingLockedNote = note
            pendingUnlockAction = onUnlocked
            unlockAttempt++
            pinError = null
        }

        fun lockOrUnlockNote(note: NoteEntity) {
            if (!note.isLocked) {
                if (!hasPin) {
                    requestPinCreation { viewModel.setNoteLocked(note, true) }
                } else {
                    viewModel.setNoteLocked(note, true)
                }
            } else {
                requireNoteUnlock(note) { viewModel.setNoteLocked(it, false) }
            }
        }

        fun openNoteSmart(note: NoteEntity) {
            requireNoteUnlock(note) { unlocked ->
                if (settings.defaultNoteBehavior == DefaultNoteBehavior.OPEN_EDITOR) {
                    navController.navigate(Routes.editor(unlocked.id))
                } else {
                    navController.navigate(Routes.view(unlocked.id))
                }
            }
        }

        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route

        val currentTab = when (currentRoute) {
            Routes.HOME -> BottomNavTab.NOTES
            Routes.ARCHIVE -> BottomNavTab.ARCHIVE
            Routes.TASKS -> BottomNavTab.TASKS
            Routes.FAVORITES -> BottomNavTab.FAVORITES
            Routes.SETTINGS -> BottomNavTab.SETTINGS
            else -> null
        }

        Scaffold(
            containerColor = theme.background,
            snackbarHost = {
                SnackbarHost(snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = theme.cardBackground,
                        contentColor = theme.accent
                    )
                }
            },
            bottomBar = {
                if (currentTab != null) {
                    NoteinBottomBar(
                        currentTab = currentTab,
                        onSelectTab = { tab ->
                            val targetRoute = when (tab) {
                                BottomNavTab.NOTES -> Routes.HOME
                                BottomNavTab.ARCHIVE -> Routes.ARCHIVE
                                BottomNavTab.TASKS -> Routes.TASKS
                                BottomNavTab.FAVORITES -> Routes.FAVORITES
                                BottomNavTab.SETTINGS -> Routes.SETTINGS
                            }
                            if (currentRoute != targetRoute) {
                                navController.navigate(targetRoute) {
                                    popUpTo(Routes.HOME) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    )
                }
            }
        ) { _ ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(theme.background)
            ) {
                NavHost(
                    navController = navController,
                    startDestination = Routes.SPLASH,
                    enterTransition = {
                        fadeIn(tween(240)) + slideInHorizontally(tween(260)) { it / 16 }
                    },
                    exitTransition = { fadeOut(tween(180)) },
                    popEnterTransition = { fadeIn(tween(240)) },
                    popExitTransition = {
                        fadeOut(tween(180)) + slideOutHorizontally(tween(220)) { it / 16 }
                    }
                ) {
                    composable(Routes.SPLASH) {
                        SplashScreen(
                            onFinished = {
                                navController.navigate(Routes.HOME) {
                                    popUpTo(Routes.SPLASH) { inclusive = true }
                                }
                            }
                        )
                    }

                    composable(Routes.HOME) {
                        HomeScreen(
                            activeNotes = activeNotes,
                            favoriteNotes = favoriteNotes,
                            archivedNotes = archivedNotes,
                            sortOrder = settings.defaultSortOrder,
                            onChangeSortOrder = { order ->
                                viewModel.updateSettings { it.copy(defaultSortOrder = order) }
                            },
                            showNotePreview = settings.showNotePreview,
                            onOpenSearch = { navController.navigate(Routes.SEARCH) },
                            onOpenTrash = { navController.navigate(Routes.TRASH) },
                            onOpenColors = { navController.navigate(Routes.COLORS) },
                            onOpenBackup = { navController.navigate(Routes.BACKUP) },
                            onCreateNote = { navController.navigate(Routes.editor(0L)) },
                            onNoteClick = { note -> openNoteSmart(note) },
                            onEditNote = { note ->
                                requireNoteUnlock(note) { navController.navigate(Routes.editor(it.id)) }
                            },
                            onToggleFavorite = { viewModel.toggleFavorite(it) },
                            onToggleLock = { note -> lockOrUnlockNote(note) },
                            onToggleImportant = { viewModel.toggleImportant(it) },
                            onToggleArchive = { viewModel.toggleArchive(it) },
                            onShareNote = { note ->
                                requireNoteUnlock(note) { shareNote(it) }
                            },
                            onDeleteNote = { viewModel.moveToTrash(it) }
                        )
                    }

                    composable(Routes.ARCHIVE) {
                        ArchiveScreen(
                            archivedNotes = archivedNotes,
                            unlockedNoteIds = unlockedNoteIds,
                            showNotePreview = settings.showNotePreview,
                            onNoteClick = { openNoteSmart(it) },
                            onEditNote = { note ->
                                requireNoteUnlock(note) { navController.navigate(Routes.editor(it.id)) }
                            },
                            onToggleFavorite = { viewModel.toggleFavorite(it) },
                            onToggleLock = { note -> lockOrUnlockNote(note) },
                            onToggleImportant = { viewModel.toggleImportant(it) },
                            onRestoreArchive = { viewModel.toggleArchive(it) },
                            onShareNote = { note -> requireNoteUnlock(note) { shareNote(it) } },
                            onDeleteNote = { viewModel.moveToTrash(it) }
                        )
                    }

                    composable(Routes.FAVORITES) {
                        FavoritesScreen(
                            favoriteNotes = favoriteNotes,
                            unlockedNoteIds = unlockedNoteIds,
                            showNotePreview = settings.showNotePreview,
                            onNoteClick = { openNoteSmart(it) },
                            onEditNote = { note ->
                                requireNoteUnlock(note) { navController.navigate(Routes.editor(it.id)) }
                            },
                            onToggleFavorite = { viewModel.toggleFavorite(it) },
                            onToggleLock = { note -> lockOrUnlockNote(note) },
                            onToggleImportant = { viewModel.toggleImportant(it) },
                            onToggleArchive = { viewModel.toggleArchive(it) },
                            onShareNote = { note -> requireNoteUnlock(note) { shareNote(it) } },
                            onDeleteNote = { viewModel.moveToTrash(it) }
                        )
                    }

                    composable(Routes.TASKS) {
                        TasksScreen(
                            tasks = tasks,
                            onSaveTask = { viewModel.saveTask(it) },
                            onToggleCompleted = { viewModel.toggleTaskCompleted(it) },
                            onDeleteTask = { viewModel.deleteTask(it) }
                        )
                    }

                    composable(Routes.SETTINGS) {
                        SettingsScreen(
                            settings = settings,
                            hasPin = hasPin,
                            allNotes = activeNotes + archivedNotes,
                            onUpdateSettings = { viewModel.updateSettings(it) },
                            onOpenColorSelection = { navController.navigate(Routes.COLORS) },
                            onOpenBackup = { navController.navigate(Routes.BACKUP) },
                            onOpenTrash = { navController.navigate(Routes.TRASH) },
                            onOpenAbout = { navController.navigate(Routes.ABOUT) },
                            onRequestCreateOrChangePin = { enableAppLockAfterCreate ->
                                val afterCreate: (() -> Unit)? = if (enableAppLockAfterCreate) {
                                    { viewModel.updateSettings { it.copy(appLockEnabled = true) } }
                                } else null
                                if (hasPin) requestPinChange(afterCreate) else requestPinCreation(afterCreate)
                            },
                            onExportNotes = { notes, format, uri ->
                                viewModel.exportNotes(notes, format, uri) { res ->
                                    res.onSuccess { count ->
                                        viewModel.postMessage(String.format(strings.exportedCount, count))
                                    }.onFailure { err ->
                                        viewModel.postMessage(err.localizedMessage ?: "Export error")
                                    }
                                }
                            },
                            onImportFile = { uri, hint ->
                                viewModel.importNotes(uri, hint) { res ->
                                    res.onSuccess { count ->
                                        viewModel.postMessage(String.format(strings.importedCount, count))
                                    }.onFailure { err ->
                                        viewModel.postMessage(err.localizedMessage ?: "Import error")
                                    }
                                }
                            },
                            onShowMessage = { viewModel.postMessage(it) }
                        )
                    }

                    composable(Routes.SEARCH) {
                        SearchScreen(
                            notes = activeNotes + archivedNotes,
                            tasks = tasks,
                            unlockedNoteIds = unlockedNoteIds,
                            showNotePreview = settings.showNotePreview,
                            onBack = { navController.popBackStack() },
                            onNoteClick = { openNoteSmart(it) },
                            onEditNote = { note ->
                                requireNoteUnlock(note) { navController.navigate(Routes.editor(it.id)) }
                            },
                            onToggleFavorite = { viewModel.toggleFavorite(it) },
                            onToggleLock = { note -> lockOrUnlockNote(note) },
                            onToggleImportant = { viewModel.toggleImportant(it) },
                            onToggleArchive = { viewModel.toggleArchive(it) },
                            onShareNote = { note -> requireNoteUnlock(note) { shareNote(it) } },
                            onDeleteNote = { viewModel.moveToTrash(it) }
                        )
                    }

                    composable(Routes.TRASH) {
                        TrashScreen(
                            deletedNotes = deletedNotes,
                            autoCleanupDays = settings.trashAutoCleanupDays,
                            onUpdateAutoCleanupDays = { d ->
                                viewModel.updateSettings { it.copy(trashAutoCleanupDays = d) }
                            },
                            onRestoreNote = { viewModel.restoreFromTrash(it) },
                            onDeletePermanently = { viewModel.deletePermanently(it) },
                            onRestoreAll = { viewModel.restoreAllFromTrash() },
                            onDeleteAll = { viewModel.emptyTrash() },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(Routes.COLORS) {
                        ColorSelectionScreen(
                            settings = settings,
                            onApplyColor = { preset, argb ->
                                viewModel.updateSettings {
                                    it.copy(borderColorPreset = preset, customBorderColorArgb = argb)
                                }
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(Routes.BACKUP) {
                        BackupScreen(
                            settings = settings,
                            onCreateBackup = { uri, asZip, cb -> viewModel.createBackup(uri, asZip, cb) },
                            onInspectBackup = { uri, cb -> viewModel.inspectBackup(uri, cb) },
                            onRestoreBackup = { pkg, mode, cb -> viewModel.restoreBackup(pkg, mode, cb) },
                            onShowMessage = { viewModel.postMessage(it) },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(Routes.ABOUT) {
                        AboutScreen(
                            language = settings.language,
                            onShowMessage = { viewModel.postMessage(it) },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = Routes.EDITOR,
                        arguments = listOf(navArgument("noteId") { type = NavType.LongType })
                    ) { entry ->
                        val noteId = entry.arguments?.getLong("noteId") ?: 0L
                        var existingNote by remember(noteId) { mutableStateOf<NoteEntity?>(null) }
                        var noteFetched by remember(noteId) { mutableStateOf(noteId == 0L) }
                        var plainBody by remember(noteId) { mutableStateOf("") }
                        var bodyLoaded by remember(noteId) { mutableStateOf(noteId == 0L) }
                        val isUnlockedNow = noteId == 0L || unlockedNoteIds.contains(noteId)

                        LaunchedEffect(noteId, isUnlockedNow) {
                            if (noteId > 0L) {
                                val n = viewModel.repository.getNoteById(noteId)
                                existingNote = n
                                noteFetched = true
                                if (n == null) {
                                    bodyLoaded = true
                                } else if (!n.isLocked || unlockedNoteIds.contains(noteId)) {
                                    plainBody = viewModel.repository.decryptNoteContentIfLocked(n)
                                    bodyLoaded = true
                                } else {
                                    bodyLoaded = false
                                }
                            } else {
                                noteFetched = true
                                bodyLoaded = true
                            }
                        }

                        val n = existingNote
                        val needsGate = noteId > 0L && noteFetched && n != null && n.isLocked && !isUnlockedNow
                        if (needsGate && n != null) {
                            LaunchedEffect(n.id, isUnlockedNow) { requireNoteUnlock(n) {} }
                            LockedNoteGate(
                                note = n,
                                onBack = { navController.popBackStack() },
                                onUnlock = { requireNoteUnlock(n) {} }
                            )
                        } else if (noteId > 0L && noteFetched && n == null) {
                            LaunchedEffect(noteId) { navController.popBackStack() }
                            Box(Modifier.fillMaxSize().background(theme.background))
                        } else if (!noteFetched || !bodyLoaded) {
                            LoadingPane()
                        } else {
                            NoteEditorScreen(
                                initialNoteId = if (noteId > 0L) noteId else null,
                                initialTitle = n?.title ?: "",
                                initialContent = plainBody,
                                isLocked = n?.isLocked ?: false,
                                autoSaveEnabled = settings.autoSaveEnabled,
                                onSave = { id, t, c, locked ->
                                    viewModel.saveNote(id = id, title = t, content = c, isLocked = locked)
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }

                    composable(
                        route = Routes.VIEW,
                        arguments = listOf(navArgument("noteId") { type = NavType.LongType })
                    ) { entry ->
                        val noteId = entry.arguments?.getLong("noteId") ?: 0L
                        val noteFlow = remember(noteId) { viewModel.repository.observeNoteById(noteId) }
                        val note by noteFlow.collectAsState(initial = null)
                        val n = note

                        if (n == null) {
                            LoadingPane()
                        } else {
                            val isUnlockedNow = !n.isLocked || unlockedNoteIds.contains(n.id)
                            if (!isUnlockedNow) {
                                LaunchedEffect(n.id, n.isLocked, isUnlockedNow) { requireNoteUnlock(n) {} }
                                LockedNoteGate(
                                    note = n,
                                    onBack = { navController.popBackStack() },
                                    onUnlock = { requireNoteUnlock(n) {} }
                                )
                            } else {
                                val decrypted = remember(n.content, n.isLocked) {
                                    viewModel.repository.decryptNoteContentIfLocked(n)
                                }
                                NoteViewScreen(
                                    note = n,
                                    decryptedContent = decrypted,
                                    onBack = { navController.popBackStack() },
                                    onEdit = {
                                        requireNoteUnlock(n) { navController.navigate(Routes.editor(it.id)) }
                                    },
                                    onShare = { shareNote(n) },
                                    onCopy = { copyNote(n) },
                                    onExport = { noteToExport = n },
                                    onToggleLock = {
                                        if (n.isLocked) {
                                            // Note is unlocked for this session: turn the lock off permanently.
                                            viewModel.setNoteLocked(n, false)
                                        } else if (!hasPin) {
                                            requestPinCreation {
                                                viewModel.setNoteLocked(n, true)
                                                navController.popBackStack()
                                            }
                                        } else {
                                            viewModel.setNoteLocked(n, true)
                                            navController.popBackStack()
                                        }
                                    },
                                    onToggleFavorite = { viewModel.toggleFavorite(n) },
                                    onToggleImportant = { viewModel.toggleImportant(n) },
                                    onToggleArchive = { viewModel.toggleArchive(n) },
                                    onDuplicate = {
                                        viewModel.duplicateNote(n, strings.duplicateSuffix) {
                                            viewModel.postMessage(strings.duplicatedMessage)
                                        }
                                    },
                                    onDelete = {
                                        viewModel.moveToTrash(n)
                                        navController.popBackStack()
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // App-wide lock gate
        if (settings.appLockEnabled && hasPin && !appUnlocked &&
            currentRoute != null && currentRoute != Routes.SPLASH
        ) {
            key(appLockAttempt) {
                PinDialog(
                    title = strings.appLock,
                    showBiometricButton = settings.biometricEnabled && activity != null && BiometricHelper.isBiometricAvailable(activity),
                    onBiometricClick = {
                        if (activity != null) {
                            BiometricHelper.authenticate(
                                activity = activity,
                                title = strings.appTitle,
                                subtitle = strings.useBiometric,
                                negativeButtonText = strings.cancel,
                                onSuccess = {
                                    pinError = null
                                    viewModel.markAppUnlocked()
                                },
                                onError = { err ->
                                    pinError = err
                                    appLockAttempt++
                                }
                            )
                        }
                    },
                    errorMessage = pinError,
                    onDismiss = {},
                    onSubmit = { pin ->
                        scope.launch {
                            if (viewModel.verifyPin(pin)) {
                                pinError = null
                                viewModel.markAppUnlocked()
                            } else {
                                pinError = strings.wrongPin
                                appLockAttempt++
                            }
                        }
                    }
                )
            }
        }

        // Individual note unlock dialog
        pendingLockedNote?.let { targetNote ->
            key(targetNote.id, unlockAttempt) {
                PinDialog(
                    title = strings.actionUnlock,
                    showBiometricButton = settings.biometricEnabled && activity != null && BiometricHelper.isBiometricAvailable(activity),
                    onBiometricClick = {
                        if (activity != null) {
                            BiometricHelper.authenticate(
                                activity = activity,
                                title = targetNote.title.ifBlank { strings.appTitle },
                                subtitle = strings.useBiometric,
                                negativeButtonText = strings.cancel,
                                onSuccess = {
                                    pinError = null
                                    viewModel.markNoteUnlocked(targetNote.id)
                                    val action = pendingUnlockAction
                                    pendingLockedNote = null
                                    pendingUnlockAction = null
                                    action?.invoke(targetNote)
                                },
                                onError = { err ->
                                    pinError = err
                                    unlockAttempt++
                                }
                            )
                        }
                    },
                    errorMessage = pinError,
                    onDismiss = {
                        pendingLockedNote = null
                        pendingUnlockAction = null
                        pinError = null
                    },
                    onSubmit = { pin ->
                        scope.launch {
                            if (viewModel.verifyPin(pin)) {
                                pinError = null
                                viewModel.markNoteUnlocked(targetNote.id)
                                val action = pendingUnlockAction
                                pendingLockedNote = null
                                pendingUnlockAction = null
                                action?.invoke(targetNote)
                            } else {
                                pinError = strings.wrongPin
                                unlockAttempt++
                            }
                        }
                    }
                )
            }
        }

        // Create / verify / change PIN flow
        pinFlowStep?.let { step ->
            val title = when (step) {
                PinFlowStep.VERIFY_OLD -> strings.changePin
                PinFlowStep.NEW -> strings.enterPin
                PinFlowStep.CONFIRM -> strings.confirmPin
            }
            key(step, pinFlowNonce) {
                PinDialog(
                    title = title,
                    errorMessage = pinError,
                    onDismiss = {
                        pinFlowStep = null
                        newPinFirst = null
                        pinError = null
                        pinAfterCreate = null
                    },
                    onSubmit = { pin ->
                        when (step) {
                            PinFlowStep.VERIFY_OLD -> {
                                scope.launch {
                                    if (viewModel.verifyPin(pin)) {
                                        pinError = null
                                        newPinFirst = null
                                        pinFlowNonce++
                                        pinFlowStep = PinFlowStep.NEW
                                    } else {
                                        pinError = strings.wrongPin
                                        pinFlowNonce++
                                    }
                                }
                            }

                            PinFlowStep.NEW -> {
                                newPinFirst = pin
                                pinError = null
                                pinFlowNonce++
                                pinFlowStep = PinFlowStep.CONFIRM
                            }

                            PinFlowStep.CONFIRM -> {
                                if (newPinFirst == pin) {
                                    val action = pinAfterCreate
                                    pinFlowStep = null
                                    newPinFirst = null
                                    pinAfterCreate = null
                                    pinError = null
                                    viewModel.saveNewPin(pin) {
                                        action?.invoke()
                                        viewModel.postMessage(strings.pinSaved)
                                    }
                                } else {
                                    newPinFirst = null
                                    pinError = strings.pinMismatch
                                    pinFlowNonce++
                                    pinFlowStep = PinFlowStep.NEW
                                }
                            }
                        }
                    }
                )
            }
        }

        // Single-note export format dialog
        noteToExport?.let { target ->
            GlowingDialog(
                onDismiss = { noteToExport = null },
                title = strings.actionExport
            ) {
                ExportFormat.entries.forEach { format ->
                    GlowingPrimaryButton(
                        text = format.name,
                        onClick = {
                            noteExportFormat = format
                            val safeName = target.title.ifBlank { "note" }
                                .replace(Regex("[^a-zA-Z0-9\\u0600-\\u06FF_-]"), "_")
                            singleExportLauncher.launch("$safeName.${format.extension}")
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun LoadingPane() {
    val theme = LocalNoteinTheme.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = theme.accent)
    }
}

@Composable
private fun LockedNoteGate(
    note: NoteEntity,
    onBack: () -> Unit,
    onUnlock: () -> Unit
) {
    val theme = LocalNoteinTheme.current
    val strings = LocalStrings.current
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
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, null, tint = theme.accent)
            }
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            GlowingCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(24.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = theme.accent,
                        modifier = Modifier.size(54.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = note.title.ifBlank { strings.newNote },
                        style = MaterialTheme.typography.titleLarge,
                        color = theme.accent,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = strings.lockedGateBody,
                        style = MaterialTheme.typography.bodyMedium,
                        color = theme.textSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(18.dp))
                    GlowingPrimaryButton(
                        text = strings.unlockAction,
                        icon = Icons.Rounded.LockOpen,
                        onClick = onUnlock,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
