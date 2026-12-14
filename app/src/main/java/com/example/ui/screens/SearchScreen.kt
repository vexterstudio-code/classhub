package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.FeedSection
import com.example.model.SearchResult
import com.example.ui.components.stripFormattingMarkers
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
fun SearchScreen(
    initialQuery: String,
    searchResult: SearchResult?,
    searchLoading: Boolean,
    onSearch: (String) -> Unit,
    onNavigateToFeed: (String) -> Unit,
    onNavigateToPost: (String) -> Unit,
    onNavigateToSubject: (String) -> Unit,
    onNavigateToChapter: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember(initialQuery) { mutableStateOf(initialQuery) }

    LaunchedEffect(initialQuery) {
        if (initialQuery.isNotBlank()) {
            onSearch(initialQuery)
        }
    }

    val totalCount = remember(searchResult) {
        if (searchResult == null) 0
        else searchResult.feedItems.size +
            searchResult.posts.size +
            searchResult.subjects.size +
            searchResult.chapters.size +
            searchResult.homework.size +
            searchResult.announcements.size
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CardWhite,
                    border = BorderStroke(1.dp, Slate200)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "جستجو در کلاس‌هاب",
                            style = MaterialTheme.typography.headlineMedium,
                            color = NavyPrimary
                        )
                        Text(
                            text = "عبارت مورد نظر را در کلاس مجازی، تکالیف، اخبار، درس‌ها و مطالب جستجو کنید.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate600
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = query,
                                onValueChange = { query = it },
                                placeholder = {
                                    Text(
                                        text = "عبارت جستجو...",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                },
                                leadingIcon = {
                                    Icon(Icons.Filled.Search, stringResource(R.string.cd_search), tint = Slate400)
                                },
                                trailingIcon = {
                                    if (query.isNotEmpty()) {
                                        IconButton(onClick = {
                                            query = ""
                                            onSearch("")
                                        }) {
                                            Icon(Icons.Filled.Close, stringResource(R.string.cd_close))
                                        }
                                    }
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(onSearch = { onSearch(query) }),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = CardWhite,
                                    unfocusedContainerColor = SurfaceBg,
                                    focusedBorderColor = BlueAccent,
                                    unfocusedBorderColor = Slate200
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("global_search_input")
                            )
                            Button(
                                onClick = { onSearch(query) },
                                colors = ButtonDefaults.buttonColors(containerColor = BlueAccent),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .height(52.dp)
                                    .testTag("global_search_button")
                            ) {
                                Text("جستجو", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }

            if (searchLoading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = BlueAccent)
                    }
                }
            } else if (searchResult == null) {
                item {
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
                            Text(
                                text = "برای شروع، عبارت مورد نظر را وارد و جستجو کنید.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Slate500
                            )
                        }
                    }
                }
            } else if (totalCount == 0) {
                item {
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
                            Text(
                                text = "موردی برای «${query.trim()}» یافت نشد.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Slate600
                            )
                        }
                    }
                }
            } else {
                item {
                    Text(
                        text = "${PersianFormat.toPersianDigits(totalCount)} نتیجه یافت شد",
                        style = MaterialTheme.typography.labelLarge,
                        color = Slate600
                    )
                }

                if (searchResult.feedItems.isNotEmpty()) {
                    item {
                        SearchGroupHeader("پیام‌های کلاس مجازی، تکالیف و اخبار", searchResult.feedItems.size)
                    }
                    items(searchResult.feedItems, key = { "feed-${it.id}" }) { item ->
                        val secLabel = when (item.section) {
                            FeedSection.VIRTUAL_CLASS.key -> "کلاس مجازی"
                            FeedSection.HOMEWORK.key -> "تکالیف"
                            else -> "اخبار"
                        }
                        val cleanBody = stripFormattingMarkers(item.text)
                        SearchResultRow(
                            badge = secLabel,
                            meta = listOf(item.subjectName, item.dayOfWeek, PersianFormat.toPersianDigits(item.persianDate))
                                .filter { it.isNotBlank() }
                                .joinToString(" · "),
                            title = item.title?.ifBlank { null } ?: cleanBody.ifBlank { null } ?: "پیام دارای پیوست",
                            subtitle = if (!item.title.isNullOrBlank()) cleanBody else "",
                            onClick = { onNavigateToFeed(item.section) },
                            tag = "search_feed_${item.id}"
                        )
                    }
                }

                if (searchResult.posts.isNotEmpty()) {
                    item {
                        SearchGroupHeader("مطالب آموزشی", searchResult.posts.size)
                    }
                    items(searchResult.posts, key = { "post-${it.post.id}" }) { item ->
                        SearchResultRow(
                            badge = PersianFormat.BLOCK_TYPE_LABELS[item.post.contentType] ?: "مطلب",
                            meta = listOf(item.subjectTitle, item.chapterTitle).filter { it.isNotBlank() }.joinToString(" · "),
                            title = item.post.title,
                            subtitle = item.post.description,
                            onClick = { onNavigateToPost(item.post.id) },
                            tag = "search_post_${item.post.id}"
                        )
                    }
                }

                if (searchResult.subjects.isNotEmpty()) {
                    item {
                        SearchGroupHeader("درس‌ها", searchResult.subjects.size)
                    }
                    items(searchResult.subjects, key = { "subj-${it.id}" }) { subject ->
                        SearchResultRow(
                            badge = "درس",
                            meta = subject.teacher,
                            title = subject.title,
                            subtitle = subject.description,
                            onClick = { onNavigateToSubject(subject.id) },
                            tag = "search_subject_${subject.id}"
                        )
                    }
                }

                if (searchResult.chapters.isNotEmpty()) {
                    item {
                        SearchGroupHeader("فصل‌ها", searchResult.chapters.size)
                    }
                    items(searchResult.chapters, key = { "chap-${it.first.id}" }) { (chapter, subjectTitle) ->
                        SearchResultRow(
                            badge = "فصل",
                            meta = subjectTitle,
                            title = chapter.title,
                            subtitle = chapter.description,
                            onClick = { onNavigateToChapter(chapter.id) },
                            tag = "search_chapter_${chapter.id}"
                        )
                    }
                }

                if (searchResult.homework.isNotEmpty()) {
                    item {
                        SearchGroupHeader("تکالیف ساختاریافته", searchResult.homework.size)
                    }
                    items(searchResult.homework, key = { "hw-${it.homework.id}" }) { hw ->
                        SearchResultRow(
                            badge = "تکلیف",
                            meta = listOf(hw.subjectTitle, hw.homework.dueDate.takeIf { it.isNotBlank() }?.let { "مهلت: ${PersianFormat.toPersianDigits(it)}" } ?: "")
                                .filter { it.isNotBlank() }
                                .joinToString(" · "),
                            title = hw.homework.title,
                            subtitle = hw.homework.description,
                            onClick = { onNavigateToFeed(FeedSection.HOMEWORK.key) },
                            tag = "search_hw_${hw.homework.id}"
                        )
                    }
                }

                if (searchResult.announcements.isNotEmpty()) {
                    item {
                        SearchGroupHeader("اطلاعیه‌ها", searchResult.announcements.size)
                    }
                    items(searchResult.announcements, key = { "ann-${it.id}" }) { ann ->
                        SearchResultRow(
                            badge = if (ann.important) "اطلاعیه مهم" else "اطلاعیه",
                            meta = PersianFormat.formatPersianDate(ann.publishedAt),
                            title = ann.title,
                            subtitle = ann.content,
                            onClick = { onNavigateToFeed(FeedSection.NEWS.key) },
                            tag = "search_ann_${ann.id}"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchGroupHeader(title: String, count: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = NavyPrimary
        )
        Text(
            text = "${PersianFormat.toPersianDigits(count)} مورد",
            style = MaterialTheme.typography.labelMedium,
            color = BlueAccent
        )
    }
}

@Composable
private fun SearchResultRow(
    badge: String,
    meta: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    tag: String
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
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
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (badge.contains("مهم")) EmeraldDark else BlueAccent
                    )
                    if (meta.isNotBlank()) {
                        Text("·", color = Slate400, style = MaterialTheme.typography.bodySmall)
                        Text(
                            text = meta,
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate500,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = NavyPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate600,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = null,
                tint = Slate400,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
