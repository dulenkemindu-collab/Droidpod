package com.example.ui.os

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CropSquare
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DoNotDisturbOn
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NoteAlt
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.VirtualBookmarkEntity
import com.example.data.db.VirtualFileEntity
import com.example.data.db.VirtualNoteEntity
import com.example.data.db.VirtualPhoneEntity
import com.example.data.db.VirtualPhotoEntity
import com.example.data.repo.HostTelemetry
import com.example.ui.host.wallpaperResForId
import com.example.ui.os.apps.VirtualAuroraStoreApp
import com.example.ui.os.apps.VirtualBrowserApp
import com.example.ui.os.apps.VirtualCalculatorApp
import com.example.ui.os.apps.VirtualClockApp
import com.example.ui.os.apps.VirtualFilesApp
import com.example.ui.os.apps.VirtualNotesApp
import com.example.ui.os.apps.VirtualPhotoVaultApp
import com.example.ui.os.apps.VirtualSettingsApp
import com.example.ui.os.apps.VirtualTerminalApp
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.DroidPodTheme
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.viewmodel.TerminalLine
import com.example.viewmodel.VirtualAppId
import com.example.viewmodel.VirtualLaunchTarget
import kotlinx.coroutines.delay
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun appIconFor(appId: VirtualAppId): ImageVector = when (appId) {
    VirtualAppId.AURORA_STORE -> Icons.Default.Storefront
    VirtualAppId.BROWSER -> Icons.Default.Language
    VirtualAppId.NOTES -> Icons.Default.NoteAlt
    VirtualAppId.VAULT -> Icons.Default.PhotoLibrary
    VirtualAppId.TERMINAL -> Icons.Default.Terminal
    VirtualAppId.FILES -> Icons.Default.Folder
    VirtualAppId.CALCULATOR -> Icons.Default.Calculate
    VirtualAppId.CLOCK -> Icons.Default.AccessTime
    VirtualAppId.SETTINGS -> Icons.Default.Settings
}

private fun appColorFor(appId: VirtualAppId): Color = when (appId) {
    VirtualAppId.AURORA_STORE -> Color(0xFF0284C7)
    VirtualAppId.BROWSER -> Color(0xFF0EA5E9)
    VirtualAppId.NOTES -> Color(0xFFF59E0B)
    VirtualAppId.VAULT -> Color(0xFFEC4899)
    VirtualAppId.TERMINAL -> Color(0xFF10B981)
    VirtualAppId.FILES -> Color(0xFF6366F1)
    VirtualAppId.CALCULATOR -> Color(0xFF8B5CF6)
    VirtualAppId.CLOCK -> Color(0xFF14B8A6)
    VirtualAppId.SETTINGS -> Color(0xFF64748B)
}

