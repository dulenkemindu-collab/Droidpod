package com.example.data.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "virtual_phones")
data class VirtualPhoneEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val profilePreset: String,
    val androidVersionLabel: String,
    val ramGb: Int,
    val storageGb: Int,
    val wallpaperId: String,
    val isDarkMode: Boolean = true,
    val bezelFrameMode: Boolean = false,
    val pinCode: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val lastLaunchedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "virtual_notes",
    foreignKeys = [
        ForeignKey(
            entity = VirtualPhoneEntity::class,
            parentColumns = ["id"],
            childColumns = ["vmId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("vmId")]
)
data class VirtualNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val vmId: Long,
    val title: String,
    val content: String,
    val isPinned: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "virtual_files",
    foreignKeys = [
        ForeignKey(
            entity = VirtualPhoneEntity::class,
            parentColumns = ["id"],
            childColumns = ["vmId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("vmId"), Index("parentPath")]
)
data class VirtualFileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val vmId: Long,
    val path: String,
    val parentPath: String,
    val name: String,
    val isDirectory: Boolean,
    val content: String = "",
    val sizeBytes: Long = 0L,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "virtual_bookmarks",
    foreignKeys = [
        ForeignKey(
            entity = VirtualPhoneEntity::class,
            parentColumns = ["id"],
            childColumns = ["vmId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("vmId")]
)
data class VirtualBookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val vmId: Long,
    val title: String,
    val url: String,
    val isPinnedToHome: Boolean = false,
    val accentHex: Long = 0xFF00E5FF,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "virtual_photos",
    foreignKeys = [
        ForeignKey(
            entity = VirtualPhoneEntity::class,
            parentColumns = ["id"],
            childColumns = ["vmId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("vmId")]
)
data class VirtualPhotoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val vmId: Long,
    val fileName: String,
    val localFilePath: String,
    val sizeBytes: Long,
    val addedAt: Long = System.currentTimeMillis(),
)
