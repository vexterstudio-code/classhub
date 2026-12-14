package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.FormatStrikethrough
import androidx.compose.material.icons.filled.FormatUnderlined
import androidx.compose.material.icons.filled.Highlight
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.R
import com.example.data.media.MediaStorageManager
import com.example.model.FeedAttachment
import com.example.model.FeedItem
import com.example.model.FeedSection
import com.example.ui.ClassHubViewModel
import com.example.ui.components.FormattedText
import com.example.ui.components.InlineMediaPlayer
import com.example.ui.components.LightboxDialog
import com.example.ui.components.stripFormattingMarkers
import com.example.ui.theme.BlueAccent
import com.example.ui.theme.BlueTint
import com.example.ui.theme.CardWhite
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldTint
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.RedBorder
import com.example.ui.theme.RedError
import com.example.ui.theme.RedTint
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate300
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600
import com.example.ui.theme.Slate700
import com.example.ui.theme.SurfaceBg
import com.example.util.PersianFormat
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class SectionHeaderInfo(
    val title: String,
    val subtitle: String,
    val emptyText: String,
    val defaultSubject: String
)

private val SECTION_HEADERS = mapOf(
    FeedSection.VIRTUAL_CLASS.key to SectionHeaderInfo(
        title = "کلاس مجازی",
        subtitle = "مطالب تدریس‌شده معلم‌ها در گروه شاد، درس‌نامه‌ها، تصاویر تخته و فایل‌های درسی به ترتیب روز و تاریخ.",
        emptyText = "هنوز مطلبی در بخش کلاس مجازی ارسال نشده است.",
        defaultSubject = "کلاس مجازی"
    ),
    FeedSection.HOMEWORK.key to SectionHeaderInfo(
        title = "تکالیف",
        subtitle = "تکالیف روزمره کلاس به تفکیک روز و تاریخ همراه با توضیحات، تصاویر و فایل‌های تمرینی.",
        emptyText = "هنوز تکلیفی در این بخش ثبت نشده است.",
        defaultSubject = "تکلیف روزانه"
    ),
    FeedSection.NEWS.key to SectionHeaderInfo(
        title = "اخبار",
        subtitle = "اطلاعیه‌ها و اخبار مدرسه شامل تعطیلی‌ها، جوایز، رویدادها و برنامه‌های کلاسی.",
        emptyText = "هنوز خبری در این بخش منتشر نشده است.",
        defaultSubject = "اخبار مدرسه"
    )
)

private sealed interface FeedRow {
    data class DateDivider(val key: String, val label: String) : FeedRow
    data class Card(val item: FeedItem) : FeedRow
}

