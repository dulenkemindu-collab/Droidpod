package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.VirtualBookmarkEntity
import com.example.data.db.VirtualFileEntity
import com.example.data.db.VirtualNoteEntity
import com.example.data.db.VirtualPhoneEntity
import com.example.data.db.VirtualPhotoEntity
import com.example.data.repo.DroidPodRepository
import com.example.data.repo.HostTelemetry
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class VirtualAppId(
    val title: String,
    val subtitle: String,
) {
    AURORA_STORE("Aurora Store", "App Store & F-Droid"),
    BROWSER("Browser", "Web & Bookmarks"),
    NOTES("Notes", "Isolated Notes"),
    VAULT("Photos", "Private Vault"),
    TERMINAL("Terminal", "Sandbox Shell"),
    FILES("Files", "Virtual Storage"),
    CALCULATOR("Calculator", "Quick Math"),
    CLOCK("Clock", "Timer & Stopwatch"),
    SETTINGS("Settings", "Virtual OS Config"),
}

sealed class VirtualLaunchTarget {
    data class BuiltIn(val appId: VirtualAppId) : VirtualLaunchTarget()
    data class WebApp(val bookmarkId: Long, val title: String, val url: String) : VirtualLaunchTarget()

    val key: String
        get() = when (this) {
            is BuiltIn -> "builtin_${appId.name}"
            is WebApp -> "webapp_$bookmarkId"
        }

    val displayTitle: String
        get() = when (this) {
            is BuiltIn -> appId.title
            is WebApp -> title
        }
}

data class TerminalLine(
    val id: Long,
    val text: String,
    val isCommand: Boolean = false,
    val isError: Boolean = false,
)

