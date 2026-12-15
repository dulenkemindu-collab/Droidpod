package com.example.data.repo

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import com.example.data.db.DroidPodDatabase
import com.example.data.db.VirtualBookmarkEntity
import com.example.data.db.VirtualFileEntity
import com.example.data.db.VirtualNoteEntity
import com.example.data.db.VirtualPhoneEntity
import com.example.data.db.VirtualPhotoEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

data class HostTelemetry(
    val batteryPercent: Int,
    val isCharging: Boolean,
    val networkLabel: String,
    val isOnline: Boolean,
    val cpuCores: Int,
    val primaryAbi: String,
    val totalRamGb: String,
    val availableRamGb: String,
    val freeStorageGb: String,
    val hostDeviceModel: String,
    val hostAndroidVersion: String,
)

class DroidPodRepository(private val context: Context) {
    private val db = DroidPodDatabase.getInstance(context)
    private val phoneDao = db.virtualPhoneDao()
    private val noteDao = db.virtualNoteDao()
    private val fileDao = db.virtualFileDao()
    private val bookmarkDao = db.virtualBookmarkDao()
    private val photoDao = db.virtualPhotoDao()

    fun observePhones(): Flow<List<VirtualPhoneEntity>> = phoneDao.observeAllPhones()
    fun observePhone(vmId: Long): Flow<VirtualPhoneEntity?> = phoneDao.observePhone(vmId)
    fun observeNotes(vmId: Long): Flow<List<VirtualNoteEntity>> = noteDao.observeNotes(vmId)
    fun observeAllFiles(vmId: Long): Flow<List<VirtualFileEntity>> = fileDao.observeAllFiles(vmId)
    fun observeFilesInDir(vmId: Long, parentPath: String): Flow<List<VirtualFileEntity>> =
        fileDao.observeFilesInDir(vmId, parentPath)
    fun observeBookmarks(vmId: Long): Flow<List<VirtualBookmarkEntity>> = bookmarkDao.observeBookmarks(vmId)
    fun observePhotos(vmId: Long): Flow<List<VirtualPhotoEntity>> = photoDao.observePhotos(vmId)

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (phoneDao.countPhones() == 0) {
            val now = System.currentTimeMillis()
            val pixelId = phoneDao.insertPhone(
                VirtualPhoneEntity(
                    name = "Pixel Sandbox",
                    profilePreset = "Pixel 9 Profile",
                    androidVersionLabel = "Android 15",
                    ramGb = 4,
                    storageGb = 64,
                    wallpaperId = "aurora",
                    isDarkMode = true,
                    bezelFrameMode = false,
                    createdAt = now - 86_400_000L,
                    lastLaunchedAt = now
                )
            )
            seedVmDefaults(pixelId, "Pixel Sandbox")

            val workId = phoneDao.insertPhone(
                VirtualPhoneEntity(
                    name = "Work Phone",
                    profilePreset = "Isolated Workspace",
                    androidVersionLabel = "Android 14",
                    ramGb = 6,
                    storageGb = 128,
                    wallpaperId = "cyber",
                    isDarkMode = true,
                    bezelFrameMode = true,
                    createdAt = now - 172_800_000L,
                    lastLaunchedAt = now - 3_600_000L
                )
            )
            seedVmDefaults(workId, "Work Phone")
        }
    }

    suspend fun createVirtualPhone(
        name: String,
        profilePreset: String,
        androidVersionLabel: String,
        ramGb: Int,
        storageGb: Int,
        wallpaperId: String,
        isDarkMode: Boolean,
        bezelFrameMode: Boolean,
        pinCode: String?,
    ): Long = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val id = phoneDao.insertPhone(
            VirtualPhoneEntity(
                name = name.trim().ifEmpty { "Virtual Phone" },
                profilePreset = profilePreset,
                androidVersionLabel = androidVersionLabel,
                ramGb = ramGb,
                storageGb = storageGb,
                wallpaperId = wallpaperId,
                isDarkMode = isDarkMode,
                bezelFrameMode = bezelFrameMode,
                pinCode = pinCode?.takeIf { it.length == 4 },
                createdAt = now,
                lastLaunchedAt = now
            )
        )
        seedVmDefaults(id, name.trim().ifEmpty { "Virtual Phone" })
        id
    }

    suspend fun updatePhone(phone: VirtualPhoneEntity) = withContext(Dispatchers.IO) {
        phoneDao.updatePhone(phone)
    }

    suspend fun markLaunched(vmId: Long) = withContext(Dispatchers.IO) {
        phoneDao.updateLastLaunched(vmId, System.currentTimeMillis())
    }

    suspend fun deleteVirtualPhone(vmId: Long) = withContext(Dispatchers.IO) {
        phoneDao.deletePhone(vmId)
        val vaultDir = File(context.filesDir, "vm_vault/$vmId")
        if (vaultDir.exists()) {
            vaultDir.deleteRecursively()
        }
    }

    suspend fun factoryResetVm(vmId: Long, vmName: String) = withContext(Dispatchers.IO) {
        noteDao.deleteAllForVm(vmId)
        fileDao.deleteAllForVm(vmId)
        bookmarkDao.deleteAllForVm(vmId)
        photoDao.deleteAllForVm(vmId)
        val vaultDir = File(context.filesDir, "vm_vault/$vmId")
        if (vaultDir.exists()) {
            vaultDir.deleteRecursively()
        }
        seedVmDefaults(vmId, vmName)
    }

    private suspend fun seedVmDefaults(vmId: Long, vmName: String) {
        val dirs = listOf(
            Triple("/home", "/", "home"),
            Triple("/home/droidpod", "/home", "droidpod"),
            Triple("/home/droidpod/documents", "/home/droidpod", "documents"),
            Triple("/home/droidpod/downloads", "/home/droidpod", "downloads"),
            Triple("/etc", "/", "etc"),
        )
        dirs.forEach { (path, parent, name) ->
            fileDao.upsertFile(
                VirtualFileEntity(
                    vmId = vmId,
                    path = path,
                    parentPath = parent,
                    name = name,
                    isDirectory = true,
                )
            )
        }

        val readmeText = """
            Welcome to $vmName (DroidPod Virtual Environment)
            ===================================================
            This filesystem is isolated to this virtual phone instance.
            Try opening Terminal and running:
              ls, cd documents, cat /home/droidpod/readme.txt, neofetch
        """.trimIndent()
        fileDao.upsertFile(
            VirtualFileEntity(
                vmId = vmId,
                path = "/home/droidpod/readme.txt",
                parentPath = "/home/droidpod",
                name = "readme.txt",
                isDirectory = false,
                content = readmeText,
                sizeBytes = readmeText.toByteArray().size.toLong()
            )
        )

        val confText = "vm.name=$vmName\nvm.sandbox=isolated\nweb.engine=chromium_webview\n"
        fileDao.upsertFile(
            VirtualFileEntity(
                vmId = vmId,
                path = "/etc/system.conf",
                parentPath = "/etc",
                name = "system.conf",
                isDirectory = false,
                content = confText,
                sizeBytes = confText.toByteArray().size.toLong()
            )
        )

        noteDao.upsertNote(
            VirtualNoteEntity(
                vmId = vmId,
                title = "Getting Started in $vmName",
                content = "Everything inside this virtual phone—notes, files, browser bookmarks, and photo vault—is saved privately to this profile.\n\nUse the bottom navigation bar to switch apps or return to Host Manager anytime.",
                isPinned = true
            )
        )

        bookmarkDao.insertBookmark(
            VirtualBookmarkEntity(
                vmId = vmId,
                title = "DuckDuckGo",
                url = "https://duckduckgo.com",
                isPinnedToHome = true,
                accentHex = 0xFFFF6D3F
            )
        )
        bookmarkDao.insertBookmark(
            VirtualBookmarkEntity(
                vmId = vmId,
                title = "Wikipedia",
                url = "https://en.m.wikipedia.org",
                isPinnedToHome = true,
                accentHex = 0xFF4FC3F7
            )
        )
    }

    // Notes
    suspend fun upsertNote(note: VirtualNoteEntity) = withContext(Dispatchers.IO) {
        noteDao.upsertNote(note.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteNote(noteId: Long) = withContext(Dispatchers.IO) {
        noteDao.deleteNote(noteId)
    }

    // Virtual Filesystem
    suspend fun getFilesInDir(vmId: Long, parentPath: String): List<VirtualFileEntity> =
        withContext(Dispatchers.IO) { fileDao.getFilesInDir(vmId, parentPath) }

    suspend fun getFileByPath(vmId: Long, path: String): VirtualFileEntity? =
        withContext(Dispatchers.IO) { fileDao.getFileByPath(vmId, path) }

    suspend fun createOrUpdateFile(
        vmId: Long,
        parentPath: String,
        name: String,
        isDirectory: Boolean,
        content: String = "",
    ): VirtualFileEntity = withContext(Dispatchers.IO) {
        val cleanName = name.trim().replace("/", "_")
        val fullPath = if (parentPath == "/") "/$cleanName" else "$parentPath/$cleanName"
        val existing = fileDao.getFileByPath(vmId, fullPath)
        val entity = VirtualFileEntity(
            id = existing?.id ?: 0,
            vmId = vmId,
            path = fullPath,
            parentPath = parentPath,
            name = cleanName,
            isDirectory = isDirectory,
            content = content,
            sizeBytes = if (isDirectory) 0L else content.toByteArray().size.toLong(),
            updatedAt = System.currentTimeMillis()
        )
        val rowId = fileDao.upsertFile(entity)
        entity.copy(id = rowId)
    }

    suspend fun deleteFilePath(vmId: Long, path: String) = withContext(Dispatchers.IO) {
        if (path != "/" && path != "/home" && path != "/home/droidpod") {
            fileDao.deleteByPathRecursive(vmId, path, "$path/%")
        }
    }

    // Bookmarks & Pinned Web Apps
    suspend fun addBookmark(
        vmId: Long,
        title: String,
        url: String,
        pinToHome: Boolean = false,
        accentHex: Long = 0xFF00E5FF,
    ) = withContext(Dispatchers.IO) {
        val normalizedUrl = if (url.startsWith("http://") || url.startsWith("https://")) url else "https://$url"
        bookmarkDao.insertBookmark(
            VirtualBookmarkEntity(
                vmId = vmId,
                title = title.trim().ifEmpty { normalizedUrl },
                url = normalizedUrl,
                isPinnedToHome = pinToHome,
                accentHex = accentHex
            )
        )
    }

    suspend fun togglePinBookmark(id: Long, pinned: Boolean) = withContext(Dispatchers.IO) {
        bookmarkDao.setPinned(id, pinned)
    }

    suspend fun deleteBookmark(id: Long) = withContext(Dispatchers.IO) {
        bookmarkDao.deleteBookmark(id)
    }

    // Photo Vault (Zero-Permission Photo Picker import into app-private VM directory)
    suspend fun importPhotoToVault(vmId: Long, uri: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            val vaultDir = File(context.filesDir, "vm_vault/$vmId")
            if (!vaultDir.exists()) vaultDir.mkdirs()
            val fileName = "vault_${UUID.randomUUID().toString().take(8)}.jpg"
            val destFile = File(vaultDir, fileName)
            context.contentResolver.openInputStream(uri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext false

            photoDao.insertPhoto(
                VirtualPhotoEntity(
                    vmId = vmId,
                    fileName = fileName,
                    localFilePath = destFile.absolutePath,
                    sizeBytes = destFile.length()
                )
            )
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun deleteVaultPhoto(photo: VirtualPhotoEntity) = withContext(Dispatchers.IO) {
        photoDao.deletePhoto(photo)
        runCatching { File(photo.localFilePath).delete() }
    }

    fun readHostTelemetry(): HostTelemetry {
        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val pct = if (level >= 0 && scale > 0) ((level * 100f) / scale).toInt().coerceIn(0, 100) else 85
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL

        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork
        val caps = network?.let { cm.getNetworkCapabilities(it) }
        val (online, netLabel) = when {
            caps == null -> false to "Offline"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> true to "Wi-Fi"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> true to "5G/LTE"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> true to "Ethernet"
            else -> true to "Online"
        }

        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am.getMemoryInfo(memInfo)
        val totalRam = String.format("%.1f GB", memInfo.totalMem / (1024.0 * 1024.0 * 1024.0))
        val availRam = String.format("%.1f GB", memInfo.availMem / (1024.0 * 1024.0 * 1024.0))

        val stat = StatFs(Environment.getDataDirectory().path)
        val freeBytes = stat.availableBytes
        val freeStorage = String.format("%.1f GB", freeBytes / (1024.0 * 1024.0 * 1024.0))

        val abi = Build.SUPPORTED_ABIS.firstOrNull() ?: "arm64-v8a"
        val cores = Runtime.getRuntime().availableProcessors()

        return HostTelemetry(
            batteryPercent = pct,
            isCharging = isCharging,
            networkLabel = netLabel,
            isOnline = online,
            cpuCores = cores,
            primaryAbi = abi,
            totalRamGb = totalRam,
            availableRamGb = availRam,
            freeStorageGb = freeStorage,
            hostDeviceModel = "${Build.MANUFACTURER.replaceFirstChar { it.uppercase() }} ${Build.MODEL}",
            hostAndroidVersion = "Android ${Build.VERSION.RELEASE}"
        )
    }
}
