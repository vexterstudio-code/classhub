package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.Chapter
import com.example.model.Exam
import com.example.model.Post
import com.example.model.Subject
import com.example.ui.ClassHubViewModel
import com.example.ui.components.LightboxDialog
import com.example.ui.components.PostViewerCard
import com.example.ui.theme.BlueAccent
import com.example.ui.theme.CardWhite
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600
import com.example.ui.theme.SurfaceBg
import com.example.util.PersianFormat

@Composable
fun SubjectsScreen(
    subjects: List<Subject>,
    chapters: List<Chapter>,
    posts: List<Post>,
    onBack: () -> Unit,
    onSelectSubject: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SurfaceBg),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                PortalBackHeader(
                    title = "درس‌های کلاس",
                    subtitle = "فهرست دروس و فصل‌های آموزشی ثبت‌شده",
                    onBack = onBack,
                    backTag = "subjects_back_button"
                )
            }

            if (subjects.isEmpty()) {
                item {
                    EmptyPortalCard("هنوز درسی ثبت نشده است.")
                }
            } else {
                items(subjects.sortedBy { it.order }, key = { it.id }) { subject ->
                    val chapCount = chapters.count { it.subjectId == subject.id }
                    val postCount = posts.count { it.subjectId == subject.id && it.published }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onSelectSubject(subject.id) }
                            .testTag("subject_card_${subject.id}"),
                        shape = RoundedCornerShape(16.dp),
                        color = CardWhite,
                        border = BorderStroke(1.dp, Slate200)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(subject.title, style = MaterialTheme.typography.titleLarge, color = NavyPrimary)
                                if (subject.teacher.isNotBlank()) {
                                    Text("دبیر: ${subject.teacher}", style = MaterialTheme.typography.bodySmall, color = Slate600)
                                }
                                if (subject.description.isNotBlank()) {
                                    Text(
                                        text = subject.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Slate500,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "${PersianFormat.toPersianDigits(chapCount)} فصل · ${PersianFormat.toPersianDigits(postCount)} مطلب",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BlueAccent
                                )
                            }
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, null, tint = Slate400)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SubjectDetailScreen(
    subjectId: String,
    subjects: List<Subject>,
    chapters: List<Chapter>,
    posts: List<Post>,
    onBack: () -> Unit,
    onSelectChapter: (String) -> Unit,
    onSelectPost: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val subject = subjects.find { it.id == subjectId }
    val subjectChapters = remember(chapters, subjectId) {
        chapters.filter { it.subjectId == subjectId }.sortedBy { it.order }
    }
    val subjectPosts = remember(posts, subjectId) {
        posts.filter { it.subjectId == subjectId && it.published }.sortedBy { it.order }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SurfaceBg),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                PortalBackHeader(
                    title = subject?.title ?: "درس",
                    subtitle = subject?.teacher?.takeIf { it.isNotBlank() }?.let { "دبیر: $it" }
                        ?: subject?.description.orEmpty(),
                    onBack = onBack,
                    backTag = "subject_detail_back"
                )
            }

            if (subject == null) {
                item { EmptyPortalCard("درس مورد نظر یافت نشد.") }
            } else {
                if (subjectChapters.isEmpty() && subjectPosts.isEmpty()) {
                    item { EmptyPortalCard("هنوز فصلی برای این درس ثبت نشده است.") }
                }

                items(subjectChapters, key = { it.id }) { chapter ->
                    val count = subjectPosts.count { it.chapterId == chapter.id }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectChapter(chapter.id) }
                            .testTag("chapter_card_${chapter.id}"),
                        shape = RoundedCornerShape(14.dp),
                        color = CardWhite,
                        border = BorderStroke(1.dp, Slate200)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.MenuBook, null, tint = BlueAccent, modifier = Modifier.size(18.dp))
                                    Text(chapter.title, style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                                }
                                if (chapter.description.isNotBlank()) {
                                    Text(chapter.description, style = MaterialTheme.typography.bodySmall, color = Slate600)
                                }
                                Text(
                                    text = "${PersianFormat.toPersianDigits(count)} مطلب",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BlueAccent
                                )
                            }
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, null, tint = Slate400)
                        }
                    }
                }

                val orphanPosts = subjectPosts.filter { p -> subjectChapters.none { it.id == p.chapterId } }
                if (orphanPosts.isNotEmpty()) {
                    item {
                        Text("سایر مطالب", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                    }
                    items(orphanPosts, key = { "orphan-${it.id}" }) { post ->
                        PostSummaryRow(post = post, onClick = { onSelectPost(post.id) })
                    }
                }
            }
        }
    }
}

