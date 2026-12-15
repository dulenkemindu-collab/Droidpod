package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        VirtualPhoneEntity::class,
        VirtualNoteEntity::class,
        VirtualFileEntity::class,
        VirtualBookmarkEntity::class,
        VirtualPhotoEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class DroidPodDatabase : RoomDatabase() {
    abstract fun virtualPhoneDao(): VirtualPhoneDao
    abstract fun virtualNoteDao(): VirtualNoteDao
    abstract fun virtualFileDao(): VirtualFileDao
    abstract fun virtualBookmarkDao(): VirtualBookmarkDao
    abstract fun virtualPhotoDao(): VirtualPhotoDao

    companion object {
        @Volatile
        private var INSTANCE: DroidPodDatabase? = null

        fun getInstance(context: Context): DroidPodDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    DroidPodDatabase::class.java,
                    "droidpod_vm.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
