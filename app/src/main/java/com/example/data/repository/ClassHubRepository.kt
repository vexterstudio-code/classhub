package com.example.data.repository

import android.net.Uri
import com.example.data.auth.PasswordHasher
import com.example.data.backup.BackupManager
import com.example.data.backup.BackupSnapshot
import com.example.data.backup.RestoreSummary
import com.example.data.local.AnnouncementEntity
import com.example.data.local.AppStateEntity
import com.example.data.local.ChapterEntity
import com.example.data.local.ClassHubDao
import com.example.data.local.ExamEntity
import com.example.data.local.FeedItemEntity
import com.example.data.local.HomeworkEntity
import com.example.data.local.MediaItemEntity
import com.example.data.local.PostEntity
import com.example.data.local.SubjectEntity
import com.example.data.media.MediaStorageManager
import com.example.model.ActivityLog
import com.example.model.AdminCredential
import com.example.model.Announcement
import com.example.model.Attachment
import com.example.model.AuthStatus
import com.example.model.Chapter
import com.example.model.EnrichedHomework
import com.example.model.EnrichedPost
import com.example.model.Exam
import com.example.model.FeedAttachment
import com.example.model.FeedItem
import com.example.model.Homework
import com.example.model.MediaItem
import com.example.model.Post
import com.example.model.PostBlock
import com.example.model.PublicSettings
import com.example.model.SearchResult
import com.example.model.StatsData
import com.example.model.StoredSettings
import com.example.model.Subject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

