package com.example.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface VirtualPhoneDao {
    @Query("SELECT * FROM virtual_phones ORDER BY lastLaunchedAt DESC, id ASC")
    fun observeAllPhones(): Flow<List<VirtualPhoneEntity>>

    @Query("SELECT * FROM virtual_phones WHERE id = :vmId LIMIT 1")
    fun observePhone(vmId: Long): Flow<VirtualPhoneEntity?>

    @Query("SELECT COUNT(*) FROM virtual_phones")
    suspend fun countPhones(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPhone(phone: VirtualPhoneEntity): Long

    @Update
    suspend fun updatePhone(phone: VirtualPhoneEntity)

    @Query("UPDATE virtual_phones SET lastLaunchedAt = :timestamp WHERE id = :vmId")
    suspend fun updateLastLaunched(vmId: Long, timestamp: Long)

    @Query("DELETE FROM virtual_phones WHERE id = :vmId")
    suspend fun deletePhone(vmId: Long)
}

@Dao
interface VirtualNoteDao {
    @Query("SELECT * FROM virtual_notes WHERE vmId = :vmId ORDER BY isPinned DESC, updatedAt DESC")
    fun observeNotes(vmId: Long): Flow<List<VirtualNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNote(note: VirtualNoteEntity): Long

    @Query("DELETE FROM virtual_notes WHERE id = :noteId")
    suspend fun deleteNote(noteId: Long)

    @Query("DELETE FROM virtual_notes WHERE vmId = :vmId")
    suspend fun deleteAllForVm(vmId: Long)
}

@Dao
interface VirtualFileDao {
    @Query("SELECT * FROM virtual_files WHERE vmId = :vmId AND parentPath = :parentPath ORDER BY isDirectory DESC, name ASC")
    fun observeFilesInDir(vmId: Long, parentPath: String): Flow<List<VirtualFileEntity>>

    @Query("SELECT * FROM virtual_files WHERE vmId = :vmId ORDER BY isDirectory DESC, path ASC")
    fun observeAllFiles(vmId: Long): Flow<List<VirtualFileEntity>>

    @Query("SELECT * FROM virtual_files WHERE vmId = :vmId AND parentPath = :parentPath ORDER BY isDirectory DESC, name ASC")
    suspend fun getFilesInDir(vmId: Long, parentPath: String): List<VirtualFileEntity>

    @Query("SELECT * FROM virtual_files WHERE vmId = :vmId AND path = :path LIMIT 1")
    suspend fun getFileByPath(vmId: Long, path: String): VirtualFileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFile(file: VirtualFileEntity): Long

    @Query("DELETE FROM virtual_files WHERE vmId = :vmId AND (path = :path OR path LIKE :childPrefix)")
    suspend fun deleteByPathRecursive(vmId: Long, path: String, childPrefix: String)

    @Query("DELETE FROM virtual_files WHERE vmId = :vmId")
    suspend fun deleteAllForVm(vmId: Long)
}

@Dao
interface VirtualBookmarkDao {
    @Query("SELECT * FROM virtual_bookmarks WHERE vmId = :vmId ORDER BY isPinnedToHome DESC, createdAt DESC")
    fun observeBookmarks(vmId: Long): Flow<List<VirtualBookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: VirtualBookmarkEntity): Long

    @Query("UPDATE virtual_bookmarks SET isPinnedToHome = :pinned WHERE id = :id")
    suspend fun setPinned(id: Long, pinned: Boolean)

    @Query("DELETE FROM virtual_bookmarks WHERE id = :id")
    suspend fun deleteBookmark(id: Long)

    @Query("DELETE FROM virtual_bookmarks WHERE vmId = :vmId")
    suspend fun deleteAllForVm(vmId: Long)
}

@Dao
interface VirtualPhotoDao {
    @Query("SELECT * FROM virtual_photos WHERE vmId = :vmId ORDER BY addedAt DESC")
    fun observePhotos(vmId: Long): Flow<List<VirtualPhotoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPhoto(photo: VirtualPhotoEntity): Long

    @Delete
    suspend fun deletePhoto(photo: VirtualPhotoEntity)

    @Query("DELETE FROM virtual_photos WHERE vmId = :vmId")
    suspend fun deleteAllForVm(vmId: Long)
}