@Composable
fun FeedSectionScreen(
    section: String,
    allFeedItems: List<FeedItem>,
    adminLoggedIn: Boolean,
    viewModel: ClassHubViewModel,
    embeddedInAdmin: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    val headerInfo = SECTION_HEADERS[section] ?: SECTION_HEADERS[FeedSection.VIRTUAL_CLASS.key]!!
    val sectionItems = remember(allFeedItems, section) {
        allFeedItems.filter { it.section == section }
    }
    val itemMap = remember(sectionItems) { sectionItems.associateBy { it.id } }

    var searchOpen by remember(section) { mutableStateOf(false) }
    var searchQuery by remember(section) { mutableStateOf("") }
    var highlightedId by remember(section) { mutableStateOf<String?>(null) }
    var lightboxImage by remember { mutableStateOf<Pair<String, String>?>(null) }
    var actionMenuItem by remember { mutableStateOf<FeedItem?>(null) }
    var confirmDeleteId by remember { mutableStateOf<String?>(null) }

    // Pending SAF export state
    var pendingSaveAttachment by remember { mutableStateOf<Pair<String, String>?>(null) }
    val saveDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("*/*")
    ) { destUri ->
        val pending = pendingSaveAttachment
        pendingSaveAttachment = null
        if (destUri != null && pending != null) {
            val ok = viewModel.mediaStorage.copyStoredFileToDestination(pending.first, destUri)
            viewModel.showToast(if (ok) "فایل با موفقیت ذخیره شد." else "خطا در ذخیره فایل.")
        }
    }

    // Composer State (Admin Only)
    val todayInfo = remember { PersianFormat.getTodayPersianDateInfo() }
    var dayOfWeek by remember(section) { mutableStateOf(todayInfo.first) }
    var persianDate by remember(section) { mutableStateOf(todayInfo.second) }
    var subjectName by remember(section) { mutableStateOf("") }
    var title by remember(section) { mutableStateOf("") }
    var textValue by remember(section) { mutableStateOf(TextFieldValue("")) }
    var linkUrl by remember(section) { mutableStateOf("") }
    var linkTitle by remember(section) { mutableStateOf("") }
    var showLinkInputs by remember(section) { mutableStateOf(false) }
    var showComposerMeta by remember(section) { mutableStateOf(false) }
    var queuedImages by remember(section) { mutableStateOf<List<FeedAttachment>>(emptyList()) }
    var queuedFiles by remember(section) { mutableStateOf<List<FeedAttachment>>(emptyList()) }
    var important by remember(section) { mutableStateOf(false) }
    var replyTarget by remember(section) { mutableStateOf<FeedItem?>(null) }
    var editingItem by remember(section) { mutableStateOf<FeedItem?>(null) }
    var uploadingKind by remember(section) { mutableStateOf<String?>(null) }
    var sending by remember(section) { mutableStateOf(false) }
    var composerError by remember(section) { mutableStateOf("") }

    fun resetComposer() {
        val t = PersianFormat.getTodayPersianDateInfo()
        dayOfWeek = t.first
        persianDate = t.second
        subjectName = ""
        title = ""
        textValue = TextFieldValue("")
        linkUrl = ""
        linkTitle = ""
        showLinkInputs = false
        queuedImages = emptyList()
        queuedFiles = emptyList()
        important = false
        replyTarget = null
        editingItem = null
        composerError = ""
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 8)
    ) { uris ->
        if (uris.isNotEmpty()) {
            uploadingKind = "image"
            composerError = ""
            viewModel.uploadAttachments(
                uris = uris,
                kind = "image",
                onUploaded = { uploaded ->
                    queuedImages = queuedImages + uploaded
                    uploadingKind = null
                },
                onError = { err ->
                    composerError = err
                    uploadingKind = null
                }
            )
        }
    }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            uploadingKind = "file"
            composerError = ""
            viewModel.uploadAttachments(
                uris = uris,
                kind = "file",
                onUploaded = { uploaded ->
                    queuedFiles = queuedFiles + uploaded
                    uploadingKind = null
                },
                onError = { err ->
                    composerError = err
                    uploadingKind = null
                }
            )
        }
    }

    val filteredItems = remember(sectionItems, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) sectionItems
        else sectionItems.filter { item ->
            (item.title?.lowercase()?.contains(q) == true) ||
                item.text.lowercase().contains(q) ||
                item.subjectName.lowercase().contains(q) ||
                item.persianDate.lowercase().contains(q) ||
                item.dayOfWeek.lowercase().contains(q) ||
                item.files.any { it.originalName.lowercase().contains(q) }
        }
    }

    val feedRows = remember(filteredItems) {
        val rows = mutableListOf<FeedRow>()
        var lastKey: String? = null
        for (item in filteredItems) {
            val label = listOf(item.dayOfWeek, PersianFormat.toPersianDigits(item.persianDate))
                .filter { it.isNotBlank() }
                .joinToString(" ")
                .ifBlank { "بدون تاریخ" }
            if (label != lastKey) {
                rows.add(FeedRow.DateDivider(key = "div-${rows.size}-$label", label = label))
                lastKey = label
            }
            rows.add(FeedRow.Card(item))
        }
        rows
    }

    fun scrollToReferencedItem(targetId: String) {
        val rowIndex = feedRows.indexOfFirst { it is FeedRow.Card && it.item.id == targetId }
        if (rowIndex >= 0) {
            scope.launch {
                listState.animateScrollToItem(rowIndex + 1)
                highlightedId = targetId
                delay(1800)
                if (highlightedId == targetId) highlightedId = null
            }
        }
    }

    fun applyFormatting(marker: String) {
        val sel = textValue.selection
        if (sel.collapsed) return
        val start = sel.min
        val end = sel.max
        val currentText = textValue.text
        val selectedRaw = currentText.substring(start, end)
        if (selectedRaw.isBlank()) return

        val leadingWs = selectedRaw.takeWhile { it.isWhitespace() }
        val trailingWs = selectedRaw.takeLastWhile { it.isWhitespace() }
        val core = selectedRaw.substring(leadingWs.length, selectedRaw.length - trailingWs.length)
        if (core.isEmpty()) return

        val replacement: String
        val newStart: Int
        val newEnd: Int
        if (core.startsWith(marker) && core.endsWith(marker) && core.length > marker.length * 2) {
            val unwrapped = core.substring(marker.length, core.length - marker.length)
            replacement = "$leadingWs$unwrapped$trailingWs"
            newStart = start + leadingWs.length
            newEnd = newStart + unwrapped.length
        } else {
            replacement = "$leadingWs$marker$core$marker$trailingWs"
            newStart = start + leadingWs.length
            newEnd = newStart + marker.length * 2 + core.length
        }
        val updatedText = currentText.substring(0, start) + replacement + currentText.substring(end)
        textValue = TextFieldValue(
            text = updatedText,
            selection = TextRange(newStart, newEnd)
        )
    }

    fun openExternalUrl(url: String) {
        val safe = PersianFormat.sanitizeClientUrl(url)
        if (safe.isEmpty()) return
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(safe)))
        }
    }

    fun openOrSaveAttachment(url: String, mimeType: String, originalName: String) {
        val opened = viewModel.mediaStorage.openFileInExternalViewer(url, mimeType)
        if (!opened) {
            pendingSaveAttachment = url to originalName
            saveDocumentLauncher.launch(originalName)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SurfaceBg),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = if (embeddedInAdmin) 960.dp else 800.dp)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Clean Section Header
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = CardWhite,
                        border = BorderStroke(1.dp, Slate200)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = headerInfo.title,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = NavyPrimary
                                    )
                                    Text(
                                        text = headerInfo.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Slate600
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (searchOpen) NavyPrimary else CardWhite,
                                    border = BorderStroke(1.dp, if (searchOpen) NavyPrimary else Slate200),
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { searchOpen = !searchOpen }
                                        .testTag("feed_search_toggle")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.Search,
                                            contentDescription = stringResource(R.string.cd_search),
                                            tint = if (searchOpen) CardWhite else Slate600,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }

                            AnimatedVisibility(visible = searchOpen) {
                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    placeholder = {
                                        Text(
                                            text = "جستجو در پیام‌های ${headerInfo.title}...",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Filled.Search, null, tint = Slate400)
                                    },
                                    trailingIcon = {
                                        if (searchQuery.isNotEmpty()) {
                                            IconButton(onClick = { searchQuery = "" }) {
                                                Icon(Icons.Filled.Close, stringResource(R.string.cd_close))
                                            }
                                        }
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = CardWhite,
                                        unfocusedContainerColor = SurfaceBg,
                                        focusedBorderColor = BlueAccent,
                                        unfocusedBorderColor = Slate200
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("feed_search_input")
                                )
                            }
                        }
                    }
                }

                if (feedRows.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = CardWhite,
                            border = BorderStroke(1.dp, Slate200)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = headerInfo.emptyText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Slate600
                                )
                                if (adminLoggedIn) {
                                    Text(
                                        text = "از کادر پایین صفحه می‌توانید پیام، تصویر، فایل یا لینک جدید ارسال کنید.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Slate400
                                    )
                                }
                            }
                        }
                    }
                } else {
                    items(
                        items = feedRows,
                        key = { row ->
                            when (row) {
                                is FeedRow.DateDivider -> row.key
                                is FeedRow.Card -> "card-${row.item.id}"
                            }
                        }
                    ) { row ->
                        when (row) {
                            is FeedRow.DateDivider -> {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    HorizontalDivider(modifier = Modifier.weight(1f), color = Slate300)
                                    Text(
                                        text = row.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = NavyPrimary,
                                        modifier = Modifier.padding(horizontal = 14.dp)
                                    )
                                    HorizontalDivider(modifier = Modifier.weight(1f), color = Slate300)
                                }
                            }

                            is FeedRow.Card -> {
                                val item = row.item
                                val replied = item.replyToId?.let { itemMap[it] }
                                val isHighlighted = highlightedId == item.id
                                FeedMessageCard(
                                    item = item,
                                    replied = replied,
                                    isHighlighted = isHighlighted,
                                    mediaStorage = viewModel.mediaStorage,
                                    onCardClick = {
                                        confirmDeleteId = null
                                        actionMenuItem = item
                                    },
                                    onReplyQuoteClick = { targetId ->
                                        scrollToReferencedItem(targetId)
                                    },
                                    onImageClick = { url, name ->
                                        lightboxImage = url to name
                                    },
                                    onDownloadOrSave = { url, name ->
                                        pendingSaveAttachment = url to name
                                        saveDocumentLauncher.launch(name)
                                    },
                                    onOpenFile = { url, mime, name ->
                                        openOrSaveAttachment(url, mime, name)
                                    },
                                    onOpenLink = { url -> openExternalUrl(url) }
                                )
                            }
                        }
                    }
                }
            }

            // Telegram-Style Sticky Bottom Composer Bar (Admin Only)
            if (adminLoggedIn) {
                AdminFeedComposerBar(
                    dayOfWeek = dayOfWeek,
                    onDayOfWeekChange = { dayOfWeek = it },
                    persianDate = persianDate,
                    onPersianDateChange = { persianDate = it },
                    subjectName = subjectName,
                    onSubjectNameChange = { subjectName = it },
                    title = title,
                    onTitleChange = { title = it },
                    textValue = textValue,
                    onTextValueChange = { textValue = it },
                    linkUrl = linkUrl,
                    onLinkUrlChange = { linkUrl = it },
                    linkTitle = linkTitle,
                    onLinkTitleChange = { linkTitle = it },
                    showLinkInputs = showLinkInputs,
                    onToggleLinkInputs = { showLinkInputs = !showLinkInputs },
                    showMetaInputs = showComposerMeta,
                    onToggleMetaInputs = { showComposerMeta = !showComposerMeta },
                    queuedImages = queuedImages,
                    onRemoveImage = { id -> queuedImages = queuedImages.filterNot { it.id == id } },
                    queuedFiles = queuedFiles,
                    onRemoveFile = { id -> queuedFiles = queuedFiles.filterNot { it.id == id } },
                    important = important,
                    onToggleImportant = { important = !important },
                    replyTarget = replyTarget,
                    editingItem = editingItem,
                    onCancelReplyOrEdit = {
                        if (editingItem != null) resetComposer() else replyTarget = null
                    },
                    uploadingKind = uploadingKind,
                    sending = sending,
                    composerError = composerError,
                    onApplyFormat = { marker -> applyFormatting(marker) },
                    onPickImages = {
                        imagePickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onPickFiles = {
                        filePickerLauncher.launch(arrayOf("*/*"))
                    },
                    onSubmit = {
                        if (sending || uploadingKind != null) return@AdminFeedComposerBar
                        sending = true
                        composerError = ""
                        viewModel.saveFeedItem(
                            editingId = editingItem?.id,
                            section = section,
                            subjectName = subjectName.ifBlank { headerInfo.defaultSubject },
                            dayOfWeek = dayOfWeek,
                            persianDate = persianDate,
                            title = title,
                            text = textValue.text,
                            linkUrl = linkUrl,
                            linkTitle = linkTitle,
                            images = queuedImages,
                            files = queuedFiles,
                            replyToId = replyTarget?.id,
                            important = important,
                            onSuccess = { wasEditing ->
                                sending = false
                                resetComposer()
                                if (!wasEditing && feedRows.isNotEmpty()) {
                                    scope.launch {
                                        delay(80)
                                        listState.animateScrollToItem(feedRows.size)
                                    }
                                }
                            },
                            onError = { err ->
                                sending = false
                                composerError = err
                            }
                        )
                    }
                )
            }
        }
    }

    // Floating Action Menu Dialog
    actionMenuItem?.let { target ->
        FeedActionMenuDialog(
            item = target,
            headerTitle = headerInfo.title,
            adminLoggedIn = adminLoggedIn,
            confirmDeleteId = confirmDeleteId,
            onDismiss = {
                actionMenuItem = null
                confirmDeleteId = null
            },
            onCopyText = {
                val parts = listOfNotNull(
                    target.title?.takeIf { it.isNotBlank() },
                    target.text.takeIf { it.isNotBlank() }?.let { stripFormattingMarkers(it) },
                    target.linkUrl?.takeIf { it.isNotBlank() }
                )
                val payload = parts.joinToString("\n\n").ifBlank { target.subjectName }
                if (payload.isBlank()) {
                    viewModel.showToast("متنی برای کپی در این پیام وجود ندارد.")
                } else {
                    clipboard.setText(AnnotatedString(payload))
                    viewModel.showToast("متن پیام کپی شد.")
                }
                actionMenuItem = null
            },
            onDownloadAttachment = { url, name ->
                actionMenuItem = null
                pendingSaveAttachment = url to name
                saveDocumentLauncher.launch(name)
            },
            onReply = {
                editingItem = null
                replyTarget = target
                actionMenuItem = null
            },
            onEdit = {
                replyTarget = target.replyToId?.let { itemMap[it] }
                editingItem = target
                dayOfWeek = target.dayOfWeek.ifBlank { todayInfo.first }
                persianDate = target.persianDate.ifBlank { todayInfo.second }
                subjectName = target.subjectName
                title = target.title.orEmpty()
                textValue = TextFieldValue(target.text)
                linkUrl = target.linkUrl.orEmpty()
                linkTitle = target.linkTitle.orEmpty()
                showLinkInputs = !target.linkUrl.isNullOrBlank()
                showComposerMeta = true
                queuedImages = target.images
                queuedFiles = target.files
                important = target.important
                composerError = ""
                actionMenuItem = null
            },
            onRequestDelete = {
                confirmDeleteId = target.id
            },
            onConfirmDelete = {
                if (editingItem?.id == target.id) resetComposer()
                if (replyTarget?.id == target.id) replyTarget = null
                viewModel.deleteFeedItem(target.id)
                actionMenuItem = null
                confirmDeleteId = null
            }
        )
    }

    // Image Lightbox
    lightboxImage?.let { (url, name) ->
        LightboxDialog(
            urlOrPath = url,
            caption = name,
            mediaStorage = viewModel.mediaStorage,
            onDismiss = { lightboxImage = null },
            onDownloadClick = {
                pendingSaveAttachment = url to name
                saveDocumentLauncher.launch(name)
            }
        )
    }
}

