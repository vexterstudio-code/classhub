package com.example.data.backup

import android.content.Context
import android.net.Uri
import com.example.data.media.MediaStorageManager
import com.example.model.Announcement
import com.example.model.Chapter
import com.example.model.Exam
import com.example.model.FeedItem
import com.example.model.Homework
import com.example.model.MediaCategory
import com.example.model.MediaItem
import com.example.model.Post
import com.example.model.PublicSettings
import com.example.model.StatsData
import com.example.model.StoredSettings
import com.example.model.Subject
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

data class BackupSnapshot(
    val subjects: List<Subject>,
    val chapters: List<Chapter>,
    val posts: List<Post>,
    val announcements: List<Announcement>,
    val homework: List<Homework>,
    val exams: List<Exam>,
    val feedItems: List<FeedItem>,
    val media: List<MediaItem>,
    val stats: StatsData,
    val settings: StoredSettings
)

data class RestoreSummary(
    val restoredJsonCount: Int,
    val restoredMediaCount: Int
)

class BackupManager(
    private val context: Context,
    private val mediaStorage: MediaStorageManager
) {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun exportBackupZip(destinationUri: Uri, snapshot: BackupSnapshot): Result<Unit> {
        return try {
            context.contentResolver.openOutputStream(destinationUri)?.use { out ->
                ZipOutputStream(out).use { zos ->
                    writeJsonEntry(zos, "data/subjects.json", json.encodeToString(snapshot.subjects))
                    writeJsonEntry(zos, "data/chapters.json", json.encodeToString(snapshot.chapters))
                    writeJsonEntry(zos, "data/posts.json", json.encodeToString(snapshot.posts))
                    writeJsonEntry(zos, "data/announcements.json", json.encodeToString(snapshot.announcements))
                    writeJsonEntry(zos, "data/homework.json", json.encodeToString(snapshot.homework))
                    writeJsonEntry(zos, "data/exams.json", json.encodeToString(snapshot.exams))
                    writeJsonEntry(zos, "data/feed_posts.json", json.encodeToString(snapshot.feedItems))
                    writeJsonEntry(zos, "data/media.json", json.encodeToString(snapshot.media))
                    writeJsonEntry(zos, "data/stats.json", json.encodeToString(snapshot.stats))
                    // Export settings without admin credentials, matching ClassHub server.ts
                    writeJsonEntry(zos, "data/settings.json", json.encodeToString(snapshot.settings.toPublic()))

                    val root = mediaStorage.uploadsRoot
                    for (cat in MediaCategory.entries) {
                        val dir = File(root, cat.folder)
                        if (dir.exists() && dir.isDirectory) {
                            dir.listFiles()?.forEach { file ->
                                if (file.isFile) {
                                    zos.putNextEntry(ZipEntry("uploads/${cat.folder}/${file.name}"))
                                    file.inputStream().use { it.copyTo(zos) }
                                    zos.closeEntry()
                                }
                            }
                        }
                    }
                }
            } ?: return Result.failure(IllegalStateException("دسترسی به فایل مقصد امکان‌پذیر نشد."))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun importBackupZip(
        sourceUri: Uri,
        currentSettings: StoredSettings,
        currentSnapshot: BackupSnapshot
    ): Result<Pair<BackupSnapshot, RestoreSummary>> {
        return try {
            var subjects = currentSnapshot.subjects
            var chapters = currentSnapshot.chapters
            var posts = currentSnapshot.posts
            var announcements = currentSnapshot.announcements
            var homework = currentSnapshot.homework
            var exams = currentSnapshot.exams
            var feedItems = currentSnapshot.feedItems
            var media = currentSnapshot.media
            var stats = currentSnapshot.stats
            var settings = currentSettings

            var restoredJsonCount = 0
            var restoredMediaCount = 0

            val allowedCategories = MediaCategory.entries.map { it.folder }.toSet()

            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                ZipInputStream(input).use { zis ->
                    var entry = zis.nextEntry
                    while (entry != null) {
                        if (!entry.isDirectory) {
                            val normalized = entry.name.replace('\\', '/')
                            if (!normalized.contains("..") && !normalized.startsWith("/")) {
                                val bytes = zis.readBytes()
                                if (normalized.startsWith("data/")) {
                                    val base = normalized.substringAfterLast('/')
                                    val text = bytes.toString(Charsets.UTF_8)
                                    when (base) {
                                        "subjects.json" -> {
                                            subjects = json.decodeFromString(text)
                                            restoredJsonCount++
                                        }
                                        "chapters.json" -> {
                                            chapters = json.decodeFromString(text)
                                            restoredJsonCount++
                                        }
                                        "posts.json" -> {
                                            posts = json.decodeFromString(text)
                                            restoredJsonCount++
                                        }
                                        "announcements.json" -> {
                                            announcements = json.decodeFromString(text)
                                            restoredJsonCount++
                                        }
                                        "homework.json" -> {
                                            homework = json.decodeFromString(text)
                                            restoredJsonCount++
                                        }
                                        "exams.json" -> {
                                            exams = json.decodeFromString(text)
                                            restoredJsonCount++
                                        }
                                        "feed_posts.json" -> {
                                            feedItems = json.decodeFromString(text)
                                            restoredJsonCount++
                                        }
                                        "media.json" -> {
                                            media = json.decodeFromString(text)
                                            restoredJsonCount++
                                        }
                                        "stats.json" -> {
                                            stats = json.decodeFromString(text)
                                            restoredJsonCount++
                                        }
                                        "settings.json" -> {
                                            val pub = json.decodeFromString<PublicSettings>(text)
                                            settings = StoredSettings(
                                                schoolName = pub.schoolName,
                                                className = pub.className,
                                                academicYear = pub.academicYear,
                                                tagline = pub.tagline,
                                                maxUploadSizeMB = pub.maxUploadSizeMB,
                                                allowedExtensions = pub.allowedExtensions,
                                                adminCredential = currentSettings.adminCredential
                                            )
                                            restoredJsonCount++
                                        }
                                    }
                                } else if (normalized.startsWith("uploads/")) {
                                    val parts = normalized.split('/')
                                    if (parts.size == 3) {
                                        val cat = parts[1]
                                        val fname = File(parts[2]).name
                                        val ext = fname.substringAfterLast('.', "").lowercase()
                                        if (allowedCategories.contains(cat) &&
                                            ext.isNotBlank() &&
                                            !MediaStorageManager.BLOCKED_EXTENSIONS.contains(ext)
                                        ) {
                                            val check = mediaStorage.validateCategoryAndMagic(ext, bytes)
                                            if (check != null) {
                                                val catDir = File(mediaStorage.uploadsRoot, cat).canonicalFile
                                                val dest = File(catDir, fname).canonicalFile
                                                if (dest.path.startsWith(catDir.path + File.separator)) {
                                                    dest.writeBytes(bytes)
                                                    restoredMediaCount++
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        zis.closeEntry()
                        entry = zis.nextEntry
                    }
                }
            } ?: return Result.failure(IllegalStateException("فایل پشتیبان قابل خواندن نیست."))

            val restoredSnapshot = BackupSnapshot(
                subjects = subjects,
                chapters = chapters,
                posts = posts,
                announcements = announcements,
                homework = homework,
                exams = exams,
                feedItems = feedItems,
                media = media,
                stats = stats,
                settings = settings
            )
            Result.success(restoredSnapshot to RestoreSummary(restoredJsonCount, restoredMediaCount))
        } catch (e: Exception) {
            Result.failure(IllegalArgumentException("فایل پشتیبان نامعتبر یا آسیب‌دیده است."))
        }
    }

    private fun writeJsonEntry(zos: ZipOutputStream, name: String, content: String) {
        zos.putNextEntry(ZipEntry(name))
        zos.write(content.toByteArray(Charsets.UTF_8))
        zos.closeEntry()
    }
}