@Composable
fun VirtualPhoneShell(
    vm: VirtualPhoneEntity,
    telemetry: HostTelemetry,
    isBooting: Boolean,
    isLocked: Boolean,
    isQuickSettingsOpen: Boolean,
    isAppDrawerOpen: Boolean,
    isRecentsOpen: Boolean,
    isDndEnabled: Boolean,
    activeApp: VirtualLaunchTarget?,
    recentApps: List<VirtualLaunchTarget>,
    browserInitialUrl: String,
    notes: List<VirtualNoteEntity>,
    allFiles: List<VirtualFileEntity>,
    bookmarks: List<VirtualBookmarkEntity>,
    photos: List<VirtualPhotoEntity>,
    terminalCwd: String,
    terminalLines: List<TerminalLine>,
    onUnlock: () -> Unit,
    onLock: () -> Unit,
    onSetQuickSettings: (Boolean) -> Unit,
    onSetAppDrawer: (Boolean) -> Unit,
    onSetRecents: (Boolean) -> Unit,
    onToggleDnd: () -> Unit,
    onOpenBuiltInApp: (VirtualAppId, String?) -> Unit,
    onOpenWebApp: (VirtualBookmarkEntity) -> Unit,
    onSwitchRecent: (VirtualLaunchTarget) -> Unit,
    onCloseRecent: (VirtualLaunchTarget) -> Unit,
    onClearRecents: () -> Unit,
    onPressHome: () -> Unit,
    onPressBack: () -> Boolean,
    onExitToHost: () -> Unit,
    onUpdateVm: ((VirtualPhoneEntity) -> VirtualPhoneEntity) -> Unit,
    onFactoryReset: () -> Unit,
    onSaveNote: (VirtualNoteEntity?, String, String, Boolean) -> Unit,
    onDeleteNote: (Long) -> Unit,
    onCreateOrUpdateFile: (String, String, Boolean, String) -> Unit,
    onDeleteFilePath: (String) -> Unit,
    onAddBookmark: (String, String, Boolean, Long) -> Unit,
    onToggleBookmarkPin: (VirtualBookmarkEntity) -> Unit,
    onDeleteBookmark: (Long) -> Unit,
    onImportPhoto: (android.net.Uri) -> Unit,
    onDeletePhoto: (VirtualPhotoEntity) -> Unit,
    onRunTerminalCommand: (String) -> Unit,
) {
    BackHandler {
        if (!onPressBack()) {
            onExitToHost()
        }
    }

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(15_000)
        }
    }
    val clockText = remember(nowMs) { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(nowMs)) }
    val dateText = remember(nowMs) { SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date(nowMs)) }

    var showAddWebAppDialog by remember { mutableStateOf(false) }

    DroidPodTheme(darkTheme = vm.isDarkMode) {
        val outerBg = if (vm.bezelFrameMode) Color(0xFF04070E) else MaterialTheme.colorScheme.background

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(outerBg),
            contentAlignment = Alignment.Center
        ) {
            val frameModifier = if (vm.bezelFrameMode) {
                Modifier
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .widthIn(max = 430.dp)
                    .fillMaxSize()
                    .clip(RoundedCornerShape(36.dp))
                    .border(4.dp, Color(0xFF283554), RoundedCornerShape(36.dp))
            } else {
                Modifier.fillMaxSize()
            }

            Box(
                modifier = frameModifier
                    .background(MaterialTheme.colorScheme.background)
                    .testTag("virtual_phone_viewport")
            ) {
                if (isBooting) {
                    VirtualBootSplash(vm = vm)
                } else if (isLocked) {
                    VirtualLockScreen(
                        vm = vm,
                        clockText = clockText,
                        dateText = dateText,
                        isBezelMode = vm.bezelFrameMode,
                        onUnlock = onUnlock,
                        onExitToHost = onExitToHost
                    )
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Virtual Status Bar
                        VirtualStatusBar(
                            vm = vm,
                            clockText = clockText,
                            telemetry = telemetry,
                            isDndEnabled = isDndEnabled,
                            isBezelMode = vm.bezelFrameMode,
                            onClick = { onSetQuickSettings(!isQuickSettingsOpen) }
                        )

                        // Main OS Content Area
                        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            // Wallpaper Layer (behind Home / App Drawer / Recents)
                            Image(
                                painter = painterResource(id = wallpaperResForId(vm.wallpaperId)),
                                contentDescription = "Virtual phone wallpaper",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.20f))
                            )

                            if (activeApp == null) {
                                VirtualHomeScreen(
                                    vm = vm,
                                    dateText = dateText,
                                    notesCount = notes.size,
                                    pinnedBookmarks = bookmarks.filter { it.isPinnedToHome },
                                    onOpenApp = { appId -> onOpenBuiltInApp(appId, null) },
                                    onSearchWeb = { query ->
                                        val url = "https://duckduckgo.com/?q=${URLEncoder.encode(query, "UTF-8")}"
                                        onOpenBuiltInApp(VirtualAppId.BROWSER, url)
                                    },
                                    onOpenWebApp = onOpenWebApp,
                                    onOpenDrawer = { onSetAppDrawer(true) }
                                )
                            } else {
                                Surface(
                                    color = MaterialTheme.colorScheme.background,
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    when (activeApp) {
                                        is VirtualLaunchTarget.WebApp -> VirtualBrowserApp(
                                            initialUrl = activeApp.url,
                                            bookmarks = bookmarks,
                                            onAddBookmark = { t, u, pin -> onAddBookmark(t, u, pin, 0xFF00E5FF) },
                                            onTogglePinBookmark = onToggleBookmarkPin,
                                            onDeleteBookmark = onDeleteBookmark
                                        )
                                        is VirtualLaunchTarget.BuiltIn -> when (activeApp.appId) {
                                            VirtualAppId.AURORA_STORE -> VirtualAuroraStoreApp(
                                                vmName = vm.name,
                                                installedBookmarks = bookmarks,
                                                onInstallApp = { title, url, accent ->
                                                    onAddBookmark(title, url, true, accent)
                                                },
                                                onUninstallApp = onDeleteBookmark,
                                                onOpenInstalledApp = onOpenWebApp
                                            )
                                            VirtualAppId.BROWSER -> VirtualBrowserApp(
                                                initialUrl = browserInitialUrl,
                                                bookmarks = bookmarks,
                                                onAddBookmark = { t, u, pin -> onAddBookmark(t, u, pin, 0xFF00E5FF) },
                                                onTogglePinBookmark = onToggleBookmarkPin,
                                                onDeleteBookmark = onDeleteBookmark
                                            )
                                            VirtualAppId.NOTES -> VirtualNotesApp(
                                                vmName = vm.name,
                                                notes = notes,
                                                onSaveNote = onSaveNote,
                                                onDeleteNote = onDeleteNote
                                            )
                                            VirtualAppId.VAULT -> VirtualPhotoVaultApp(
                                                vmName = vm.name,
                                                photos = photos,
                                                onImportUri = onImportPhoto,
                                                onDeletePhoto = onDeletePhoto
                                            )
                                            VirtualAppId.TERMINAL -> VirtualTerminalApp(
                                                cwd = terminalCwd,
                                                lines = terminalLines,
                                                onRunCommand = onRunTerminalCommand
                                            )
                                            VirtualAppId.FILES -> VirtualFilesApp(
                                                allFiles = allFiles,
                                                onCreateOrUpdateFile = onCreateOrUpdateFile,
                                                onDeletePath = onDeleteFilePath
                                            )
                                            VirtualAppId.CALCULATOR -> VirtualCalculatorApp()
                                            VirtualAppId.CLOCK -> VirtualClockApp()
                                            VirtualAppId.SETTINGS -> VirtualSettingsApp(
                                                vm = vm,
                                                telemetry = telemetry,
                                                notesCount = notes.size,
                                                filesCount = allFiles.size,
                                                photosCount = photos.size,
                                                onUpdateVm = onUpdateVm,
                                                onFactoryReset = onFactoryReset,
                                                onExitToHost = onExitToHost
                                            )
                                        }
                                    }
                                }
                            }

                            // App Drawer Overlay
                            androidx.compose.animation.AnimatedVisibility(
                                visible = isAppDrawerOpen,
                                enter = slideInVertically { it / 2 } + fadeIn(),
                                exit = slideOutVertically { it / 2 } + fadeOut()
                            ) {
                                VirtualAppDrawer(
                                    bookmarks = bookmarks,
                                    onOpenApp = { onOpenBuiltInApp(it, null) },
                                    onOpenWebApp = onOpenWebApp,
                                    onAddWebApp = { showAddWebAppDialog = true },
                                    onClose = { onSetAppDrawer(false) }
                                )
                            }

                            // Recents Switcher Overlay
                            androidx.compose.animation.AnimatedVisibility(
                                visible = isRecentsOpen,
                                enter = fadeIn(),
                                exit = fadeOut()
                            ) {
                                VirtualRecentsOverlay(
                                    recents = recentApps,
                                    onSelect = onSwitchRecent,
                                    onCloseApp = onCloseRecent,
                                    onClearAll = onClearRecents,
                                    onDismiss = { onSetRecents(false) }
                                )
                            }

                            // Quick Settings Shade
                            androidx.compose.animation.AnimatedVisibility(
                                visible = isQuickSettingsOpen,
                                enter = slideInVertically { -it } + fadeIn(),
                                exit = slideOutVertically { -it } + fadeOut()
                            ) {
                                VirtualQuickSettingsShade(
                                    vm = vm,
                                    telemetry = telemetry,
                                    isDndEnabled = isDndEnabled,
                                    onToggleDarkMode = { onUpdateVm { it.copy(isDarkMode = !it.isDarkMode) } },
                                    onToggleFrame = { onUpdateVm { it.copy(bezelFrameMode = !it.bezelFrameMode) } },
                                    onToggleDnd = onToggleDnd,
                                    onCycleWallpaper = {
                                        val next = when (vm.wallpaperId) {
                                            "aurora" -> "sunset"
                                            "sunset" -> "cyber"
                                            else -> "aurora"
                                        }
                                        onUpdateVm { it.copy(wallpaperId = next) }
                                    },
                                    onLock = onLock,
                                    onOpenSettings = { onOpenBuiltInApp(VirtualAppId.SETTINGS, null) },
                                    onExitToHost = onExitToHost,
                                    onDismiss = { onSetQuickSettings(false) }
                                )
                            }
                        }

                        // Virtual Navigation Bar
                        VirtualNavigationBar(
                            isBezelMode = vm.bezelFrameMode,
                            onBack = {
                                if (!onPressBack()) onPressHome()
                            },
                            onHome = onPressHome,
                            onRecents = { onSetRecents(!isRecentsOpen) },
                            onExitToHost = onExitToHost
                        )
                    }
                }
            }
        }

        if (showAddWebAppDialog) {
            AddWebAppDialog(
                onDismiss = { showAddWebAppDialog = false },
                onAdd = { title, url ->
                    onAddBookmark(title, url, true, 0xFF00E5FF)
                    showAddWebAppDialog = false
                }
            )
        }
    }
}