@Composable
private fun FeedMessageCard(
    item: FeedItem,
    replied: FeedItem?,
    isHighlighted: Boolean,
    mediaStorage: MediaStorageManager,
    onCardClick: () -> Unit,
    onReplyQuoteClick: (String) -> Unit,
    onImageClick: (String, String) -> Unit,
    onDownloadOrSave: (String, String) -> Unit,
    onOpenFile: (String, String, String) -> Unit,
    onOpenLink: (String) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onCardClick)
            .testTag("feed_card_${item.id}"),
        shape = RoundedCornerShape(16.dp),
        color = CardWhite,
        border = BorderStroke(
            width = if (isHighlighted) 2.dp else 1.dp,
            color = if (isHighlighted) BlueAccent else Slate200
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Metadata Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (item.subjectName.isNotBlank()) {
                        Text(
                            text = item.subjectName,
                            style = MaterialTheme.typography.labelMedium,
                            color = NavyPrimary
                        )
                    }
                    if (item.important) {
                        if (item.subjectName.isNotBlank()) {
                            Text("·", color = Slate400, style = MaterialTheme.typography.labelMedium)
                        }
                        Text(
                            text = "مهم",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldDark
                        )
                    }
                }
                val timeStr = PersianFormat.formatPersianTime(item.createdAt)
                if (timeStr.isNotEmpty()) {
                    Text(
                        text = timeStr,
                        style = MaterialTheme.typography.labelSmall,
                        color = Slate400
                    )
                }
            }

            // Reply Quote Reference
            if (replied != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceBg,
                    border = BorderStroke(1.dp, Slate200),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onReplyQuoteClick(replied.id) }
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Reply,
                                contentDescription = null,
                                tint = BlueAccent,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "پاسخ به: ${replied.subjectName.ifBlank { "پیام قبلی" }} (${replied.dayOfWeek} ${PersianFormat.toPersianDigits(replied.persianDate)})",
                                style = MaterialTheme.typography.labelSmall,
                                color = BlueAccent
                            )
                        }
                        val quotePreview = replied.title?.ifBlank { null }
                            ?: stripFormattingMarkers(replied.text).ifBlank { null }
                            ?: replied.files.firstOrNull()?.originalName
                            ?: replied.images.firstOrNull()?.originalName
                            ?: ""
                        Text(
                            text = quotePreview,
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate600,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Title & Formatted Body
            if (!item.title.isNullOrBlank()) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = NavyPrimary
                )
            }

            if (item.text.isNotBlank()) {
                FormattedText(
                    text = item.text,
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            // External Link Card
            val safeLink = PersianFormat.sanitizeClientUrl(item.linkUrl)
            if (safeLink.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceBg,
                    border = BorderStroke(1.dp, Slate200),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onOpenLink(safeLink) }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = item.linkTitle?.ifBlank { null } ?: "مشاهده لینک پیوست",
                                style = MaterialTheme.typography.titleSmall,
                                color = NavyPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = safeLink,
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

            // Images
            if (item.images.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item.images.forEach { img ->
                        val safeImgUrl = PersianFormat.sanitizeClientUrl(img.url)
                        if (safeImgUrl.isNotEmpty()) {
                            val model: Any = mediaStorage.resolveStoredFile(safeImgUrl) ?: safeImgUrl
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceBg,
                                border = BorderStroke(1.dp, Slate200)
                            ) {
                                Column {
                                    AsyncImage(
                                        model = model,
                                        contentDescription = img.originalName,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(max = 280.dp)
                                            .background(Slate100)
                                            .clickable { onImageClick(safeImgUrl, img.originalName) }
                                    )
                                    HorizontalDivider(color = Slate200)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(CardWhite)
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${img.originalName} · ${PersianFormat.formatFileSize(img.size)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Slate600,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        TextButton(
                                            onClick = { onDownloadOrSave(safeImgUrl, img.originalName) }
                                        ) {
                                            Icon(Icons.Filled.Download, null, tint = BlueAccent, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("دانلود", color = BlueAccent, style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Files
            if (item.files.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item.files.forEach { file ->
                        val safeFileUrl = PersianFormat.sanitizeClientUrl(file.url)
                        if (safeFileUrl.isNotEmpty()) {
                            val isVideo = file.mimeType.startsWith("video/")
                            val isAudio = file.mimeType.startsWith("audio/")
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceBg,
                                border = BorderStroke(1.dp, Slate200)
                            ) {
                                Column {
                                    if (isVideo || isAudio) {
                                        InlineMediaPlayer(
                                            urlOrPath = safeFileUrl,
                                            isVideo = isVideo,
                                            mediaStorage = mediaStorage
                                        )
                                    }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Description,
                                                contentDescription = null,
                                                tint = EmeraldAccent,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = file.originalName,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = NavyPrimary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "حجم: ${PersianFormat.formatFileSize(file.size)}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Slate500
                                                )
                                            }
                                        }
                                        Button(
                                            onClick = { onOpenFile(safeFileUrl, file.mimeType, file.originalName) },
                                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent),
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                                        ) {
                                            Icon(Icons.Filled.Download, null, modifier = Modifier.size(15.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("باز کردن / ذخیره", style = MaterialTheme.typography.labelSmall)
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminFeedComposerBar(
    dayOfWeek: String,
    onDayOfWeekChange: (String) -> Unit,
    persianDate: String,
    onPersianDateChange: (String) -> Unit,
    subjectName: String,
    onSubjectNameChange: (String) -> Unit,
    title: String,
    onTitleChange: (String) -> Unit,
    textValue: TextFieldValue,
    onTextValueChange: (TextFieldValue) -> Unit,
    linkUrl: String,
    onLinkUrlChange: (String) -> Unit,
    linkTitle: String,
    onLinkTitleChange: (String) -> Unit,
    showLinkInputs: Boolean,
    onToggleLinkInputs: () -> Unit,
    showMetaInputs: Boolean,
    onToggleMetaInputs: () -> Unit,
    queuedImages: List<FeedAttachment>,
    onRemoveImage: (String) -> Unit,
    queuedFiles: List<FeedAttachment>,
    onRemoveFile: (String) -> Unit,
    important: Boolean,
    onToggleImportant: () -> Unit,
    replyTarget: FeedItem?,
    editingItem: FeedItem?,
    onCancelReplyOrEdit: () -> Unit,
    uploadingKind: String?,
    sending: Boolean,
    composerError: String,
    onApplyFormat: (String) -> Unit,
    onPickImages: () -> Unit,
    onPickFiles: () -> Unit,
    onSubmit: () -> Unit
) {
    var weekdayDropdownOpen by remember { mutableStateOf(false) }
    val hasSelection = !textValue.selection.collapsed

    Surface(
        color = CardWhite,
        border = BorderStroke(1.dp, Slate300),
        shadowElevation = 6.dp,
        shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Reply or Edit banner
            AnimatedVisibility(visible = replyTarget != null || editingItem != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BlueTint,
                    border = BorderStroke(1.dp, BlueAccent.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (editingItem != null) Icons.Filled.Edit else Icons.AutoMirrored.Filled.Reply,
                                contentDescription = null,
                                tint = BlueAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (editingItem != null) "در حال ویرایش پیام:" else "در حال پاسخ به:",
                                style = MaterialTheme.typography.labelMedium,
                                color = NavyPrimary
                            )
                            val preview = editingItem?.let {
                                it.title?.ifBlank { null } ?: stripFormattingMarkers(it.text).ifBlank { null } ?: it.subjectName
                            } ?: replyTarget?.let {
                                it.title?.ifBlank { null } ?: stripFormattingMarkers(it.text).ifBlank { null } ?: it.subjectName
                            } ?: ""
                            Text(
                                text = preview,
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate600,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = onCancelReplyOrEdit, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Filled.Close, stringResource(R.string.cd_close), modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            if (composerError.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = RedTint,
                    border = BorderStroke(1.dp, RedBorder)
                ) {
                    Text(
                        text = composerError,
                        style = MaterialTheme.typography.bodySmall,
                        color = RedError,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }
            }

            // Queued attachments strip
            if (queuedImages.isNotEmpty() || queuedFiles.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    queuedImages.forEach { img ->
                        AttachmentChip(
                            icon = Icons.Filled.Image,
                            iconTint = BlueAccent,
                            name = img.originalName,
                            size = img.size,
                            onRemove = { onRemoveImage(img.id) }
                        )
                    }
                    queuedFiles.forEach { file ->
                        AttachmentChip(
                            icon = Icons.Filled.Description,
                            iconTint = EmeraldAccent,
                            name = file.originalName,
                            size = file.size,
                            onRemove = { onRemoveFile(file.id) }
                        )
                    }
                }
            }

            // Floating Formatting Bar when text is selected
            AnimatedVisibility(visible = hasSelection) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = NavyPrimary
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "قالب‌بندی:",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFE2E8F0)
                        )
                        FormatActionChip("**", "برجسته", Icons.Filled.FormatBold) { onApplyFormat("**") }
                        FormatActionChip("*", "کج", Icons.Filled.FormatItalic) { onApplyFormat("*") }
                        FormatActionChip("__", "زیرخط", Icons.Filled.FormatUnderlined) { onApplyFormat("__") }
                        FormatActionChip("~~", "خط‌خورده", Icons.Filled.FormatStrikethrough) { onApplyFormat("~~") }
                        FormatActionChip("==", "هایلایت", Icons.Filled.Highlight) { onApplyFormat("==") }
                        FormatActionChip("`", "کد", Icons.Filled.Code) { onApplyFormat("`") }
                    }
                }
            }

            // Optional Link Row
            AnimatedVisibility(visible = showLinkInputs) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = linkUrl,
                        onValueChange = onLinkUrlChange,
                        placeholder = { Text("https://...", style = MaterialTheme.typography.bodySmall) },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = linkTitle,
                        onValueChange = onLinkTitleChange,
                        placeholder = { Text("عنوان لینک (اختیاری)", style = MaterialTheme.typography.bodySmall) },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Compact Metadata Toggle & Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onToggleMetaInputs,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (showMetaInputs) "بستن مشخصات درس/تاریخ" else "$dayOfWeek ${PersianFormat.toPersianDigits(persianDate)} · ${subjectName.ifBlank { "درس / تیتر" }}",
                            style = MaterialTheme.typography.labelSmall,
                            color = NavyPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (important) EmeraldTint else SurfaceBg,
                        border = BorderStroke(1.dp, if (important) EmeraldAccent.copy(alpha = 0.4f) else Slate200),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onToggleImportant)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (important) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                contentDescription = null,
                                tint = if (important) EmeraldDark else Slate500,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "مهم",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (important) EmeraldDark else Slate600
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(visible = showMetaInputs) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box {
                            OutlinedButton(
                                onClick = { weekdayDropdownOpen = true },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp)
                            ) {
                                Text(dayOfWeek, style = MaterialTheme.typography.bodySmall, color = NavyPrimary)
                            }
                            DropdownMenu(
                                expanded = weekdayDropdownOpen,
                                onDismissRequest = { weekdayDropdownOpen = false }
                            ) {
                                PersianFormat.PERSIAN_WEEKDAYS.forEach { w ->
                                    DropdownMenuItem(
                                        text = { Text(w) },
                                        onClick = {
                                            onDayOfWeekChange(w)
                                            weekdayDropdownOpen = false
                                        }
                                    )
                                }
                            }
                        }
                        OutlinedTextField(
                            value = persianDate,
                            onValueChange = onPersianDateChange,
                            placeholder = { Text("۱۴۰۵/۰۹/۲۲", style = MaterialTheme.typography.bodySmall) },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedTextField(
                            value = subjectName,
                            onValueChange = onSubjectNameChange,
                            placeholder = { Text("درس / موضوع (مثلاً ریاضی)", style = MaterialTheme.typography.bodySmall) },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = title,
                            onValueChange = onTitleChange,
                            placeholder = { Text("تیتر کوتاه (اختیاری)", style = MaterialTheme.typography.bodySmall) },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Main Composer Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                IconButton(
                    onClick = onPickImages,
                    enabled = uploadingKind == null,
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("composer_add_image")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Image,
                        contentDescription = stringResource(R.string.cd_add_image),
                        tint = BlueAccent
                    )
                }
                IconButton(
                    onClick = onPickFiles,
                    enabled = uploadingKind == null,
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("composer_add_file")
                ) {
                    Icon(
                        imageVector = Icons.Filled.AttachFile,
                        contentDescription = stringResource(R.string.cd_add_file),
                        tint = EmeraldAccent
                    )
                }
                IconButton(
                    onClick = onToggleLinkInputs,
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("composer_add_link")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Link,
                        contentDescription = stringResource(R.string.cd_add_link),
                        tint = if (showLinkInputs || linkUrl.isNotBlank()) BlueAccent else Slate600
                    )
                }

                OutlinedTextField(
                    value = textValue,
                    onValueChange = onTextValueChange,
                    placeholder = {
                        Text(
                            text = if (uploadingKind != null) "در حال بارگذاری فایل..." else "متن پیام را بنویسید...",
                            style = MaterialTheme.typography.bodySmall
                        )
                    },
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CardWhite,
                        unfocusedContainerColor = SurfaceBg,
                        focusedBorderColor = BlueAccent,
                        unfocusedBorderColor = Slate200
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("composer_text_input")
                )

                Button(
                    onClick = onSubmit,
                    enabled = !sending && uploadingKind == null,
                    colors = ButtonDefaults.buttonColors(containerColor = BlueAccent),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("composer_send_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = stringResource(R.string.cd_send),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AttachmentChip(
    icon: ImageVector,
    iconTint: Color,
    name: String,
    size: Long,
    onRemove: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = SurfaceBg,
        border = BorderStroke(1.dp, Slate200)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = iconTint, modifier = Modifier.size(14.dp))
            Text(
                text = "$name (${PersianFormat.formatFileSize(size)})",
                style = MaterialTheme.typography.labelSmall,
                color = NavyPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 160.dp)
            )
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = stringResource(R.string.cd_close),
                tint = Slate400,
                modifier = Modifier
                    .size(14.dp)
                    .clickable(onClick = onRemove)
            )
        }
    }
}

@Composable
private fun FormatActionChip(
    marker: String,
    label: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = Color.White.copy(alpha = 0.14f),
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .testTag("format_btn_$marker")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = Color.White, modifier = Modifier.size(14.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White)
        }
    }
}

@Composable
private fun FeedActionMenuDialog(
    item: FeedItem,
    headerTitle: String,
    adminLoggedIn: Boolean,
    confirmDeleteId: String?,
    onDismiss: () -> Unit,
    onCopyText: () -> Unit,
    onDownloadAttachment: (url: String, name: String) -> Unit,
    onReply: () -> Unit,
    onEdit: () -> Unit,
    onRequestDelete: () -> Unit,
    onConfirmDelete: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = CardWhite,
            border = BorderStroke(1.dp, Slate200),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SurfaceBg)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${item.subjectName.ifBlank { headerTitle }} · ${item.dayOfWeek} ${PersianFormat.toPersianDigits(item.persianDate)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = NavyPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val preview = item.title?.ifBlank { null }
                            ?: stripFormattingMarkers(item.text).ifBlank { null }
                            ?: "پیام دارای پیوست"
                        Text(
                            text = preview,
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate500,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, stringResource(R.string.cd_close))
                    }
                }
                HorizontalDivider(color = Slate200)

                Column(modifier = Modifier.padding(8.dp)) {
                    ActionMenuRow(
                        icon = Icons.Filled.ContentCopy,
                        tint = Slate600,
                        label = "کپی متن پیام",
                        onClick = onCopyText
                    )
                    item.images.forEach { img ->
                        val url = PersianFormat.sanitizeClientUrl(img.url)
                        if (url.isNotEmpty()) {
                            ActionMenuRow(
                                icon = Icons.Filled.Download,
                                tint = BlueAccent,
                                label = "دانلود ${img.originalName}",
                                trailing = PersianFormat.formatFileSize(img.size),
                                onClick = { onDownloadAttachment(url, img.originalName) }
                            )
                        }
                    }
                    item.files.forEach { file ->
                        val url = PersianFormat.sanitizeClientUrl(file.url)
                        if (url.isNotEmpty()) {
                            ActionMenuRow(
                                icon = Icons.Filled.Download,
                                tint = EmeraldAccent,
                                label = "دانلود ${file.originalName}",
                                trailing = PersianFormat.formatFileSize(file.size),
                                onClick = { onDownloadAttachment(url, file.originalName) }
                            )
                        }
                    }

                    if (adminLoggedIn) {
                        HorizontalDivider(color = Slate100, modifier = Modifier.padding(vertical = 4.dp))
                        ActionMenuRow(
                            icon = Icons.AutoMirrored.Filled.Reply,
                            tint = BlueAccent,
                            label = "ریپلای (پاسخ به این پیام)",
                            onClick = onReply
                        )
                        ActionMenuRow(
                            icon = Icons.Filled.Edit,
                            tint = BlueAccent,
                            label = "ویرایش پیام",
                            onClick = onEdit
                        )
                        if (confirmDeleteId == item.id) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = RedError,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(onClick = onConfirmDelete)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Filled.Delete, null, tint = Color.White, modifier = Modifier.size(18.dp))
                                        Text(
                                            text = "تایید حذف همیشگی پیام",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color.White
                                        )
                                    }
                                    Text("کلیک کنید", style = MaterialTheme.typography.labelSmall, color = Color.White)
                                }
                            }
                        } else {
                            ActionMenuRow(
                                icon = Icons.Filled.Delete,
                                tint = RedError,
                                label = "حذف پیام",
                                textColor = RedError,
                                onClick = onRequestDelete
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActionMenuRow(
    icon: ImageVector,
    tint: Color,
    label: String,
    trailing: String? = null,
    textColor: Color = NavyPrimary,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(18.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (trailing != null) {
            Text(trailing, style = MaterialTheme.typography.labelSmall, color = Slate400)
        }
    }
}
