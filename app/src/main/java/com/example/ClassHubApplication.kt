package com.example

import android.app.Application
import com.example.data.backup.BackupManager
import com.example.data.local.ClassHubDatabase
import com.example.data.media.MediaStorageManager
import com.example.data.repository.ClassHubRepository

class ClassHubApplication : Application() {
    val database: ClassHubDatabase by lazy { ClassHubDatabase.getInstance(this) }
    val mediaStorage: MediaStorageManager by lazy { MediaStorageManager(this) }
    val backupManager: BackupManager by lazy { BackupManager(this, mediaStorage) }
    val repository: ClassHubRepository by lazy {
        ClassHubRepository(
            dao = database.classHubDao(),
            mediaStorage = mediaStorage,
            backupManager = backupManager
        )
    }
}