class ClassHubRepository(
    private val dao: ClassHubDao,
    val mediaStorage: MediaStorageManager,
    private val backupManager: BackupManager
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    val feedItemsFlow: Flow<List<FeedItem>> = dao.observeAllFeedItems().map { list ->
        list.map { it.toModel() }
    }

    val mediaItemsFlow: Flow<List<MediaItem>> = dao.observeAllMedia().map { list ->
        list.map { it.toModel() }
    }

    val subjectsFlow: Flow<List<Subject>> = dao.observeAllSubjects().map { list ->
        list.map { it.toModel() }
    }

    val chaptersFlow: Flow<List<Chapter>> = dao.observeAllChapters().map { list ->
        list.map { it.toModel() }
    }

    val postsFlow: Flow<List<Post>> = dao.observeAllPosts().map { list ->
        list.map { it.toModel() }
    }

    val homeworkFlow: Flow<List<Homework>> = dao.observeAllHomework().map { list ->
        list.map { it.toModel() }
    }

    val examsFlow: Flow<List<Exam>> = dao.observeAllExams().map { list ->
        list.map { it.toModel() }
    }

    val announcementsFlow: Flow<List<Announcement>> = dao.observeAllAnnouncements().map { list ->
        list.map { it.toModel() }
    }

    val settingsFlow: Flow<StoredSettings> = dao.observeAppState().map { state ->
        state?.let { decodeSettings(it.settingsJson) } ?: StoredSettings()
    }

    val statsFlow: Flow<StatsData> = dao.observeAppState().map { state ->
        state?.let { decodeStats(it.statsJson) } ?: StatsData()
    }

    suspend fun ensureInitializedAndTrackVisit() {
        val current = dao.getAppStateOnce()
        val settings = current?.let { decodeSettings(it.settingsJson) } ?: StoredSettings()
        val stats = current?.let { decodeStats(it.statsJson) } ?: StatsData()
        val todayKey = LocalDate.now().toString()
        val updatedDaily = stats.dailyVisits.toMutableMap().apply {
            put(todayKey, (get(todayKey) ?: 0) + 1)
        }
        val updatedStats = stats.copy(
            totalVisits = stats.totalVisits + 1,
            dailyVisits = updatedDaily
        )
        dao.upsertAppState(
            AppStateEntity(
                settingsJson = json.encodeToString(settings),
                statsJson = json.encodeToString(updatedStats)
            )
        )
    }

    suspend fun getAuthStatus(): AuthStatus {
        val envConfigured = PasswordHasher.isEnvAdminConfigured()
        if (envConfigured) {
            return AuthStatus(needsSetup = false, envConfigured = true)
        }
        val state = dao.getAppStateOnce()
        val settings = state?.let { decodeSettings(it.settingsJson) } ?: StoredSettings()
        return AuthStatus(
            needsSetup = settings.adminCredential == null,
            envConfigured = false
        )
    }

    suspend fun setupInitialAdmin(username: String, password: String): Result<String> {
        if (PasswordHasher.isEnvAdminConfigured()) {
            return Result.failure(IllegalStateException("گذرواژه مدیر از طریق تنظیمات محیطی پیکربندی شده است."))
        }
        val trimmed = username.trim()
        if (trimmed.length < 3 || password.length < 6) {
            return Result.failure(IllegalArgumentException("نام کاربری باید حداقل ۳ کاراکتر و رمز عبور حداقل ۶ کاراکتر باشد."))
        }
        val state = dao.getAppStateOnce()
        val settings = state?.let { decodeSettings(it.settingsJson) } ?: StoredSettings()
        if (settings.adminCredential != null) {
            return Result.failure(IllegalStateException("حساب مدیر قبلاً ثبت شده است."))
        }
        val (hash, salt) = PasswordHasher.hashPassword(password)
        val updated = settings.copy(
            adminCredential = AdminCredential(
                username = trimmed,
                passwordHash = hash,
                salt = salt,
                createdAt = Instant.now().toString()
            )
        )
        saveSettingsInternal(updated)
        logActivity("ایجاد حساب مدیر اولیه", trimmed)
        return Result.success(trimmed)
    }

    suspend fun loginAdmin(username: String, password: String): Result<String> {
        if (PasswordHasher.isEnvAdminConfigured()) {
            return if (PasswordHasher.verifyEnvPasscode(password)) {
                val user = username.trim().ifBlank { "مدیر کلاس" }
                logActivity("ورود مدیر به سامانه", user)
                Result.success(user)
            } else {
                Result.failure(IllegalArgumentException("گذرواژه وارد شده نادرست است."))
            }
        }
        val state = dao.getAppStateOnce()
        val settings = state?.let { decodeSettings(it.settingsJson) } ?: StoredSettings()
        val cred = settings.adminCredential
            ?: return Result.failure(IllegalStateException("حساب مدیر هنوز ایجاد نشده است."))
        if (username.trim() != cred.username || !PasswordHasher.verifyPassword(password, cred.passwordHash, cred.salt)) {
            return Result.failure(IllegalArgumentException("نام کاربری یا رمز عبور اشتباه است."))
        }
        logActivity("ورود به پنل مدیریت", cred.username)
        return Result.success(cred.username)
    }

    suspend fun changeAdminPassword(currentPassword: String, newPassword: String): Result<Unit> {
        if (PasswordHasher.isEnvAdminConfigured()) {
            return Result.failure(IllegalStateException("گذرواژه از طریق متغیر محیطی مدیریت می‌شود و از این بخش قابل تغییر نیست."))
        }
        if (newPassword.length < 6) {
            return Result.failure(IllegalArgumentException("رمز عبور جدید باید حداقل ۶ کاراکتر باشد."))
        }
        val state = dao.getAppStateOnce()
        val settings = state?.let { decodeSettings(it.settingsJson) } ?: StoredSettings()
        val cred = settings.adminCredential
            ?: return Result.failure(IllegalStateException("حساب مدیر یافت نشد."))
        if (!PasswordHasher.verifyPassword(currentPassword, cred.passwordHash, cred.salt)) {
            return Result.failure(IllegalArgumentException("رمز عبور فعلی نادرست است."))
        }
        val (hash, salt) = PasswordHasher.hashPassword(newPassword)
        saveSettingsInternal(
            settings.copy(
                adminCredential = cred.copy(passwordHash = hash, salt = salt)
            )
        )
        logActivity("تغییر رمز عبور مدیر", cred.username)
        return Result.success(Unit)
    }

    suspend fun updatePublicSettings(updatedPublic: PublicSettings): Result<PublicSettings> {
        val state = dao.getAppStateOnce()
        val current = state?.let { decodeSettings(it.settingsJson) } ?: StoredSettings()
        val merged = current.copy(
            schoolName = updatedPublic.schoolName.trim().ifBlank { current.schoolName }.take(120),
            className = updatedPublic.className.trim().ifBlank { current.className }.take(120),
            academicYear = updatedPublic.academicYear.trim().ifBlank { current.academicYear }.take(60),
            tagline = updatedPublic.tagline.trim().ifBlank { current.tagline }.take(200),
            maxUploadSizeMB = updatedPublic.maxUploadSizeMB.coerceIn(1, 50),
            allowedExtensions = updatedPublic.allowedExtensions.ifEmpty { current.allowedExtensions }
        )
        saveSettingsInternal(merged)
        logActivity("به‌روزرسانی تنظیمات کلاس", merged.className)
        return Result.success(merged.toPublic())
    }

    // Feed CRUD
    suspend fun saveFeedItem(
        editingId: String?,
        section: String,
        subjectName: String,
        dayOfWeek: String,
        persianDate: String,
        title: String,
        text: String,
        linkUrl: String,
        linkTitle: String,
        images: List<FeedAttachment>,
        files: List<FeedAttachment>,
        replyToId: String?,
        important: Boolean
    ): Result<FeedItem> {
        val cleanText = text.trim().take(15000)
        val cleanTitle = title.trim().take(200).ifBlank { null }
        val cleanLinkUrl = sanitizeUrl(linkUrl)
        val cleanLinkTitle = linkTitle.trim().take(200).ifBlank { null }

        if (cleanText.isEmpty() && cleanTitle == null && cleanLinkUrl.isEmpty() && images.isEmpty() && files.isEmpty()) {
            return Result.failure(IllegalArgumentException("حداقل یک متن، لینک، تصویر یا فایل برای ارسال وارد کنید."))
        }

        val now = Instant.now().toString()
        val existing = if (editingId != null) {
            dao.getAllFeedItemsOnce().find { it.id == editingId }?.toModel()
        } else null

        val item = FeedItem(
            id = existing?.id ?: "feed-${UUID.randomUUID().toString().take(8)}",
            section = existing?.section ?: section,
            subjectName = subjectName.trim().take(120),
            dayOfWeek = dayOfWeek.trim().take(40),
            persianDate = persianDate.trim().take(40),
            title = cleanTitle,
            text = cleanText,
            linkUrl = cleanLinkUrl.ifBlank { null },
            linkTitle = cleanLinkTitle,
            images = images,
            files = files,
            replyToId = replyToId?.takeIf { it.isNotBlank() && it != existing?.id },
            important = important,
            createdAt = existing?.createdAt ?: now,
            updatedAt = now
        )
        dao.upsertFeedItem(item.toEntity())
        val secLabel = when (item.section) {
            "virtual_class" -> "کلاس مجازی"
            "homework" -> "تکالیف"
            else -> "اخبار"
        }
        logActivity(
            if (existing == null) "ارسال مطلب در $secLabel" else "ویرایش پیام در $secLabel",
            item.title ?: item.subjectName.ifBlank { "پیام جدید" }
        )
        return Result.success(item)
    }

    suspend fun deleteFeedItem(id: String) {
        dao.deleteFeedItemById(id)
        dao.clearReplyReferences(id)
        logActivity("حذف پیام", id)
    }

    // Media Upload & Delete
    suspend fun uploadMedia(uri: Uri): Result<MediaItem> {
        val state = dao.getAppStateOnce()
        val settings = state?.let { decodeSettings(it.settingsJson) } ?: StoredSettings()
        val result = mediaStorage.importUri(uri, settings)
        result.onSuccess { item ->
            dao.upsertMediaItem(item.toEntity())
            logActivity("آپلود فایل جدید", item.originalName)
        }
        return result
    }

    suspend fun deleteMedia(id: String) {
        val existing = dao.getMediaById(id)?.toModel() ?: return
        mediaStorage.deleteMediaFile(existing)
        dao.deleteMediaById(id)
        logActivity("حذف فایل", existing.originalName)
    }

    suspend fun incrementPostViews(postId: String) {
        dao.incrementPostViews(postId)
    }

    // Global Search across all collections matching server.ts
    suspend fun searchAll(rawQuery: String): SearchResult {
        val q = rawQuery.trim().lowercase()
        if (q.isBlank()) return SearchResult()

        val subjects = dao.getAllSubjectsOnce().map { it.toModel() }
        val chapters = dao.getAllChaptersOnce().map { it.toModel() }
        val posts = dao.getAllPostsOnce().map { it.toModel() }.filter { it.published }
        val homework = dao.getAllHomeworkOnce().map { it.toModel() }
        val announcements = dao.getAllAnnouncementsOnce().map { it.toModel() }
        val feedItems = dao.getAllFeedItemsOnce().map { it.toModel() }

        val subjectMap = subjects.associateBy({ it.id }, { it.title })
        val chapterMap = chapters.associateBy({ it.id }, { it.title })

        val matchedSubjects = subjects.filter {
            it.title.lowercase().contains(q) ||
                it.description.lowercase().contains(q) ||
                it.teacher.lowercase().contains(q)
        }

        val matchedChapters = chapters
            .filter { it.title.lowercase().contains(q) || it.description.lowercase().contains(q) }
            .map { it to (subjectMap[it.subjectId] ?: "") }

        val matchedPosts = posts.filter { p ->
            p.title.lowercase().contains(q) ||
                p.description.lowercase().contains(q) ||
                p.blocks.any { b ->
                    (b.title?.lowercase()?.contains(q) == true) ||
                        (b.content?.lowercase()?.contains(q) == true) ||
                        (b.caption?.lowercase()?.contains(q) == true) ||
                        (b.items?.any { qa ->
                            qa.question.lowercase().contains(q) || qa.answer.lowercase().contains(q)
                        } == true)
                }
        }.map { p ->
            EnrichedPost(
                post = p,
                subjectTitle = subjectMap[p.subjectId] ?: "",
                chapterTitle = chapterMap[p.chapterId] ?: ""
            )
        }

        val matchedHomework = homework
            .filter { it.title.lowercase().contains(q) || it.description.lowercase().contains(q) }
            .map { h ->
                EnrichedHomework(
                    homework = h,
                    subjectTitle = subjectMap[h.subjectId] ?: "",
                    chapterTitle = chapterMap[h.chapterId] ?: ""
                )
            }

        val matchedAnnouncements = announcements.filter {
            it.title.lowercase().contains(q) || it.content.lowercase().contains(q)
        }

        val matchedFeedItems = feedItems.filter { item ->
            (item.title?.lowercase()?.contains(q) == true) ||
                item.text.lowercase().contains(q) ||
                item.subjectName.lowercase().contains(q) ||
                item.persianDate.lowercase().contains(q) ||
                item.dayOfWeek.lowercase().contains(q) ||
                item.files.any { it.originalName.lowercase().contains(q) }
        }

        return SearchResult(
            subjects = matchedSubjects,
            chapters = matchedChapters,
            posts = matchedPosts,
            homework = matchedHomework,
            announcements = matchedAnnouncements,
            feedItems = matchedFeedItems
        )
    }

    // ZIP Backup & Restore
    suspend fun exportBackup(destUri: Uri): Result<Unit> {
        val snapshot = captureSnapshot()
        val result = backupManager.exportBackupZip(destUri, snapshot)
        if (result.isSuccess) {
            logActivity("دریافت فایل پشتیبان کامل", "backup.zip")
        }
        return result
    }

    suspend fun restoreBackup(sourceUri: Uri): Result<RestoreSummary> {
        val currentSnapshot = captureSnapshot()
        val result = backupManager.importBackupZip(sourceUri, currentSnapshot.settings, currentSnapshot)
        return result.map { (restored, summary) ->
            dao.clearAllSubjects()
            dao.upsertSubjects(restored.subjects.map { it.toEntity() })
            dao.clearAllChapters()
            dao.upsertChapters(restored.chapters.map { it.toEntity() })
            dao.clearAllPosts()
            dao.upsertPosts(restored.posts.map { it.toEntity() })
            dao.clearAllAnnouncements()
            dao.upsertAnnouncements(restored.announcements.map { it.toEntity() })
            dao.clearAllHomework()
            dao.upsertHomeworkList(restored.homework.map { it.toEntity() })
            dao.clearAllExams()
            dao.upsertExams(restored.exams.map { it.toEntity() })
            dao.clearAllFeedItems()
            dao.upsertFeedItems(restored.feedItems.map { it.toEntity() })
            dao.clearAllMedia()
            dao.upsertMediaItems(restored.media.map { it.toEntity() })
            dao.upsertAppState(
                AppStateEntity(
                    settingsJson = json.encodeToString(restored.settings),
                    statsJson = json.encodeToString(restored.stats)
                )
            )
            logActivity(
                "بازیابی نسخه پشتیبان",
                "${summary.restoredJsonCount} فایل داده و ${summary.restoredMediaCount} فایل پیوست"
            )
            summary
        }
    }

    private suspend fun captureSnapshot(): BackupSnapshot {
        val state = dao.getAppStateOnce()
        return BackupSnapshot(
            subjects = dao.getAllSubjectsOnce().map { it.toModel() },
            chapters = dao.getAllChaptersOnce().map { it.toModel() },
            posts = dao.getAllPostsOnce().map { it.toModel() },
            announcements = dao.getAllAnnouncementsOnce().map { it.toModel() },
            homework = dao.getAllHomeworkOnce().map { it.toModel() },
            exams = dao.getAllExamsOnce().map { it.toModel() },
            feedItems = dao.getAllFeedItemsOnce().map { it.toModel() },
            media = dao.getAllMediaOnce().map { it.toModel() },
            stats = state?.let { decodeStats(it.statsJson) } ?: StatsData(),
            settings = state?.let { decodeSettings(it.settingsJson) } ?: StoredSettings()
        )
    }

    private suspend fun saveSettingsInternal(settings: StoredSettings) {
        val current = dao.getAppStateOnce()
        val statsJson = current?.statsJson ?: json.encodeToString(StatsData())
        dao.upsertAppState(
            AppStateEntity(
                settingsJson = json.encodeToString(settings),
                statsJson = statsJson
            )
        )
    }

    private suspend fun logActivity(action: String, target: String) {
        val current = dao.getAppStateOnce()
        val settingsJson = current?.settingsJson ?: json.encodeToString(StoredSettings())
        val stats = current?.let { decodeStats(it.statsJson) } ?: StatsData()
        val entry = ActivityLog(
            id = UUID.randomUUID().toString(),
            action = action,
            target = target,
            timestamp = Instant.now().toString()
        )
        val updatedStats = stats.copy(
            activities = (listOf(entry) + stats.activities).take(30)
        )
        dao.upsertAppState(
            AppStateEntity(
                settingsJson = settingsJson,
                statsJson = json.encodeToString(updatedStats)
            )
        )
    }

    private fun decodeSettings(raw: String): StoredSettings =
        try {
            json.decodeFromString(raw)
        } catch (_: Exception) {
            StoredSettings()
        }

    private fun decodeStats(raw: String): StatsData =
        try {
            json.decodeFromString(raw)
        } catch (_: Exception) {
            StatsData()
        }

    private fun sanitizeUrl(raw: String?): String {
        val trimmed = raw?.trim().orEmpty()
        if (trimmed.isEmpty()) return ""
        if (trimmed.startsWith("/uploads/")) return trimmed
        val lower = trimmed.lowercase()
        return if (lower.startsWith("http://") || lower.startsWith("https://")) trimmed else ""
    }

    // Entity <-> Model Mappers
    private fun FeedItemEntity.toModel(): FeedItem = FeedItem(
        id = id,
        section = section,
        subjectName = subjectName,
        dayOfWeek = dayOfWeek,
        persianDate = persianDate,
        title = title,
        text = text,
        linkUrl = linkUrl,
        linkTitle = linkTitle,
        images = runCatching { json.decodeFromString<List<FeedAttachment>>(imagesJson) }.getOrDefault(emptyList()),
        files = runCatching { json.decodeFromString<List<FeedAttachment>>(filesJson) }.getOrDefault(emptyList()),
        replyToId = replyToId,
        important = important,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    private fun FeedItem.toEntity(): FeedItemEntity = FeedItemEntity(
        id = id,
        section = section,
        subjectName = subjectName,
        dayOfWeek = dayOfWeek,
        persianDate = persianDate,
        title = title,
        text = text,
        linkUrl = linkUrl,
        linkTitle = linkTitle,
        imagesJson = json.encodeToString(images),
        filesJson = json.encodeToString(files),
        replyToId = replyToId,
        important = important,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    private fun MediaItemEntity.toModel(): MediaItem = MediaItem(
        id = id,
        filename = filename,
        originalName = originalName,
        category = category,
        mimeType = mimeType,
        size = size,
        url = url,
        uploadedAt = uploadedAt
    )

    private fun MediaItem.toEntity(): MediaItemEntity = MediaItemEntity(
        id = id,
        filename = filename,
        originalName = originalName,
        category = category,
        mimeType = mimeType,
        size = size,
        url = url,
        uploadedAt = uploadedAt
    )

    private fun SubjectEntity.toModel(): Subject = Subject(
        id = id,
        title = title,
        description = description,
        teacher = teacher,
        order = sortOrder,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    private fun Subject.toEntity(): SubjectEntity = SubjectEntity(
        id = id,
        title = title,
        description = description,
        teacher = teacher,
        sortOrder = order,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    private fun ChapterEntity.toModel(): Chapter = Chapter(
        id = id,
        subjectId = subjectId,
        title = title,
        description = description,
        order = sortOrder,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    private fun Chapter.toEntity(): ChapterEntity = ChapterEntity(
        id = id,
        subjectId = subjectId,
        title = title,
        description = description,
        sortOrder = order,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    private fun PostEntity.toModel(): Post = Post(
        id = id,
        subjectId = subjectId,
        chapterId = chapterId,
        title = title,
        description = description,
        contentType = contentType,
        blocks = runCatching { json.decodeFromString<List<PostBlock>>(blocksJson) }.getOrDefault(emptyList()),
        thumbnailUrl = thumbnailUrl,
        attachments = runCatching { json.decodeFromString<List<Attachment>>(attachmentsJson) }.getOrDefault(emptyList()),
        published = published,
        order = sortOrder,
        views = views,
        publishedAt = publishedAt,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    private fun Post.toEntity(): PostEntity = PostEntity(
        id = id,
        subjectId = subjectId,
        chapterId = chapterId,
        title = title,
        description = description,
        contentType = contentType,
        blocksJson = json.encodeToString(blocks),
        thumbnailUrl = thumbnailUrl,
        attachmentsJson = json.encodeToString(attachments),
        published = published,
        sortOrder = order,
        views = views,
        publishedAt = publishedAt,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    private fun HomeworkEntity.toModel(): Homework = Homework(
        id = id,
        title = title,
        description = description,
        subjectId = subjectId,
        chapterId = chapterId,
        dueDate = dueDate,
        attachments = runCatching { json.decodeFromString<List<Attachment>>(attachmentsJson) }.getOrDefault(emptyList()),
        createdAt = createdAt
    )

    private fun Homework.toEntity(): HomeworkEntity = HomeworkEntity(
        id = id,
        title = title,
        description = description,
        subjectId = subjectId,
        chapterId = chapterId,
        dueDate = dueDate,
        attachmentsJson = json.encodeToString(attachments),
        createdAt = createdAt
    )

    private fun ExamEntity.toModel(): Exam = Exam(
        id = id,
        subjectId = subjectId,
        title = title,
        examDate = examDate,
        examTime = examTime,
        location = location,
        notes = notes,
        createdAt = createdAt
    )

    private fun Exam.toEntity(): ExamEntity = ExamEntity(
        id = id,
        subjectId = subjectId,
        title = title,
        examDate = examDate,
        examTime = examTime,
        location = location,
        notes = notes,
        createdAt = createdAt
    )

    private fun AnnouncementEntity.toModel(): Announcement = Announcement(
        id = id,
        title = title,
        content = content,
        important = important,
        publishedAt = publishedAt,
        createdAt = createdAt
    )

    private fun Announcement.toEntity(): AnnouncementEntity = AnnouncementEntity(
        id = id,
        title = title,
        content = content,
        important = important,
        publishedAt = publishedAt,
        createdAt = createdAt
    )
}
