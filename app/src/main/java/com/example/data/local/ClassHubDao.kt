package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ClassHubDao {
    // Feed Items
    @Query("SELECT * FROM feed_items ORDER BY createdAt ASC")
    fun observeAllFeedItems(): Flow<List<FeedItemEntity>>

    @Query("SELECT * FROM feed_items ORDER BY createdAt ASC")
    suspend fun getAllFeedItemsOnce(): List<FeedItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFeedItem(item: FeedItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFeedItems(items: List<FeedItemEntity>)

    @Query("DELETE FROM feed_items WHERE id = :id")
    suspend fun deleteFeedItemById(id: String)

    @Query("UPDATE feed_items SET replyToId = NULL WHERE replyToId = :parentId")
    suspend fun clearReplyReferences(parentId: String)

    @Query("DELETE FROM feed_items")
    suspend fun clearAllFeedItems()

    // Media
    @Query("SELECT * FROM media_items ORDER BY uploadedAt DESC")
    fun observeAllMedia(): Flow<List<MediaItemEntity>>

    @Query("SELECT * FROM media_items ORDER BY uploadedAt DESC")
    suspend fun getAllMediaOnce(): List<MediaItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMediaItem(item: MediaItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMediaItems(items: List<MediaItemEntity>)

    @Query("SELECT * FROM media_items WHERE id = :id LIMIT 1")
    suspend fun getMediaById(id: String): MediaItemEntity?

    @Query("DELETE FROM media_items WHERE id = :id")
    suspend fun deleteMediaById(id: String)

    @Query("DELETE FROM media_items")
    suspend fun clearAllMedia()

    // Subjects
    @Query("SELECT * FROM subjects ORDER BY sortOrder ASC")
    fun observeAllSubjects(): Flow<List<SubjectEntity>>

    @Query("SELECT * FROM subjects ORDER BY sortOrder ASC")
    suspend fun getAllSubjectsOnce(): List<SubjectEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSubject(subject: SubjectEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSubjects(subjects: List<SubjectEntity>)

    @Query("DELETE FROM subjects WHERE id = :id")
    suspend fun deleteSubjectById(id: String)

    @Query("DELETE FROM subjects")
    suspend fun clearAllSubjects()

    // Chapters
    @Query("SELECT * FROM chapters ORDER BY sortOrder ASC")
    fun observeAllChapters(): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM chapters ORDER BY sortOrder ASC")
    suspend fun getAllChaptersOnce(): List<ChapterEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChapter(chapter: ChapterEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChapters(chapters: List<ChapterEntity>)

    @Query("DELETE FROM chapters WHERE id = :id")
    suspend fun deleteChapterById(id: String)

    @Query("DELETE FROM chapters WHERE subjectId = :subjectId")
    suspend fun deleteChaptersBySubject(subjectId: String)

    @Query("DELETE FROM chapters")
    suspend fun clearAllChapters()

    // Posts
    @Query("SELECT * FROM posts ORDER BY sortOrder ASC")
    fun observeAllPosts(): Flow<List<PostEntity>>

    @Query("SELECT * FROM posts ORDER BY sortOrder ASC")
    suspend fun getAllPostsOnce(): List<PostEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPost(post: PostEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPosts(posts: List<PostEntity>)

    @Query("UPDATE posts SET views = views + 1 WHERE id = :postId")
    suspend fun incrementPostViews(postId: String)

    @Query("DELETE FROM posts WHERE id = :id")
    suspend fun deletePostById(id: String)

    @Query("DELETE FROM posts WHERE subjectId = :subjectId")
    suspend fun deletePostsBySubject(subjectId: String)

    @Query("DELETE FROM posts WHERE chapterId = :chapterId")
    suspend fun deletePostsByChapter(chapterId: String)

    @Query("DELETE FROM posts")
    suspend fun clearAllPosts()

    // Homework
    @Query("SELECT * FROM homework ORDER BY createdAt DESC")
    fun observeAllHomework(): Flow<List<HomeworkEntity>>

    @Query("SELECT * FROM homework ORDER BY createdAt DESC")
    suspend fun getAllHomeworkOnce(): List<HomeworkEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHomeworkList(items: List<HomeworkEntity>)

    @Query("DELETE FROM homework WHERE subjectId = :subjectId")
    suspend fun deleteHomeworkBySubject(subjectId: String)

    @Query("DELETE FROM homework")
    suspend fun clearAllHomework()

    // Exams
    @Query("SELECT * FROM exams ORDER BY examDate ASC")
    fun observeAllExams(): Flow<List<ExamEntity>>

    @Query("SELECT * FROM exams ORDER BY examDate ASC")
    suspend fun getAllExamsOnce(): List<ExamEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExams(items: List<ExamEntity>)

    @Query("DELETE FROM exams WHERE subjectId = :subjectId")
    suspend fun deleteExamsBySubject(subjectId: String)

    @Query("DELETE FROM exams")
    suspend fun clearAllExams()

    // Announcements
    @Query("SELECT * FROM announcements ORDER BY publishedAt DESC")
    fun observeAllAnnouncements(): Flow<List<AnnouncementEntity>>

    @Query("SELECT * FROM announcements ORDER BY publishedAt DESC")
    suspend fun getAllAnnouncementsOnce(): List<AnnouncementEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAnnouncements(items: List<AnnouncementEntity>)

    @Query("DELETE FROM announcements")
    suspend fun clearAllAnnouncements()

    // App State (Settings & Stats)
    @Query("SELECT * FROM app_state WHERE id = 'singleton' LIMIT 1")
    fun observeAppState(): Flow<AppStateEntity?>

    @Query("SELECT * FROM app_state WHERE id = 'singleton' LIMIT 1")
    suspend fun getAppStateOnce(): AppStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAppState(state: AppStateEntity)
}
