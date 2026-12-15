package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.host.HostManagerScreen
import com.example.ui.os.VirtualPhoneShell
import com.example.ui.theme.DroidPodTheme
import com.example.viewmodel.DroidPodViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: DroidPodViewModel = viewModel()
            val phones by vm.virtualPhones.collectAsStateWithLifecycle()
            val telemetry by vm.hostTelemetry.collectAsStateWithLifecycle()
            val activeVm by vm.activeVm.collectAsStateWithLifecycle()
            val isBooting by vm.isBooting.collectAsStateWithLifecycle()
            val isLocked by vm.isLocked.collectAsStateWithLifecycle()
            val isQuickSettingsOpen by vm.isQuickSettingsOpen.collectAsStateWithLifecycle()
            val isAppDrawerOpen by vm.isAppDrawerOpen.collectAsStateWithLifecycle()
            val isRecentsOpen by vm.isRecentsOpen.collectAsStateWithLifecycle()
            val isDndEnabled by vm.isDndEnabled.collectAsStateWithLifecycle()
            val activeApp by vm.activeApp.collectAsStateWithLifecycle()
            val recentApps by vm.recentApps.collectAsStateWithLifecycle()
            val browserInitialUrl by vm.browserInitialUrl.collectAsStateWithLifecycle()
            val notes by vm.activeNotes.collectAsStateWithLifecycle()
            val allFiles by vm.activeAllFiles.collectAsStateWithLifecycle()
            val bookmarks by vm.activeBookmarks.collectAsStateWithLifecycle()
            val photos by vm.activePhotos.collectAsStateWithLifecycle()
            val terminalCwd by vm.terminalCwd.collectAsStateWithLifecycle()
            val terminalLines by vm.terminalLines.collectAsStateWithLifecycle()

            DroidPodTheme(darkTheme = true) {
                Crossfade(targetState = activeVm, label = "host_to_vm_crossfade") { launchedVm ->
                    if (launchedVm == null) {
                        HostManagerScreen(
                            phones = phones,
                            telemetry = telemetry,
                            onLaunchVm = vm::launchVm,
                            onCreateVm = vm::createAndLaunchVm,
                            onDeleteVm = vm::deleteVm,
                            onRefreshTelemetry = vm::refreshTelemetry
                        )
                    } else {
                        VirtualPhoneShell(
                            vm = launchedVm,
                            telemetry = telemetry,
                            isBooting = isBooting,
                            isLocked = isLocked,
                            isQuickSettingsOpen = isQuickSettingsOpen,
                            isAppDrawerOpen = isAppDrawerOpen,
                            isRecentsOpen = isRecentsOpen,
                            isDndEnabled = isDndEnabled,
                            activeApp = activeApp,
                            recentApps = recentApps,
                            browserInitialUrl = browserInitialUrl,
                            notes = notes,
                            allFiles = allFiles,
                            bookmarks = bookmarks,
                            photos = photos,
                            terminalCwd = terminalCwd,
                            terminalLines = terminalLines,
                            onUnlock = vm::unlockVm,
                            onLock = vm::lockVm,
                            onSetQuickSettings = vm::setQuickSettingsOpen,
                            onSetAppDrawer = vm::setAppDrawerOpen,
                            onSetRecents = vm::setRecentsOpen,
                            onToggleDnd = vm::toggleDnd,
                            onOpenBuiltInApp = vm::openBuiltInApp,
                            onOpenWebApp = vm::openWebApp,
                            onSwitchRecent = vm::switchToRecent,
                            onCloseRecent = vm::closeRecent,
                            onClearRecents = vm::clearAllRecents,
                            onPressHome = vm::pressHome,
                            onPressBack = vm::pressBack,
                            onExitToHost = vm::exitToHost,
                            onUpdateVm = vm::updateActiveVm,
                            onFactoryReset = vm::factoryResetActiveVm,
                            onSaveNote = vm::saveNote,
                            onDeleteNote = vm::deleteNote,
                            onCreateOrUpdateFile = vm::createOrUpdateFile,
                            onDeleteFilePath = vm::deleteVirtualFile,
                            onAddBookmark = vm::addBookmark,
                            onToggleBookmarkPin = vm::toggleBookmarkPin,
                            onDeleteBookmark = vm::deleteBookmark,
                            onImportPhoto = vm::importPhotoToVault,
                            onDeletePhoto = vm::deleteVaultPhoto,
                            onRunTerminalCommand = vm::runTerminalCommand
                        )
                    }
                }
            }
        }
    }
}