@OptIn(ExperimentalCoroutinesApi::class)
class DroidPodViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = DroidPodRepository(application)

    val virtualPhones: StateFlow<List<VirtualPhoneEntity>> = repo.observePhones()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _hostTelemetry = MutableStateFlow(repo.readHostTelemetry())
    val hostTelemetry: StateFlow<HostTelemetry> = _hostTelemetry.asStateFlow()

    private val _activeVmId = MutableStateFlow<Long?>(null)
    val activeVmId: StateFlow<Long?> = _activeVmId.asStateFlow()

    val activeVm: StateFlow<VirtualPhoneEntity?> = _activeVmId
        .flatMapLatest { id -> if (id == null) flowOf(null) else repo.observePhone(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val activeNotes: StateFlow<List<VirtualNoteEntity>> = _activeVmId
        .filterNotNull()
        .flatMapLatest { id -> repo.observeNotes(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeAllFiles: StateFlow<List<VirtualFileEntity>> = _activeVmId
        .filterNotNull()
        .flatMapLatest { id -> repo.observeAllFiles(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeBookmarks: StateFlow<List<VirtualBookmarkEntity>> = _activeVmId
        .filterNotNull()
        .flatMapLatest { id -> repo.observeBookmarks(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activePhotos: StateFlow<List<VirtualPhotoEntity>> = _activeVmId
        .filterNotNull()
        .flatMapLatest { id -> repo.observePhotos(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Virtual OS runtime states
    private val _isBooting = MutableStateFlow(false)
    val isBooting: StateFlow<Boolean> = _isBooting.asStateFlow()

    private val _isLocked = MutableStateFlow(false)
    val isLocked: StateFlow<Boolean> = _isLocked.asStateFlow()

    private val _isQuickSettingsOpen = MutableStateFlow(false)
    val isQuickSettingsOpen: StateFlow<Boolean> = _isQuickSettingsOpen.asStateFlow()

    private val _isAppDrawerOpen = MutableStateFlow(false)
    val isAppDrawerOpen: StateFlow<Boolean> = _isAppDrawerOpen.asStateFlow()

    private val _isRecentsOpen = MutableStateFlow(false)
    val isRecentsOpen: StateFlow<Boolean> = _isRecentsOpen.asStateFlow()

    private val _isDndEnabled = MutableStateFlow(false)
    val isDndEnabled: StateFlow<Boolean> = _isDndEnabled.asStateFlow()

    private val _activeApp = MutableStateFlow<VirtualLaunchTarget?>(null)
    val activeApp: StateFlow<VirtualLaunchTarget?> = _activeApp.asStateFlow()

    private val _recentApps = MutableStateFlow<List<VirtualLaunchTarget>>(emptyList())
    val recentApps: StateFlow<List<VirtualLaunchTarget>> = _recentApps.asStateFlow()

    private val _browserInitialUrl = MutableStateFlow("https://duckduckgo.com")
    val browserInitialUrl: StateFlow<String> = _browserInitialUrl.asStateFlow()

    // Terminal session state
    private val _terminalCwd = MutableStateFlow("/home/droidpod")
    val terminalCwd: StateFlow<String> = _terminalCwd.asStateFlow()

    private val _terminalLines = MutableStateFlow<List<TerminalLine>>(emptyList())
    val terminalLines: StateFlow<List<TerminalLine>> = _terminalLines.asStateFlow()
    private var terminalLineCounter = 0L

    init {
        viewModelScope.launch {
            repo.ensureSeeded()
        }
        viewModelScope.launch {
            while (true) {
                _hostTelemetry.value = repo.readHostTelemetry()
                delay(5000)
            }
        }
    }

    fun refreshTelemetry() {
        _hostTelemetry.value = repo.readHostTelemetry()
    }

    fun createAndLaunchVm(
        name: String,
        profilePreset: String,
        androidVersionLabel: String,
        ramGb: Int,
        storageGb: Int,
        wallpaperId: String,
        isDarkMode: Boolean,
        bezelFrameMode: Boolean,
        pinCode: String?,
        launchImmediately: Boolean = true,
    ) {
        viewModelScope.launch {
            val id = repo.createVirtualPhone(
                name = name,
                profilePreset = profilePreset,
                androidVersionLabel = androidVersionLabel,
                ramGb = ramGb,
                storageGb = storageGb,
                wallpaperId = wallpaperId,
                isDarkMode = isDarkMode,
                bezelFrameMode = bezelFrameMode,
                pinCode = pinCode
            )
            if (launchImmediately) {
                val created = VirtualPhoneEntity(
                    id = id,
                    name = name.trim().ifEmpty { "Virtual Phone" },
                    profilePreset = profilePreset,
                    androidVersionLabel = androidVersionLabel,
                    ramGb = ramGb,
                    storageGb = storageGb,
                    wallpaperId = wallpaperId,
                    isDarkMode = isDarkMode,
                    bezelFrameMode = bezelFrameMode,
                    pinCode = pinCode?.takeIf { it.length == 4 }
                )
                launchVm(created)
            }
        }
    }

    fun launchVm(vm: VirtualPhoneEntity) {
        viewModelScope.launch {
            repo.markLaunched(vm.id)
            _activeVmId.value = vm.id
            _activeApp.value = null
            _recentApps.value = emptyList()
            _isAppDrawerOpen.value = false
            _isQuickSettingsOpen.value = false
            _isRecentsOpen.value = false
            _isLocked.value = !vm.pinCode.isNullOrEmpty()
            _terminalCwd.value = "/home/droidpod"
            _terminalLines.value = listOf(
                nextLine("DroidPod Sandbox Shell v2.4 (${vm.androidVersionLabel})"),
                nextLine("Type 'help' to see available commands.")
            )
            _isBooting.value = true
            delay(850)
            _isBooting.value = false
        }
    }

    fun exitToHost() {
        _activeVmId.value = null
        _activeApp.value = null
        _isAppDrawerOpen.value = false
        _isQuickSettingsOpen.value = false
        _isRecentsOpen.value = false
        _isBooting.value = false
    }

    fun deleteVm(vmId: Long) {
        viewModelScope.launch {
            if (_activeVmId.value == vmId) {
                exitToHost()
            }
            repo.deleteVirtualPhone(vmId)
        }
    }

    fun unlockVm() {
        _isLocked.value = false
    }

    fun lockVm() {
        _isQuickSettingsOpen.value = false
        _isAppDrawerOpen.value = false
        _isRecentsOpen.value = false
        _isLocked.value = true
    }

    fun setQuickSettingsOpen(open: Boolean) {
        _isQuickSettingsOpen.value = open
        if (open) {
            _isAppDrawerOpen.value = false
            _isRecentsOpen.value = false
        }
    }

    fun setAppDrawerOpen(open: Boolean) {
        _isAppDrawerOpen.value = open
        if (open) {
            _isQuickSettingsOpen.value = false
            _isRecentsOpen.value = false
        }
    }

    fun setRecentsOpen(open: Boolean) {
        _isRecentsOpen.value = open
        if (open) {
            _isQuickSettingsOpen.value = false
            _isAppDrawerOpen.value = false
        }
    }

    fun toggleDnd() {
        _isDndEnabled.value = !_isDndEnabled.value
    }

    fun openBuiltInApp(appId: VirtualAppId, initialUrl: String? = null) {
        if (appId == VirtualAppId.BROWSER && initialUrl != null) {
            _browserInitialUrl.value = initialUrl
        }
        val target = VirtualLaunchTarget.BuiltIn(appId)
        _activeApp.value = target
        _recentApps.value = listOf(target) + _recentApps.value.filterNot { it.key == target.key }
        _isAppDrawerOpen.value = false
        _isQuickSettingsOpen.value = false
        _isRecentsOpen.value = false
    }

    fun openWebApp(bookmark: VirtualBookmarkEntity) {
        _browserInitialUrl.value = bookmark.url
        val target = VirtualLaunchTarget.WebApp(bookmark.id, bookmark.title, bookmark.url)
        _activeApp.value = target
        _recentApps.value = listOf(target) + _recentApps.value.filterNot { it.key == target.key }
        _isAppDrawerOpen.value = false
        _isQuickSettingsOpen.value = false
        _isRecentsOpen.value = false
    }

    fun switchToRecent(target: VirtualLaunchTarget) {
        if (target is VirtualLaunchTarget.WebApp) {
            _browserInitialUrl.value = target.url
        }
        _activeApp.value = target
        _recentApps.value = listOf(target) + _recentApps.value.filterNot { it.key == target.key }
        _isRecentsOpen.value = false
    }

    fun closeRecent(target: VirtualLaunchTarget) {
        _recentApps.value = _recentApps.value.filterNot { it.key == target.key }
        if (_activeApp.value?.key == target.key) {
            _activeApp.value = null
        }
    }

    fun clearAllRecents() {
        _recentApps.value = emptyList()
        _activeApp.value = null
        _isRecentsOpen.value = false
    }

    fun pressHome() {
        _activeApp.value = null
        _isAppDrawerOpen.value = false
        _isQuickSettingsOpen.value = false
        _isRecentsOpen.value = false
    }

    fun pressBack(): Boolean {
        return when {
            _isQuickSettingsOpen.value -> {
                _isQuickSettingsOpen.value = false
                true
            }
            _isRecentsOpen.value -> {
                _isRecentsOpen.value = false
                true
            }
            _isAppDrawerOpen.value -> {
                _isAppDrawerOpen.value = false
                true
            }
            _activeApp.value != null -> {
                _activeApp.value = null
                true
            }
            else -> false
        }
    }

    // Active VM configuration updates
    fun updateActiveVm(transform: (VirtualPhoneEntity) -> VirtualPhoneEntity) {
        val current = activeVm.value ?: return
        viewModelScope.launch {
            repo.updatePhone(transform(current))
        }
    }

    fun factoryResetActiveVm() {
        val current = activeVm.value ?: return
        viewModelScope.launch {
            repo.factoryResetVm(current.id, current.name)
            _terminalCwd.value = "/home/droidpod"
            _terminalLines.value = listOf(
                nextLine("Sandbox factory reset complete."),
                nextLine("Type 'help' to see available commands.")
            )
            _recentApps.value = emptyList()
        }
    }

    // Notes operations
    fun saveNote(existing: VirtualNoteEntity?, title: String, content: String, isPinned: Boolean) {
        val vmId = _activeVmId.value ?: return
        viewModelScope.launch {
            repo.upsertNote(
                VirtualNoteEntity(
                    id = existing?.id ?: 0,
                    vmId = vmId,
                    title = title.trim().ifEmpty { "Untitled Note" },
                    content = content,
                    isPinned = isPinned
                )
            )
        }
    }

    fun deleteNote(noteId: Long) {
        viewModelScope.launch { repo.deleteNote(noteId) }
    }

    // Files operations
    fun createOrUpdateFile(parentPath: String, name: String, isDirectory: Boolean, content: String = "") {
        val vmId = _activeVmId.value ?: return
        viewModelScope.launch {
            repo.createOrUpdateFile(vmId, parentPath, name, isDirectory, content)
        }
    }

    fun deleteVirtualFile(path: String) {
        val vmId = _activeVmId.value ?: return
        viewModelScope.launch {
            repo.deleteFilePath(vmId, path)
        }
    }

    // Bookmarks & Web App shortcuts
    fun addBookmark(
        title: String,
        url: String,
        pinToHome: Boolean,
        accentHex: Long = 0xFF00E5FF,
    ) {
        val vmId = _activeVmId.value ?: return
        viewModelScope.launch {
            repo.addBookmark(vmId, title, url, pinToHome, accentHex)
        }
    }

    fun toggleBookmarkPin(bookmark: VirtualBookmarkEntity) {
        viewModelScope.launch {
            repo.togglePinBookmark(bookmark.id, !bookmark.isPinnedToHome)
        }
    }

    fun deleteBookmark(id: Long) {
        viewModelScope.launch { repo.deleteBookmark(id) }
    }

    // Photo Vault operations
    fun importPhotoToVault(uri: Uri) {
        val vmId = _activeVmId.value ?: return
        viewModelScope.launch {
            repo.importPhotoToVault(vmId, uri)
        }
    }

    fun deleteVaultPhoto(photo: VirtualPhotoEntity) {
        viewModelScope.launch { repo.deleteVaultPhoto(photo) }
    }

    // Interactive Sandbox Shell
    fun runTerminalCommand(rawCommand: String) {
        val vm = activeVm.value ?: return
        val cmd = rawCommand.trim()
        if (cmd.isEmpty()) return

        val promptPrefix = "droidpod@${vm.name.lowercase().replace(" ", "-")}:${_terminalCwd.value}$ $cmd"
        if (cmd == "clear") {
            _terminalLines.value = emptyList()
            return
        }

        viewModelScope.launch {
            val out = mutableListOf(nextLine(promptPrefix, isCommand = true))
            val parts = splitShellArgs(cmd)
            val binary = parts.firstOrNull().orEmpty()
            val args = parts.drop(1)

            when (binary) {
                "help" -> {
                    out += nextLine("Available sandbox commands:")
                    out += nextLine("  ls [path]        - list virtual directory")
                    out += nextLine("  cd <dir>         - change directory")
                    out += nextLine("  pwd              - print working directory")
                    out += nextLine("  mkdir <name>     - create directory")
                    out += nextLine("  touch <file>     - create empty file")
                    out += nextLine("  cat <file>       - read file contents")
                    out += nextLine("  echo <t> > <f>   - write text to file")
                    out += nextLine("  rm <path>        - remove file or folder")
                    out += nextLine("  neofetch         - virtual device summary")
                    out += nextLine("  uname -a         - kernel & sandbox info")
                    out += nextLine("  free -h / df -h  - memory & storage stats")
                    out += nextLine("  whoami / date    - user & system clock")
                    out += nextLine("  clear            - clear terminal output")
                }
                "pwd" -> out += nextLine(_terminalCwd.value)
                "whoami" -> out += nextLine("droidpod (uid=10042, sandbox=${vm.id})")
                "date" -> out += nextLine(java.util.Date().toString())
                "uname" -> out += nextLine("Linux droidpod-vm 6.1.75-android15-${_hostTelemetry.value.primaryAbi} #1 SMP PREEMPT Android")
                "free" -> {
                    val t = _hostTelemetry.value
                    out += nextLine("               total        used        free")
                    out += nextLine("Virtual RAM:   ${vm.ramGb}.0 GiB      1.4 GiB     ${vm.ramGb - 1}.6 GiB")
                    out += nextLine("Host RAM:      ${t.totalRamGb}    -           ${t.availableRamGb}")
                }
                "df" -> {
                    val t = _hostTelemetry.value
                    out += nextLine("Filesystem       Size   Avail  Mounted on")
                    out += nextLine("/dev/vm_root     ${vm.storageGb}G    ${vm.storageGb - 4}G    /home/droidpod")
                    out += nextLine("/data/host       -      ${t.freeStorageGb}  /host_storage")
                }
                "neofetch" -> {
                    val t = _hostTelemetry.value
                    out += nextLine("  ╔══════════════╗   droidpod@${vm.name}")
                    out += nextLine("  ║  DROIDPOD OS ║   OS: ${vm.androidVersionLabel} (${vm.profilePreset})")
                    out += nextLine("  ║   [SANDBOX]  ║   Host: ${t.hostDeviceModel}")
                    out += nextLine("  ║   ${t.primaryAbi.padEnd(10)} ║   CPU: ${t.cpuCores} cores (${t.primaryAbi})")
                    out += nextLine("  ╚══════════════╝   RAM: ${vm.ramGb} GB | Disk: ${vm.storageGb} GB")
                    out += nextLine("                     Battery: ${t.batteryPercent}% (${t.networkLabel})")
                }
                "ls" -> {
                    val target = resolvePath(_terminalCwd.value, args.firstOrNull() ?: ".")
                    val entries = repo.getFilesInDir(vm.id, target)
                    if (entries.isEmpty()) {
                        val single = repo.getFileByPath(vm.id, target)
                        if (single != null && !single.isDirectory) {
                            out += nextLine(single.name)
                        } else if (single == null && target != "/") {
                            out += nextLine("ls: cannot access '$target': No such file or directory", isError = true)
                        }
                    } else {
                        entries.forEach { item ->
                            val suffix = if (item.isDirectory) "/" else "  (${item.sizeBytes}B)"
                            out += nextLine("${if (item.isDirectory) "d" else "-"}  ${item.name}$suffix")
                        }
                    }
                }
                "cd" -> {
                    val arg = args.firstOrNull() ?: "/home/droidpod"
                    val target = resolvePath(_terminalCwd.value, arg)
                    if (target == "/") {
                        _terminalCwd.value = "/"
                    } else {
                        val dir = repo.getFileByPath(vm.id, target)
                        if (dir != null && dir.isDirectory) {
                            _terminalCwd.value = dir.path
                        } else {
                            out += nextLine("cd: $arg: No such directory", isError = true)
                        }
                    }
                }
                "mkdir" -> {
                    val name = args.firstOrNull()
                    if (name == null) {
                        out += nextLine("mkdir: missing operand", isError = true)
                    } else {
                        val target = resolvePath(_terminalCwd.value, name)
                        val parent = target.substringBeforeLast("/").ifEmpty { "/" }
                        val fileName = target.substringAfterLast("/")
                        repo.createOrUpdateFile(vm.id, parent, fileName, isDirectory = true)
                    }
                }
                "touch" -> {
                    val name = args.firstOrNull()
                    if (name == null) {
                        out += nextLine("touch: missing file operand", isError = true)
                    } else {
                        val target = resolvePath(_terminalCwd.value, name)
                        val parent = target.substringBeforeLast("/").ifEmpty { "/" }
                        val fileName = target.substringAfterLast("/")
                        val existing = repo.getFileByPath(vm.id, target)
                        if (existing == null) {
                            repo.createOrUpdateFile(vm.id, parent, fileName, isDirectory = false, content = "")
                        }
                    }
                }
                "cat" -> {
                    val name = args.firstOrNull()
                    if (name == null) {
                        out += nextLine("cat: missing file operand", isError = true)
                    } else {
                        val target = resolvePath(_terminalCwd.value, name)
                        val file = repo.getFileByPath(vm.id, target)
                        when {
                            file == null -> out += nextLine("cat: $name: No such file", isError = true)
                            file.isDirectory -> out += nextLine("cat: $name: Is a directory", isError = true)
                            file.content.isEmpty() -> out += nextLine("(empty file)")
                            else -> file.content.lines().forEach { line -> out += nextLine(line) }
                        }
                    }
                }
                "echo" -> {
                    val redirectIdx = args.indexOf(">")
                    if (redirectIdx > 0 && redirectIdx < args.lastIndex) {
                        val text = args.subList(0, redirectIdx).joinToString(" ")
                        val dest = resolvePath(_terminalCwd.value, args[redirectIdx + 1])
                        val parent = dest.substringBeforeLast("/").ifEmpty { "/" }
                        val fileName = dest.substringAfterLast("/")
                        repo.createOrUpdateFile(vm.id, parent, fileName, isDirectory = false, content = text)
                    } else {
                        out += nextLine(args.joinToString(" "))
                    }
                }
                "rm" -> {
                    val name = args.firstOrNull()
                    if (name == null) {
                        out += nextLine("rm: missing operand", isError = true)
                    } else {
                        val target = resolvePath(_terminalCwd.value, name)
                        if (target == "/" || target == "/home" || target == "/home/droidpod") {
                            out += nextLine("rm: cannot remove protected system directory '$target'", isError = true)
                        } else {
                            repo.deleteFilePath(vm.id, target)
                        }
                    }
                }
                else -> {
                    out += nextLine("$binary: command not found. Type 'help' for commands.", isError = true)
                }
            }

            _terminalLines.value = (_terminalLines.value + out).takeLast(200)
        }
    }

    private fun nextLine(text: String, isCommand: Boolean = false, isError: Boolean = false): TerminalLine {
        terminalLineCounter += 1
        return TerminalLine(id = terminalLineCounter, text = text, isCommand = isCommand, isError = isError)
    }

    private fun resolvePath(cwd: String, raw: String): String {
        val combined = if (raw.startsWith("/")) raw else if (cwd == "/") "/$raw" else "$cwd/$raw"
        val segments = mutableListOf<String>()
        for (part in combined.split("/")) {
            when (part) {
                "", "." -> Unit
                ".." -> if (segments.isNotEmpty()) segments.removeAt(segments.lastIndex)
                else -> segments.add(part)
            }
        }
        return if (segments.isEmpty()) "/" else "/" + segments.joinToString("/")
    }

    private fun splitShellArgs(input: String): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        for (ch in input) {
            when {
                ch == '"' -> inQuotes = !inQuotes
                ch.isWhitespace() && !inQuotes -> {
                    if (current.isNotEmpty()) {
                        result.add(current.toString())
                        current.clear()
                    }
                }
                else -> current.append(ch)
            }
        }
        if (current.isNotEmpty()) result.add(current.toString())
        return result
    }
}
