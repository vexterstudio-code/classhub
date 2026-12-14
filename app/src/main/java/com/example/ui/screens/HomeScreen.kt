package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.Exam
import com.example.model.FeedItem
import com.example.model.FeedSection
import com.example.model.PublicSettings
import com.example.model.Subject
import com.example.ui.components.stripFormattingMarkers
import com.example.ui.theme.BlueAccent
import com.example.ui.theme.CardWhite
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600
import com.example.ui.theme.SurfaceBg
import com.example.util.PersianFormat

private data class CoreSectionCardData(
    val sectionKey: String,
    val title: String,
    val desc: String,
    val count: Int,
    val latest: FeedItem?,
    val cta: String
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    settings: PublicSettings,
    feedItems: List<FeedItem>,
    subjects: List<Subject>,
    exams: List<Exam>,
    onNavigateToFeed: (String) -> Unit,
    onNavigateToSearch: (String) -> Unit,
    onNavigateToSubjects: () -> Unit,
    onNavigateToExams: () -> Unit,
    onNavigateToAdmin: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchInput by remember { mutableStateOf("") }

    val virtualClassItems = remember(feedItems) {
        feedItems.filter { it.section == FeedSection.VIRTUAL_CLASS.key }
    }
    val homeworkItems = remember(feedItems) {
        feedItems.filter { it.section == FeedSection.HOMEWORK.key }
    }
    val newsItems = remember(feedItems) {
        feedItems.filter { it.section == FeedSection.NEWS.key }
    }
    val latestFeedPreview = remember(feedItems) {
        feedItems.sortedByDescending { it.createdAt }.take(6)
    }

    val coreSections = remember(virtualClassItems, homeworkItems, newsItems) {
        listOf(
            CoreSectionCardData(
                sectionKey = FeedSection.VIRTUAL_CLASS.key,
                title = "کلاس مجازی",
                desc = "مطالب تدریس‌شده معلم‌ها در گروه شاد برای دانش‌آموزانی که فرصت نوشتن نداشتند، به تفکیک روز و تاریخ.",
                count = virtualClassItems.size,
                latest = virtualClassItems.lastOrNull(),
                cta = "ورود به کلاس مجازی"
            ),
            CoreSectionCardData(
                sectionKey = FeedSection.HOMEWORK.key,
                title = "تکالیف",
                desc = "تکالیف روزمره کلاس به همراه تاریخ دقیق، توضیحات، تصاویر و فایل‌های تمرینی قابل دانلود.",
                count = homeworkItems.size,
                latest = homeworkItems.lastOrNull(),
                cta = "مشاهده تکالیف"
            ),
            CoreSectionCardData(
                sectionKey = FeedSection.NEWS.key,
                title = "اخبار",
                desc = "اخبار مدرسه شامل تعطیلی‌ها، جوایز، رویدادهای کلاسی و اطلاعیه‌های مهم دبیرستان.",
                count = newsItems.size,
                latest = newsItems.lastOrNull(),
                cta = "مشاهده اخبار"
            )
        )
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
                .widthIn(max = 960.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Hero Split Section
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = CardWhite,
                    border = BorderStroke(1.dp, Slate200),
                    shadowElevation = 1.dp
                ) {
                    BoxWithConstraints {
                        val isWide = maxWidth >= 680.dp
                        if (isWide) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                HeroContentColumn(
                                    settings = settings,
                                    searchInput = searchInput,
                                    onSearchInputChange = { searchInput = it },
                                    onSubmitSearch = { onNavigateToSearch(searchInput.trim()) },
                                    onNavigateToFeed = onNavigateToFeed,
                                    modifier = Modifier
                                        .weight(1.3f)
                                        .padding(28.dp)
                                )
                                Image(
                                    painter = painterResource(id = R.drawable.img_hero_classroom_hub),
                                    contentDescription = stringResource(R.string.cd_hero_image),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(340.dp)
                                        .background(Slate100)
                                )
                            }
                        } else {
                            Column {
                                Image(
                                    painter = painterResource(id = R.drawable.img_hero_classroom_hub),
                                    contentDescription = stringResource(R.string.cd_hero_image),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(190.dp)
                                        .background(Slate100)
                                )
                                HeroContentColumn(
                                    settings = settings,
                                    searchInput = searchInput,
                                    onSearchInputChange = { searchInput = it },
                                    onSubmitSearch = { onNavigateToSearch(searchInput.trim()) },
                                    onNavigateToFeed = onNavigateToFeed,
                                    modifier = Modifier.padding(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Three Core Sections
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "بخش‌های سایت",
                            style = MaterialTheme.typography.headlineSmall,
                            color = NavyPrimary
                        )
                        Text(
                            text = "برای مشاهده پیام‌ها، تصاویر و فایل‌های هر روز، بخش مورد نظر را انتخاب کنید.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Slate600
                        )
                    }

                    BoxWithConstraints {
                        val isTablet = maxWidth >= 700.dp
                        if (isTablet) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                coreSections.forEach { sec ->
                                    CoreSectionCard(
                                        data = sec,
                                        onClick = { onNavigateToFeed(sec.sectionKey) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                coreSections.forEach { sec ->
                                    CoreSectionCard(
                                        data = sec,
                                        onClick = { onNavigateToFeed(sec.sectionKey) },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Optional Quick Access if structured subjects or exams exist from restored data
            if (subjects.isNotEmpty() || exams.isNotEmpty()) {
                item {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (subjects.isNotEmpty()) {
                            OutlinedButton(
                                onClick = onNavigateToSubjects,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Slate200),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("home_subjects_button")
                            ) {
                                Text(
                                    text = "درس‌های کلاس (${PersianFormat.toPersianDigits(subjects.size)})",
                                    color = NavyPrimary
                                )
                            }
                        }
                        if (exams.isNotEmpty()) {
                            OutlinedButton(
                                onClick = onNavigateToExams,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Slate200),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("home_exams_button")
                            ) {
                                Text(
                                    text = "برنامه امتحانات (${PersianFormat.toPersianDigits(exams.size)})",
                                    color = NavyPrimary
                                )
                            }
                        }
                    }
                }
            }

            // Latest Messages Across All 3 Sections
            if (latestFeedPreview.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "تازه‌ترین پیام‌های ثبت‌شده",
                                style = MaterialTheme.typography.headlineSmall,
                                color = NavyPrimary
                            )
                            Text(
                                text = "مرور سریع آخرین موارد کلاس مجازی، تکالیف و اخبار",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Slate600
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = CardWhite,
                            border = BorderStroke(1.dp, Slate200)
                        ) {
                            Column {
                                latestFeedPreview.forEachIndexed { idx, item ->
                                    if (idx > 0) HorizontalDivider(color = Slate200)
                                    val secLabel = when (item.section) {
                                        FeedSection.VIRTUAL_CLASS.key -> "کلاس مجازی"
                                        FeedSection.HOMEWORK.key -> "تکالیف"
                                        else -> "اخبار"
                                    }
                                    val cleanPreview = stripFormattingMarkers(item.text)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onNavigateToFeed(item.section) }
                                            .padding(horizontal = 16.dp, vertical = 14.dp)
                                            .testTag("latest_feed_item_${item.id}"),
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
                                                    text = secLabel,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = BlueAccent
                                                )
                                                if (item.subjectName.isNotBlank()) {
                                                    Text("·", color = Slate400, style = MaterialTheme.typography.bodySmall)
                                                    Text(
                                                        text = item.subjectName,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = NavyPrimary
                                                    )
                                                }
                                                Text("·", color = Slate400, style = MaterialTheme.typography.bodySmall)
                                                Text(
                                                    text = "${item.dayOfWeek} ${PersianFormat.toPersianDigits(item.persianDate)}".trim(),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = Slate500
                                                )
                                            }
                                            Text(
                                                text = item.title?.ifBlank { null }
                                                    ?: cleanPreview.ifBlank { null }
                                                    ?: "پیام دارای پیوست",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = NavyPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (!item.title.isNullOrBlank() && cleanPreview.isNotBlank()) {
                                                Text(
                                                    text = cleanPreview,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = Slate600,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                            contentDescription = null,
                                            tint = Slate400,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Footer matching web portal
            item {
                HorizontalDivider(color = Slate200)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${settings.schoolName} · ${settings.className}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate500
                    )
                    Text(
                        text = "پنل مدیریت",
                        style = MaterialTheme.typography.labelMedium,
                        color = BlueAccent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onNavigateToAdmin() }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                            .testTag("footer_admin_link")
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeroContentColumn(
    settings: PublicSettings,
    searchInput: String,
    onSearchInputChange: (String) -> Unit,
    onSubmitSearch: () -> Unit,
    onNavigateToFeed: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = settings.schoolName,
                style = MaterialTheme.typography.labelMedium,
                color = NavyPrimary,
                fontWeight = FontWeight.Bold
            )
            Text("·", color = Slate400, style = MaterialTheme.typography.labelMedium)
            Text(
                text = settings.className,
                style = MaterialTheme.typography.labelMedium,
                color = BlueAccent
            )
            Text("·", color = Slate400, style = MaterialTheme.typography.labelMedium)
            Text(
                text = "سال تحصیلی ${PersianFormat.toPersianDigits(settings.academicYear)}",
                style = MaterialTheme.typography.labelMedium,
                color = Slate500
            )
        }

        Text(
            text = settings.tagline.ifBlank { "تمام مطالب کلاس، یک‌جا و همیشه در دسترس" },
            style = MaterialTheme.typography.headlineLarge,
            color = NavyPrimary
        )

        Text(
            text = "پایگاه اختصاصی دانش‌آموزان ${settings.className} ${settings.schoolName}؛ دسترسی سریع به مطالب تدریس‌شده گروه شاد، تکالیف روزمره و اخبار مدرسه همراه با دانلود مستقیم فایل‌ها و تصاویر.",
            style = MaterialTheme.typography.bodyMedium,
            color = Slate600
        )

        // Search Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchInput,
                onValueChange = onSearchInputChange,
                placeholder = {
                    Text(
                        text = "جستجو در کلاس مجازی، تکالیف و اخبار...",
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = stringResource(R.string.cd_search),
                        tint = Slate400
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSubmitSearch() }),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CardWhite,
                    unfocusedContainerColor = SurfaceBg,
                    focusedBorderColor = BlueAccent,
                    unfocusedBorderColor = Slate200
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("hero_search_input")
            )
            Button(
                onClick = onSubmitSearch,
                colors = ButtonDefaults.buttonColors(containerColor = BlueAccent),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .height(52.dp)
                    .testTag("hero_search_button")
            ) {
                Text("جستجو", style = MaterialTheme.typography.labelLarge)
            }
        }

        // Quick Action Buttons
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { onNavigateToFeed(FeedSection.VIRTUAL_CLASS.key) },
                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("hero_virtual_class_btn")
            ) {
                Text("کلاس مجازی", style = MaterialTheme.typography.labelMedium)
            }
            OutlinedButton(
                onClick = { onNavigateToFeed(FeedSection.HOMEWORK.key) },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Slate200),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("hero_homework_btn")
            ) {
                Text("تکالیف روزمره", color = NavyPrimary, style = MaterialTheme.typography.labelMedium)
            }
            OutlinedButton(
                onClick = { onNavigateToFeed(FeedSection.NEWS.key) },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Slate200),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("hero_news_btn")
            ) {
                Text("اخبار مدرسه", color = NavyPrimary, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun CoreSectionCard(
    data: CoreSectionCardData,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("section_card_${data.sectionKey}"),
        shape = RoundedCornerShape(16.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, Slate200)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${PersianFormat.toPersianDigits(data.count)} پیام",
                    style = MaterialTheme.typography.labelMedium,
                    color = BlueAccent
                )
                if (data.latest != null) {
                    Text(
                        text = "${data.latest.dayOfWeek} ${PersianFormat.toPersianDigits(data.latest.persianDate)}".trim(),
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate500
                    )
                }
            }

            Text(
                text = data.title,
                style = MaterialTheme.typography.titleLarge,
                color = NavyPrimary
            )

            Text(
                text = data.desc,
                style = MaterialTheme.typography.bodyMedium,
                color = Slate600
            )

            if (data.latest != null) {
                HorizontalDivider(color = Slate100)
                val preview = data.latest.title?.ifBlank { null }
                    ?: stripFormattingMarkers(data.latest.text).ifBlank { null }
                    ?: "پیام دارای پیوست"
                Text(
                    text = "آخرین پیام: $preview",
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate500,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = data.cta,
                    style = MaterialTheme.typography.labelMedium,
                    color = NavyPrimary
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = null,
                    tint = NavyPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
