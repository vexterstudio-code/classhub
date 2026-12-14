package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.media.MediaStorageManager
import com.example.model.Post
import com.example.model.PostBlock
import com.example.ui.theme.BlueAccent
import com.example.ui.theme.BlueTint
import com.example.ui.theme.CardWhite
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldTint
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600
import com.example.ui.theme.Slate700
import com.example.ui.theme.SurfaceBg
import com.example.util.PersianFormat

@Composable
fun PostViewerCard(
    post: Post,
    subjectTitle: String?,
    chapterTitle: String?,
    mediaStorage: MediaStorageManager,
    onOpenImage: (url: String, caption: String?) -> Unit,
    onOpenUrl: (url: String) -> Unit,
    onOpenOrSaveFile: (url: String, mimeType: String, title: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val openQaKeys = remember { mutableStateMapOf<String, Boolean>() }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, Slate200)
    ) {
        Column {
            val safeThumb = PersianFormat.sanitizeClientUrl(post.thumbnailUrl)
            if (safeThumb.isNotEmpty()) {
                val model: Any = mediaStorage.resolveStoredFile(safeThumb) ?: safeThumb
                AsyncImage(
                    model = model,
                    contentDescription = post.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 7f)
                        .background(Slate100)
                )
                HorizontalDivider(color = Slate200)
            }

            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Header
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!subjectTitle.isNullOrBlank()) {
                            Text(
                                text = subjectTitle,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            Text("·", color = Slate400, style = MaterialTheme.typography.bodySmall)
                        }
                        if (!chapterTitle.isNullOrBlank()) {
                            Text(
                                text = chapterTitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate500
                            )
                            Text("·", color = Slate400, style = MaterialTheme.typography.bodySmall)
                        }
                        Text(
                            text = PersianFormat.BLOCK_TYPE_LABELS[post.contentType] ?: "مطلب آموزشی",
                            style = MaterialTheme.typography.bodySmall,
                            color = BlueAccent
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = PersianFormat.formatPersianDate(post.publishedAt),
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate500
                        )
                        Text("·", color = Slate400, style = MaterialTheme.typography.bodySmall)
                        Text(
                            text = "${PersianFormat.toPersianDigits(post.views)} بازدید",
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate500
                        )
                    }

                    Text(
                        text = post.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = NavyPrimary
                    )

                    if (post.description.isNotBlank()) {
                        Text(
                            text = post.description,
                            style = MaterialTheme.typography.bodyLarge,
                            color = Slate600
                        )
                    }
                    HorizontalDivider(color = Slate200, modifier = Modifier.padding(top = 8.dp))
                }

                // Multi-block content
                post.blocks.forEachIndexed { index, block ->
                    PostBlockItem(
                        block = block,
                        index = index,
                        mediaStorage = mediaStorage,
                        openQaKeys = openQaKeys,
                        onToggleQa = { key ->
                            val cur = openQaKeys[key] ?: true
                            openQaKeys[key] = !cur
                        },
                        onOpenImage = onOpenImage,
                        onOpenUrl = onOpenUrl,
                        onOpenOrSaveFile = onOpenOrSaveFile
                    )
                }

                // Attachments
                if (post.attachments.isNotEmpty()) {
                    HorizontalDivider(color = Slate200)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "فایل‌های پیوست",
                            style = MaterialTheme.typography.titleMedium,
                            color = NavyPrimary
                        )
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceBg,
                            border = BorderStroke(1.dp, Slate200)
                        ) {
                            Column {
                                post.attachments.forEachIndexed { i, att ->
                                    val safeUrl = PersianFormat.sanitizeClientUrl(att.url)
                                    if (safeUrl.isNotEmpty()) {
                                        if (i > 0) HorizontalDivider(color = Slate200)
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                modifier = Modifier.weight(1f),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Description,
                                                    contentDescription = null,
                                                    tint = BlueAccent,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = att.title,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        fontWeight = FontWeight.Medium,
                                                        color = NavyPrimary,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    if (att.size > 0) {
                                                        Text(
                                                            text = PersianFormat.formatFileSize(att.size),
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = Slate500
                                                        )
                                                    }
                                                }
                                            }
                                            Button(
                                                onClick = { onOpenOrSaveFile(safeUrl, att.mimeType, att.title) },
                                                colors = ButtonDefaults.buttonColors(containerColor = BlueAccent),
                                                shape = RoundedCornerShape(10.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Download,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(Modifier.size(6.dp))
                                                Text("دانلود")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PostBlockItem(
    block: PostBlock,
    index: Int,
    mediaStorage: MediaStorageManager,
    openQaKeys: Map<String, Boolean>,
    onToggleQa: (String) -> Unit,
    onOpenImage: (url: String, caption: String?) -> Unit,
    onOpenUrl: (url: String) -> Unit,
    onOpenOrSaveFile: (url: String, mimeType: String, title: String) -> Unit
) {
    when (block.type) {
        "text" -> {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!block.title.isNullOrBlank()) {
                    Text(block.title, style = MaterialTheme.typography.titleLarge, color = NavyPrimary)
                }
                if (!block.content.isNullOrBlank()) {
                    Text(block.content, style = MaterialTheme.typography.bodyLarge, color = Slate700)
                }
            }
        }

        "note" -> {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = EmeraldTint,
                border = BorderStroke(1.dp, EmeraldDark.copy(alpha = 0.25f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "نکته آموزشی",
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldDark
                    )
                    if (!block.title.isNullOrBlank()) {
                        Text(block.title, style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                    }
                    if (!block.content.isNullOrBlank()) {
                        Text(block.content, style = MaterialTheme.typography.bodyMedium, color = Slate700)
                    }
                }
            }
        }

        "announcement" -> {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = BlueTint,
                border = BorderStroke(1.dp, BlueAccent.copy(alpha = 0.25f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "اطلاعیه مرتبط",
                        style = MaterialTheme.typography.labelMedium,
                        color = BlueAccent
                    )
                    if (!block.title.isNullOrBlank()) {
                        Text(block.title, style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                    }
                    if (!block.content.isNullOrBlank()) {
                        Text(block.content, style = MaterialTheme.typography.bodyMedium, color = Slate700)
                    }
                }
            }
        }

        "homework" -> {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SurfaceBg,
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
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("تکلیف و تمرین", style = MaterialTheme.typography.labelMedium, color = NavyPrimary)
                        if (!block.dueDate.isNullOrBlank()) {
                            Text(
                                text = "مهلت تحویل: ${PersianFormat.toPersianDigits(block.dueDate)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldDark
                            )
                        }
                    }
                    if (!block.title.isNullOrBlank()) {
                        Text(block.title, style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                    }
                    if (!block.content.isNullOrBlank()) {
                        Text(block.content, style = MaterialTheme.typography.bodyMedium, color = Slate700)
                    }
                }
            }
        }

        "image" -> {
            val safeUrl = PersianFormat.sanitizeClientUrl(block.url)
            if (safeUrl.isNotEmpty()) {
                val model: Any = mediaStorage.resolveStoredFile(safeUrl) ?: safeUrl
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!block.title.isNullOrBlank()) {
                        Text(block.title, style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                    }
                    AsyncImage(
                        model = model,
                        contentDescription = block.caption ?: block.title ?: "تصویر آموزشی",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 320.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Slate100)
                            .clickable { onOpenImage(safeUrl, block.caption ?: block.title) }
                    )
                    if (!block.caption.isNullOrBlank()) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Image, null, tint = Slate400, modifier = Modifier.size(14.dp))
                            Text(block.caption, style = MaterialTheme.typography.bodySmall, color = Slate500)
                        }
                    }
                }
            }
        }

        "pdf" -> {
            val safeUrl = PersianFormat.sanitizeClientUrl(block.url)
            if (safeUrl.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceBg,
                    border = BorderStroke(1.dp, Slate200)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Description, null, tint = BlueAccent, modifier = Modifier.size(24.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = block.title?.ifBlank { null } ?: "فایل PDF آموزشی",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = NavyPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (!block.caption.isNullOrBlank()) {
                                    Text(
                                        text = block.caption,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Slate500,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        Button(
                            onClick = {
                                onOpenOrSaveFile(
                                    safeUrl,
                                    "application/pdf",
                                    block.title?.ifBlank { null } ?: "document.pdf"
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BlueAccent),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Filled.Download, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.size(6.dp))
                            Text("نمایش / دانلود")
                        }
                    }
                }
            }
        }

        "video_file" -> {
            val safeUrl = PersianFormat.sanitizeClientUrl(block.url)
            if (safeUrl.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!block.title.isNullOrBlank()) {
                        Text(block.title, style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                    }
                    InlineMediaPlayer(
                        urlOrPath = safeUrl,
                        isVideo = true,
                        mediaStorage = mediaStorage
                    )
                    if (!block.caption.isNullOrBlank()) {
                        Text(block.caption, style = MaterialTheme.typography.bodySmall, color = Slate500)
                    }
                }
            }
        }

        "video_url" -> {
            val safeUrl = PersianFormat.sanitizeClientUrl(block.url)
            if (safeUrl.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceBg,
                    border = BorderStroke(1.dp, Slate200)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.VideoLibrary, null, tint = BlueAccent)
                            Text(
                                text = block.title?.ifBlank { null } ?: "ویدیوی آموزشی",
                                style = MaterialTheme.typography.titleMedium,
                                color = NavyPrimary
                            )
                        }
                        if (!block.caption.isNullOrBlank()) {
                            Text(block.caption, style = MaterialTheme.typography.bodyMedium, color = Slate600)
                        }
                        OutlinedButton(
                            onClick = { onOpenUrl(safeUrl) },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.size(6.dp))
                            Text("مشاهده در صفحه اصلی")
                        }
                    }
                }
            }
        }

        "link" -> {
            val safeUrl = PersianFormat.sanitizeClientUrl(block.url)
            if (safeUrl.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CardWhite,
                    border = BorderStroke(1.dp, Slate200),
                    modifier = Modifier.clickable { onOpenUrl(safeUrl) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = block.title?.ifBlank { null } ?: safeUrl,
                                style = MaterialTheme.typography.titleSmall,
                                color = NavyPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (!block.caption.isNullOrBlank()) {
                                Text(
                                    text = block.caption,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Slate600,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = safeUrl,
                                style = MaterialTheme.typography.labelSmall,
                                color = Slate400,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = null,
                            tint = BlueAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        "qa" -> {
            val items = block.items.orEmpty()
            if (items.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = block.title?.ifBlank { null } ?: "پرسش و پاسخ",
                        style = MaterialTheme.typography.titleMedium,
                        color = NavyPrimary
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = CardWhite,
                        border = BorderStroke(1.dp, Slate200)
                    ) {
                        Column {
                            items.forEachIndexed { qaIdx, qa ->
                                val key = "$index-$qaIdx"
                                val isOpen = openQaKeys[key] ?: true
                                if (qaIdx > 0) HorizontalDivider(color = Slate200)
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onToggleQa(key) }
                                        .padding(16.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${PersianFormat.toPersianDigits(qaIdx + 1)}. ${qa.question}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = NavyPrimary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Icon(
                                            imageVector = if (isOpen) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                            contentDescription = null,
                                            tint = Slate400
                                        )
                                    }
                                    AnimatedVisibility(visible = isOpen) {
                                        Text(
                                            text = qa.answer,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Slate600,
                                            modifier = Modifier.padding(top = 10.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