@Composable
fun ChapterDetailScreen(
    chapterId: String,
    subjects: List<Subject>,
    chapters: List<Chapter>,
    posts: List<Post>,
    onBack: () -> Unit,
    onSelectSubject: (String) -> Unit,
    onSelectPost: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val chapter = chapters.find { it.id == chapterId }
    val subject = chapter?.let { c -> subjects.find { it.id == c.subjectId } }
    val chapterPosts = remember(posts, chapterId) {
        posts.filter { it.chapterId == chapterId && it.published }.sortedBy { it.order }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SurfaceBg),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                PortalBackHeader(
                    title = chapter?.title ?: "فصل درسی",
                    subtitle = chapter?.description.orEmpty(),
                    onBack = onBack,
                    backTag = "chapter_detail_back",
                    extraAction = subject?.let { subj ->
                        {
                            TextButton(onClick = { onSelectSubject(subj.id) }) {
                                Text(subj.title, color = BlueAccent)
                            }
                        }
                    }
                )
            }

            if (chapter == null) {
                item { EmptyPortalCard("فصل مورد نظر یافت نشد.") }
            } else if (chapterPosts.isEmpty()) {
                item { EmptyPortalCard("هنوز مطلبی در این فصل منتشر نشده است.") }
            } else {
                items(chapterPosts, key = { it.id }) { post ->
                    PostSummaryRow(post = post, onClick = { onSelectPost(post.id) })
                }
            }
        }
    }
}

@Composable
fun PostDetailScreen(
    postId: String,
    subjects: List<Subject>,
    chapters: List<Chapter>,
    posts: List<Post>,
    viewModel: ClassHubViewModel,
    onBack: () -> Unit,
    onSelectSubject: (String) -> Unit,
    onSelectChapter: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val post = posts.find { it.id == postId }
    val subject = post?.let { p -> subjects.find { it.id == p.subjectId } }
    val chapter = post?.let { p -> chapters.find { it.id == p.chapterId } }

    var lightboxImage by remember { mutableStateOf<Pair<String, String>?>(null) }
    var pendingSaveFile by remember { mutableStateOf<Pair<String, String>?>(null) }
    val saveDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("*/*")
    ) { destUri ->
        val pending = pendingSaveFile
        pendingSaveFile = null
        if (destUri != null && pending != null) {
            val ok = viewModel.mediaStorage.copyStoredFileToDestination(pending.first, destUri)
            viewModel.showToast(if (ok) "فایل با موفقیت ذخیره شد." else "خطا در ذخیره فایل.")
        }
    }

    LaunchedEffect(postId) {
        viewModel.trackPostView(postId)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SurfaceBg),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onBack,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Slate200),
                        modifier = Modifier.testTag("post_detail_back")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, modifier = Modifier.size(16.dp), tint = NavyPrimary)
                        Spacer(Modifier.width(6.dp))
                        Text("بازگشت", color = NavyPrimary)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (subject != null) {
                            TextButton(onClick = { onSelectSubject(subject.id) }) {
                                Text(subject.title, color = BlueAccent)
                            }
                        }
                        if (chapter != null) {
                            TextButton(onClick = { onSelectChapter(chapter.id) }) {
                                Text(chapter.title, color = Slate600)
                            }
                        }
                    }
                }
            }

            if (post == null) {
                item { EmptyPortalCard("مطلب مورد نظر یافت نشد.") }
            } else {
                item {
                    PostViewerCard(
                        post = post,
                        subjectTitle = subject?.title,
                        chapterTitle = chapter?.title,
                        mediaStorage = viewModel.mediaStorage,
                        onOpenImage = { url, caption ->
                            lightboxImage = url to (caption ?: post.title)
                        },
                        onOpenUrl = { url ->
                            val safe = PersianFormat.sanitizeClientUrl(url)
                            if (safe.isNotEmpty()) {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(safe)))
                                }
                            }
                        },
                        onOpenOrSaveFile = { url, mime, title ->
                            val opened = viewModel.mediaStorage.openFileInExternalViewer(url, mime)
                            if (!opened) {
                                pendingSaveFile = url to title
                                saveDocumentLauncher.launch(title)
                            }
                        }
                    )
                }
            }
        }
    }

    lightboxImage?.let { (url, caption) ->
        LightboxDialog(
            urlOrPath = url,
            caption = caption,
            mediaStorage = viewModel.mediaStorage,
            onDismiss = { lightboxImage = null },
            onDownloadClick = {
                pendingSaveFile = url to caption
                saveDocumentLauncher.launch(caption)
            }
        )
    }
}

