package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "feed_items")
data class FeedItemEntity(
    @PrimaryKey val id: String,
    val section: String,
    val subjectName: String,
    val dayOfWeek: String,
    val persianDate: String,
    val title: String?,
    val text: String,
    val linkUrl: String?,
    val linkTitle: String?,
    val imagesJson: String,
    val filesJson: String,
    val replyToId: String?,
    val important: Boolean,
    val createdAt: String,
    val updatedAt: String
)

@Entity(tableName = "media_items")
data class MediaItemEntity(
    @PrimaryKey val id: String,
    val filename: String,
    val originalName: String,
    val category: String,
    val mimeType: String,
    val size: Long,
    val url: String,
    val uploadedAt: String
)

@Entity(tableName = "subjects")
data class SubjectEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val teacher: String,
    val sortOrder: Int,
    val createdAt: String,
    val updatedAt: String
)

@Entity(tableName = "chapters")
data class ChapterEntity(
    @PrimaryKey val id: String,
    val subjectId: String,
    val title: String,
    val description: String,
    val sortOrder: Int,
    val createdAt: String,
    val updatedAt: String
)

@Entity(tableName = "posts")
data class PostEntity(
    @PrimaryKey val id: String,
    val subjectId: String,
    val chapterId: String,
    val title: String,
    val description: String,
    val contentType: String,
    val blocksJson: String,
    val thumbnailUrl: String?,
    val attachmentsJson: String,
    val published: Boolean,
    val sortOrder: Int,
    val views: Int,
    val publishedAt: String,
    val createdAt: String,
    val updatedAt: String
)

@Entity(tableName = "homework")
data class HomeworkEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val subjectId: String,
    val chapterId: String,
    val dueDate: String,
    val attachmentsJson: String,
    val createdAt: String
)

@Entity(tableName = "exams")
data class ExamEntity(
    @PrimaryKey val id: String,
    val subjectId: String,
    val title: String,
    val examDate: String,
    val examTime: String,
    val location: String,
    val notes: String,
    val createdAt: String
)

@Entity(tableName = "announcements")
data class AnnouncementEntity(
    @PrimaryKey val id: String,
    val title: String,
    val content: String,
    val important: Boolean,
    val publishedAt: String,
    val createdAt: String
)

@Entity(tableName = "app_state")
data class AppStateEntity(
    @PrimaryKey val id: String = "singleton",
    val settingsJson: String,
    val statsJson: String
)
