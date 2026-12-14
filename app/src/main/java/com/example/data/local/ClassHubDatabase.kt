package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        FeedItemEntity::class,
        MediaItemEntity::class,
        SubjectEntity::class,
        ChapterEntity::class,
        PostEntity::class,
        HomeworkEntity::class,
        ExamEntity::class,
        AnnouncementEntity::class,
        AppStateEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ClassHubDatabase : RoomDatabase() {
    abstract fun classHubDao(): ClassHubDao

    companion object {
        @Volatile
        private var INSTANCE: ClassHubDatabase? = null

        fun getInstance(context: Context): ClassHubDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ClassHubDatabase::class.java,
                    "classhub.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