@Composable
fun ExamsScreen(
    exams: List<Exam>,
    subjects: List<Subject>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val subjectMap = remember(subjects) { subjects.associateBy { it.id } }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SurfaceBg),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                PortalBackHeader(
                    title = "برنامه امتحانات",
                    subtitle = "زمان‌بندی آزمون‌ها و ارزیابی‌های کلاسی",
                    onBack = onBack,
                    backTag = "exams_back_button"
                )
            }

            if (exams.isEmpty()) {
                item { EmptyPortalCard("هنوز آزمونی در برنامه ثبت نشده است.") }
            } else {
                items(exams, key = { it.id }) { exam ->
                    val subjTitle = subjectMap[exam.subjectId]?.title ?: "عمومی"
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = CardWhite,
                        border = BorderStroke(1.dp, Slate200)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.CalendarMonth, null, tint = BlueAccent, modifier = Modifier.size(18.dp))
                                    Text(subjTitle, style = MaterialTheme.typography.labelMedium, color = BlueAccent)
                                }
                                Text(
                                    text = PersianFormat.toPersianDigits(exam.examDate),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldDark
                                )
                            }
                            Text(exam.title, style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                            val metaParts = listOfNotNull(
                                exam.examTime.takeIf { it.isNotBlank() }?.let { "ساعت: ${PersianFormat.toPersianDigits(it)}" },
                                exam.location.takeIf { it.isNotBlank() }?.let { "محل: $it" }
                            )
                            if (metaParts.isNotEmpty()) {
                                Text(metaParts.joinToString(" · "), style = MaterialTheme.typography.bodySmall, color = Slate500)
                            }
                            if (exam.notes.isNotBlank()) {
                                HorizontalDivider(color = Slate200, modifier = Modifier.padding(vertical = 4.dp))
                                Text(exam.notes, style = MaterialTheme.typography.bodySmall, color = Slate600)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PortalBackHeader(
    title: String,
    subtitle: String,
    onBack: () -> Unit,
    backTag: String,
    extraAction: (@Composable () -> Unit)? = null
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, Slate200)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onBack,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Slate200),
                    modifier = Modifier.testTag(backTag)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null, modifier = Modifier.size(16.dp), tint = NavyPrimary)
                    Spacer(Modifier.width(6.dp))
                    Text("بازگشت", color = NavyPrimary)
                }
                extraAction?.invoke()
            }
            Text(title, style = MaterialTheme.typography.headlineMedium, color = NavyPrimary)
            if (subtitle.isNotBlank()) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Slate600)
            }
        }
    }
}

@Composable
private fun PostSummaryRow(post: Post, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("post_summary_${post.id}"),
        shape = RoundedCornerShape(14.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, Slate200)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = PersianFormat.BLOCK_TYPE_LABELS[post.contentType] ?: "مطلب آموزشی",
                    style = MaterialTheme.typography.labelMedium,
                    color = BlueAccent
                )
                Text(post.title, style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                if (post.description.isNotBlank()) {
                    Text(
                        text = post.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate600,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, null, tint = Slate400)
        }
    }
}

@Composable
private fun EmptyPortalCard(message: String) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, Slate200)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(message, style = MaterialTheme.typography.bodyMedium, color = Slate500)
        }
    }
}
