package com.example.model

import kotlinx.serialization.Serializable

@Serializable
enum class FeedSection(val key: String) {
    VIRTUAL_CLASS("virtual_class"),
    HOMEWORK("homework"),
    NEWS("news");

    companion object {
        fun fromKey(key: String?): FeedSection? = entries.find { it.key == key }
    }
}

@Serializable
data class FeedAttachment(
    val id: String,
    val url: String,
    val originalName: String,
    val mimeType: String,
    val size: Long,
    val kind: String // "image" or "file"
)

@Serializable
data class FeedItem(
    val id: String,
    val section: String, // "virtual_class", "homework", "news"
    val subjectName: String = "",
    val dayOfWeek: String = "",
    val persianDate: String = "",
    val title: String? = null,
    val text: String = "",
    val linkUrl: String? = null,
    val linkTitle: String? = null,
    val images: List<FeedAttachment> = emptyList(),
    val files: List<FeedAttachment> = emptyList(),
    val replyToId: String? = null,
    val important: Boolean = false,
    val createdAt: String = "",
    val updatedAt: String = ""
)

@Serializable
enum class MediaCategory(val folder: String) {
    IMAGES("images"),
    PDF("pdf"),
    VIDEOS("videos"),
    DOCUMENTS("documents");

    companion object {
        fun fromFolder(folder: String?): MediaCategory =
            entries.find { it.folder == folder } ?: DOCUMENTS
    }
}

@Serializable
data class MediaItem(
    val id: String,
    val filename: String,
    val originalName: String,
    val category: String, // "images", "pdf", "videos", "documents"
    val mimeType: String,
    val size: Long,
    val url: String,
    val uploadedAt: String
)

@Serializable
data class QaItem(
    val question: String = "",
    val answer: String = ""
)

@Serializable
data class PostBlock(
    val id: String,
    val type: String, // text, note, image, pdf, video_file, video_url, link, qa, homework, announcement
    val title: String? = null,
    val content: String? = null,
    val url: String? = null,
    val caption: String? = null,
    val fileSize: Long? = null,
    val items: List<QaItem>? = null,
    val dueDate: String? = null
)

@Serializable
data class Attachment(
    val id: String,
    val title: String,
    val url: String,
    val mimeType: String,
    val size: Long = 0L
)

@Serializable
data class Subject(
    val id: String,
    val title: String,
    val description: String = "",
    val teacher: String = "",
    val order: Int = 0,
    val createdAt: String = "",
    val updatedAt: String = ""
)

@Serializable
data class Chapter(
    val id: String,
    val subjectId: String,
    val title: String,
    val description: String = "",
    val order: Int = 0,
    val createdAt: String = "",
    val updatedAt: String = ""
)

@Serializable
data class Post(
    val id: String,
    val subjectId: String,
    val chapterId: String,
    val title: String,
    val description: String = "",
    val contentType: String = "text",
    val blocks: List<PostBlock> = emptyList(),
    val thumbnailUrl: String? = null,
    val attachments: List<Attachment> = emptyList(),
    val published: Boolean = true,
    val order: Int = 0,
    val views: Int = 0,
    val publishedAt: String = "",
    val createdAt: String = "",
    val updatedAt: String = ""
)

@Serializable
data class Announcement(
    val id: String,
    val title: String,
    val content: String,
    val important: Boolean = false,
    val publishedAt: String = "",
    val createdAt: String = ""
)

@Serializable
data class Homework(
    val id: String,
    val title: String,
    val description: String = "",
    val subjectId: String = "",
    val chapterId: String = "",
    val dueDate: String = "",
    val attachments: List<Attachment> = emptyList(),
    val createdAt: String = ""
)

@Serializable
data class Exam(
    val id: String,
    val subjectId: String,
    val title: String,
    val examDate: String,
    val examTime: String = "",
    val location: String = "",
    val notes: String = "",
    val createdAt: String = ""
)

@Serializable
data class ActivityLog(
    val id: String,
    val action: String,
    val target: String,
    val timestamp: String
)

@Serializable
data class StatsData(
    val totalVisits: Int = 0,
    val dailyVisits: Map<String, Int> = emptyMap(),
    val activities: List<ActivityLog> = emptyList()
)

@Serializable
data class AdminCredential(
    val username: String,
    val passwordHash: String,
    val salt: String,
    val createdAt: String
)

@Serializable
data class PublicSettings(
    val schoolName: String = "دبیرستان شهید رجایی",
    val className: String = "کلاس هشتم دو",
    val academicYear: String = "۱۴۰۵–۱۴۰۶",
    val tagline: String = "تمام مطالب کلاس، یک‌جا و همیشه در دسترس",
    val maxUploadSizeMB: Int = 25,
    val allowedExtensions: List<String> = DEFAULT_ALLOWED_EXTENSIONS
)

@Serializable
data class StoredSettings(
    val schoolName: String = "دبیرستان شهید رجایی",
    val className: String = "کلاس هشتم دو",
    val academicYear: String = "۱۴۰۵–۱۴۰۶",
    val tagline: String = "تمام مطالب کلاس، یک‌جا و همیشه در دسترس",
    val maxUploadSizeMB: Int = 25,
    val allowedExtensions: List<String> = DEFAULT_ALLOWED_EXTENSIONS,
    val adminCredential: AdminCredential? = null
) {
    fun toPublic(): PublicSettings = PublicSettings(
        schoolName = schoolName,
        className = className,
        academicYear = academicYear,
        tagline = tagline,
        maxUploadSizeMB = maxUploadSizeMB,
        allowedExtensions = allowedExtensions
    )
}

val DEFAULT_ALLOWED_EXTENSIONS = listOf(
    "jpg", "jpeg", "png", "webp", "gif",
    "pdf", "mp4", "webm",
    "mp3", "ogg", "wav", "m4a",
    "docx", "pptx", "xlsx", "txt", "zip"
)

data class EnrichedSubject(
    val subject: Subject,
    val chapterCount: Int,
    val postCount: Int
)

data class EnrichedChapter(
    val chapter: Chapter,
    val postCount: Int
)

data class EnrichedPost(
    val post: Post,
    val subjectTitle: String,
    val chapterTitle: String
)

data class EnrichedHomework(
    val homework: Homework,
    val subjectTitle: String,
    val chapterTitle: String
)

data class EnrichedExam(
    val exam: Exam,
    val subjectTitle: String
)

data class SearchResult(
    val subjects: List<Subject> = emptyList(),
    val chapters: List<Pair<Chapter, String>> = emptyList(),
    val posts: List<EnrichedPost> = emptyList(),
    val homework: List<EnrichedHomework> = emptyList(),
    val announcements: List<Announcement> = emptyList(),
    val feedItems: List<FeedItem> = emptyList()
)

data class AuthStatus(
    val needsSetup: Boolean,
    val envConfigured: Boolean
)