@Composable
private fun VirtualBootSplash(vm: VirtualPhoneEntity) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF070C17)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF0E1D36),
                border = BorderStroke(1.5.dp, CyanElectric.copy(alpha = 0.6f)),
                modifier = Modifier.size(84.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Smartphone,
                        contentDescription = "Booting ${vm.name}",
                        tint = CyanElectric,
                        modifier = Modifier.size(44.dp)
                    )
                }
            }
            Text(
                text = vm.name,
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White
            )
            Text(
                text = "Booting ${vm.androidVersionLabel} Sandbox...",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 12.sp,
                color = CyanElectric
            )
            CircularProgressIndicator(
                color = CyanElectric,
                modifier = Modifier.size(28.dp),
                strokeWidth = 2.5.dp
            )
        }
    }
}

@Composable
private fun VirtualStatusBar(
    vm: VirtualPhoneEntity,
    clockText: String,
    telemetry: HostTelemetry,
    isDndEnabled: Boolean,
    isBezelMode: Boolean,
    onClick: () -> Unit,
) {
    val modifier = if (isBezelMode) {
        Modifier.fillMaxWidth()
    } else {
        Modifier
            .fillMaxWidth()
            .statusBarsPadding()
    }

    Surface(
        color = Color.Black.copy(alpha = 0.55f),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = clockText,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = CyanElectric.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = vm.name,
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanElectric,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            if (isBezelMode) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1E293B))
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (isDndEnabled) {
                    Icon(
                        imageVector = Icons.Default.DoNotDisturbOn,
                        contentDescription = "Do Not Disturb",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
                Icon(
                    imageVector = if (telemetry.isOnline) Icons.Default.Wifi else Icons.Default.WifiOff,
                    contentDescription = telemetry.networkLabel,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
                Icon(
                    imageVector = if (telemetry.isCharging) Icons.Default.BatteryChargingFull else Icons.Default.BatteryStd,
                    contentDescription = "Battery",
                    tint = if (telemetry.isCharging) EmeraldMint else Color.White,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "${telemetry.batteryPercent}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun VirtualLockScreen(
    vm: VirtualPhoneEntity,
    clockText: String,
    dateText: String,
    isBezelMode: Boolean,
    onUnlock: () -> Unit,
    onExitToHost: () -> Unit,
) {
    var enteredPin by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf(false) }
    val requiredPin = vm.pinCode

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = wallpaperResForId(vm.wallpaperId)),
            contentDescription = "Lock screen wallpaper",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(if (isBezelMode) Modifier else Modifier.statusBarsPadding().navigationBarsPadding())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(modifier = Modifier.height(24.dp))
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Locked",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = clockText,
                    style = MaterialTheme.typography.displayLarge,
                    color = Color.White
                )
                Text(
                    text = "$dateText • ${vm.name}",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }

            if (requiredPin.isNullOrEmpty()) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onUnlock,
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 32.dp, vertical = 14.dp),
                        modifier = Modifier.testTag("unlock_vm_button")
                    ) {
                        Text("Tap to Unlock")
                    }
                    TextButton(onClick = onExitToHost) {
                        Text("Return to Host", color = Color.White)
                    }
                }
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (pinError) "Incorrect PIN. Try again." else "Enter 4-digit PIN",
                        color = if (pinError) Color(0xFFFB7185) else Color.White,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        repeat(4) { idx ->
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (idx < enteredPin.length) CyanElectric
                                        else Color.White.copy(alpha = 0.3f)
                                    )
                            )
                        }
                    }

                    val digits = listOf(
                        listOf("1", "2", "3"),
                        listOf("4", "5", "6"),
                        listOf("7", "8", "9"),
                        listOf("Host", "0", "⌫")
                    )
                    digits.forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                            row.forEach { key ->
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.14f),
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .clickable {
                                            when (key) {
                                                "Host" -> onExitToHost()
                                                "⌫" -> {
                                                    pinError = false
                                                    if (enteredPin.isNotEmpty()) enteredPin = enteredPin.dropLast(1)
                                                }
                                                else -> {
                                                    pinError = false
                                                    val next = enteredPin + key
                                                    if (next.length == 4) {
                                                        if (next == requiredPin) {
                                                            onUnlock()
                                                        } else {
                                                            enteredPin = ""
                                                            pinError = true
                                                        }
                                                    } else {
                                                        enteredPin = next
                                                    }
                                                }
                                            }
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        if (key == "⌫") {
                                            Icon(Icons.Default.Backspace, contentDescription = "Backspace", tint = Color.White)
                                        } else {
                                            Text(
                                                text = key,
                                                color = Color.White,
                                                fontSize = if (key == "Host") 13.sp else 22.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VirtualHomeScreen(
    vm: VirtualPhoneEntity,
    dateText: String,
    notesCount: Int,
    pinnedBookmarks: List<VirtualBookmarkEntity>,
    onOpenApp: (VirtualAppId) -> Unit,
    onSearchWeb: (String) -> Unit,
    onOpenWebApp: (VirtualBookmarkEntity) -> Unit,
    onOpenDrawer: () -> Unit,
) {
    var searchText by remember { mutableStateOf("") }
    val homeApps = listOf(
        VirtualAppId.AURORA_STORE,
        VirtualAppId.BROWSER,
        VirtualAppId.NOTES,
        VirtualAppId.VAULT,
        VirtualAppId.TERMINAL,
        VirtualAppId.FILES,
        VirtualAppId.CALCULATOR,
        VirtualAppId.CLOCK,
        VirtualAppId.SETTINGS
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            // At-a-Glance Widget
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp)
            ) {
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
                Text(
                    text = "${vm.androidVersionLabel} • ${vm.ramGb} GB RAM • $notesCount Notes",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }

            // Search Pill
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search web",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    OutlinedTextField(
                        value = searchText,
                        onValueChange = { searchText = it },
                        placeholder = { Text("Search DuckDuckGo or enter URL") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = {
                            if (searchText.isNotBlank()) {
                                onSearchWeb(searchText)
                                searchText = ""
                            }
                        }),
                        modifier = Modifier.weight(1f),
                        colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent
                        )
                    )
                }
            }

            // App Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(homeApps) { app ->
                    VirtualAppIconTile(
                        label = app.title,
                        icon = appIconFor(app),
                        tint = appColorFor(app),
                        testTag = "vm_app_${app.name.lowercase()}",
                        onClick = { onOpenApp(app) }
                    )
                }
                items(pinnedBookmarks, key = { "bm_${it.id}" }) { bm ->
                    VirtualAppIconTile(
                        label = bm.title,
                        icon = Icons.Default.Public,
                        tint = Color(bm.accentHex),
                        testTag = "vm_webapp_${bm.id}",
                        onClick = { onOpenWebApp(bm) }
                    )
                }
            }
        }

        // Bottom Dock + All Apps Pill
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.Black.copy(alpha = 0.45f),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onOpenDrawer)
                    .testTag("open_app_drawer_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowUp,
                        contentDescription = "All Apps",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "All Apps",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(26.dp),
                color = Color.Black.copy(alpha = 0.48f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    listOf(
                        VirtualAppId.BROWSER,
                        VirtualAppId.AURORA_STORE,
                        VirtualAppId.TERMINAL,
                        VirtualAppId.SETTINGS
                    ).forEach { dockApp ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = appColorFor(dockApp),
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onOpenApp(dockApp) }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = appIconFor(dockApp),
                                    contentDescription = dockApp.title,
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VirtualAppIconTile(
    label: String,
    icon: ImageVector,
    tint: Color,
    testTag: String,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag(testTag)
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = tint,
            shadowElevation = 4.dp,
            modifier = Modifier.size(54.dp)
        ) {
            Box(
                modifier = Modifier.background(
                    Brush.linearGradient(
                        colors = listOf(tint, tint.copy(alpha = 0.78f))
                    )
                ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun VirtualAppDrawer(
    bookmarks: List<VirtualBookmarkEntity>,
    onOpenApp: (VirtualAppId) -> Unit,
    onOpenWebApp: (VirtualBookmarkEntity) -> Unit,
    onAddWebApp: () -> Unit,
    onClose: () -> Unit,
) {
    var filter by remember { mutableStateOf("") }
    val apps = VirtualAppId.entries.filter {
        filter.isBlank() || it.title.contains(filter, ignoreCase = true)
    }
    val webApps = bookmarks.filter {
        filter.isBlank() || it.title.contains(filter, ignoreCase = true)
    }

    Surface(
        color = MaterialTheme.colorScheme.background.copy(alpha = 0.96f),
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Virtual App Drawer", style = MaterialTheme.typography.titleLarge)
                Row {
                    OutlinedButton(onClick = onAddWebApp) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Web App")
                    }
                    IconButton(onClick = onClose) {
                        Icon(Icons.Default.Close, contentDescription = "Close drawer")
                    }
                }
            }

            OutlinedTextField(
                value = filter,
                onValueChange = { filter = it },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Filter apps") },
                placeholder = { Text("Search apps & web shortcuts...") },
                singleLine = true,
                shape = RoundedCornerShape(50),
                modifier = Modifier.fillMaxWidth()
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(apps) { app ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onOpenApp(app) }
                            .padding(4.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = appColorFor(app),
                            modifier = Modifier.size(54.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(appIconFor(app), contentDescription = app.title, tint = Color.White)
                            }
                        }
                        Text(
                            text = app.title,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                items(webApps, key = { "drawer_bm_${it.id}" }) { bm ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onOpenWebApp(bm) }
                            .padding(4.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color(bm.accentHex),
                            modifier = Modifier.size(54.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Public, contentDescription = bm.title, tint = Color.White)
                            }
                        }
                        Text(
                            text = bm.title,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VirtualRecentsOverlay(
    recents: List<VirtualLaunchTarget>,
    onSelect: (VirtualLaunchTarget) -> Unit,
    onCloseApp: (VirtualLaunchTarget) -> Unit,
    onClearAll: () -> Unit,
    onDismiss: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.78f))
            .clickable(onClick = onDismiss)
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        if (recents.isEmpty()) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.Apps, contentDescription = null, tint = Color.White, modifier = Modifier.size(42.dp))
                Spacer(modifier = Modifier.height(8.dp))
                Text("No recent virtual apps", color = Color.White, style = MaterialTheme.typography.titleMedium)
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Text("Running Virtual Apps", color = Color.White, style = MaterialTheme.typography.titleLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    items(recents, key = { it.key }) { item ->
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, CyanElectric.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .size(width = 180.dp, height = 240.dp)
                                .clickable { onSelect(item) }
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = item.displayTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = { onCloseApp(item) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = "Close ${item.displayTitle}", modifier = Modifier.size(18.dp))
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val icon = when (item) {
                                        is VirtualLaunchTarget.BuiltIn -> appIconFor(item.appId)
                                        is VirtualLaunchTarget.WebApp -> Icons.Default.Public
                                    }
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = item.displayTitle,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(48.dp)
                                    )
                                }
                                Text(
                                    text = "Tap to resume",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                OutlinedButton(onClick = onClearAll) {
                    Text("Clear All", color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun VirtualQuickSettingsShade(
    vm: VirtualPhoneEntity,
    telemetry: HostTelemetry,
    isDndEnabled: Boolean,
    onToggleDarkMode: () -> Unit,
    onToggleFrame: () -> Unit,
    onToggleDnd: () -> Unit,
    onCycleWallpaper: () -> Unit,
    onLock: () -> Unit,
    onOpenSettings: () -> Unit,
    onExitToHost: () -> Unit,
    onDismiss: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f))
            .clickable(onClick = onDismiss)
    ) {
        Surface(
            shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = false) {}
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${vm.name} • Quick Settings", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${telemetry.networkLabel} • ${telemetry.batteryPercent}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QsTile(
                        icon = Icons.Default.DarkMode,
                        label = if (vm.isDarkMode) "Dark OS" else "Light OS",
                        active = vm.isDarkMode,
                        onClick = onToggleDarkMode,
                        modifier = Modifier.weight(1f)
                    )
                    QsTile(
                        icon = Icons.Default.PhoneAndroid,
                        label = if (vm.bezelFrameMode) "Frame On" else "Fullscreen",
                        active = vm.bezelFrameMode,
                        onClick = onToggleFrame,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QsTile(
                        icon = Icons.Default.DoNotDisturbOn,
                        label = if (isDndEnabled) "DND On" else "DND Off",
                        active = isDndEnabled,
                        onClick = onToggleDnd,
                        modifier = Modifier.weight(1f)
                    )
                    QsTile(
                        icon = Icons.Default.Wallpaper,
                        label = "Wallpaper",
                        active = false,
                        onClick = onCycleWallpaper,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(onClick = onLock, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Lock")
                    }
                    OutlinedButton(onClick = onOpenSettings, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Settings")
                    }
                    Button(onClick = onExitToHost, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.PowerSettingsNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Host")
                    }
                }
            }
        }
    }
}

@Composable
private fun QsTile(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun VirtualNavigationBar(
    isBezelMode: Boolean,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onRecents: () -> Unit,
    onExitToHost: () -> Unit,
) {
    val modifier = if (isBezelMode) {
        Modifier.fillMaxWidth()
    } else {
        Modifier
            .fillMaxWidth()
            .background(Color(0xFF060A12))
            .navigationBarsPadding()
    }

    Surface(
        color = Color(0xFF060A12),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("vm_nav_back")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Virtual Back",
                    tint = Color.White
                )
            }
            IconButton(
                onClick = onHome,
                modifier = Modifier.testTag("vm_nav_home")
            ) {
                Icon(
                    imageVector = Icons.Default.RadioButtonUnchecked,
                    contentDescription = "Virtual Home",
                    tint = Color.White
                )
            }
            IconButton(
                onClick = onRecents,
                modifier = Modifier.testTag("vm_nav_recents")
            ) {
                Icon(
                    imageVector = Icons.Default.CropSquare,
                    contentDescription = "Virtual Recents",
                    tint = Color.White
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xFF1A2540),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onExitToHost)
                    .testTag("vm_exit_host_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PowerSettingsNew,
                        contentDescription = "Exit to Host Manager",
                        tint = CyanElectric,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Host",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun AddWebAppDialog(
    onDismiss: () -> Unit,
    onAdd: (title: String, url: String) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Install Web App Shortcut") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("App Name") },
                    placeholder = { Text("e.g., Wikipedia") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text("URL") },
                    placeholder = { Text("https://en.m.wikipedia.org") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (url.isNotBlank()) {
                        onAdd(title.ifBlank { url }, url)
                    }
                }
            ) { Text("Install to Home") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
