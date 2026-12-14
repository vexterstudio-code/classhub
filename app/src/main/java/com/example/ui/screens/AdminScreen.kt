package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AuthStatus
import com.example.model.FeedItem
import com.example.model.FeedSection
import com.example.model.MediaItem
import com.example.model.PublicSettings
import com.example.model.StoredSettings
import com.example.ui.ClassHubViewModel
import com.example.ui.theme.BlueAccent
import com.example.ui.theme.BlueTint
import com.example.ui.theme.CardWhite
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldTint
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.RedBorder
import com.example.ui.theme.RedError
import com.example.ui.theme.RedTint
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600
import com.example.ui.theme.Slate700
import com.example.ui.theme.SurfaceBg
import com.example.util.PersianFormat

private enum class AdminTab(val key: String, val label: String) {
    VIRTUAL_CLASS(FeedSection.VIRTUAL_CLASS.key, "کلاس مجازی"),
    HOMEWORK(FeedSection.HOMEWORK.key, "تکالیف"),
    NEWS(FeedSection.NEWS.key, "اخبار"),
    SETTINGS("settings", "فایل‌ها و تنظیمات")
}

@Composable
fun AdminScreen(
    adminLoggedIn: Boolean,
    adminUsername: String,
    authStatus: AuthStatus?,
    authError: String,
    authBusy: Boolean,
    settings: StoredSettings,
    feedItems: List<FeedItem>,
    mediaItems: List<MediaItem>,
    viewModel: ClassHubViewModel,
    onBackToSite: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(Unit) {
        viewModel.refreshAuthStatus()
    }

    if (!adminLoggedIn) {
        AdminAuthView(
            authStatus = authStatus,
            authError = authError,
            authBusy = authBusy,
            onSetup = { u, p, c -> viewModel.setupInitialAdmin(u, p, c) },
            onLogin = { u, p -> viewModel.loginAdmin(u, p) },
            onBackToSite = onBackToSite,
            modifier = modifier
        )
        return
    }

    var activeTab by remember { mutableStateOf(AdminTab.VIRTUAL_CLASS) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SurfaceBg)
    ) {
        // Admin Header Strip
        Surface(
            color = CardWhite,
            border = BorderStroke(1.dp, Slate200)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "مدیریت کلاس‌هاب",
                            style = MaterialTheme.typography.titleLarge,
                            color = NavyPrimary
                        )
                        if (adminUsername.isNotBlank()) {
                            Text(
                                text = "کاربر فعال: $adminUsername",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate500
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onBackToSite,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, Slate200),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("admin_back_to_site_btn")
                        ) {
                            Text("نمایش سایت", color = NavyPrimary)
                        }
                        OutlinedButton(
                            onClick = { viewModel.logoutAdmin() },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, RedBorder),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = RedError),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("admin_logout_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Logout, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("خروج")
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AdminTab.entries.forEach { tab ->
                        val selected = activeTab == tab
                        val label = when (tab) {
                            AdminTab.VIRTUAL_CLASS -> "${tab.label} (${PersianFormat.toPersianDigits(feedItems.count { it.section == FeedSection.VIRTUAL_CLASS.key })})"
                            AdminTab.HOMEWORK -> "${tab.label} (${PersianFormat.toPersianDigits(feedItems.count { it.section == FeedSection.HOMEWORK.key })})"
                            AdminTab.NEWS -> "${tab.label} (${PersianFormat.toPersianDigits(feedItems.count { it.section == FeedSection.NEWS.key })})"
                            AdminTab.SETTINGS -> tab.label
                        }
                        FilterChip(
                            selected = selected,
                            onClick = { activeTab = tab },
                            label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NavyPrimary,
                                selectedLabelColor = CardWhite,
                                containerColor = SurfaceBg,
                                labelColor = Slate700
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = Slate200,
                                selectedBorderColor = NavyPrimary
                            ),
                            modifier = Modifier.testTag("admin_tab_${tab.key}")
                        )
                    }
                }
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            when (activeTab) {
                AdminTab.VIRTUAL_CLASS, AdminTab.HOMEWORK, AdminTab.NEWS -> {
                    FeedSectionScreen(
                        section = activeTab.key,
                        allFeedItems = feedItems,
                        adminLoggedIn = true,
                        viewModel = viewModel,
                        embeddedInAdmin = true
                    )
                }

                AdminTab.SETTINGS -> {
                    AdminSettingsAndFilesTab(
                        settings = settings,
                        envConfigured = authStatus?.envConfigured == true,
                        mediaItems = mediaItems,
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminAuthView(
    authStatus: AuthStatus?,
    authError: String,
    authBusy: Boolean,
    onSetup: (String, String, String) -> Unit,
    onLogin: (String, String) -> Unit,
    onBackToSite: () -> Unit,
    modifier: Modifier = Modifier
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    val needsSetup = authStatus?.needsSetup == true
    val envConfigured = authStatus?.envConfigured == true

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SurfaceBg)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp),
            shape = RoundedCornerShape(20.dp),
            color = CardWhite,
            border = BorderStroke(1.dp, Slate200),
            shadowElevation = 2.dp
        ) {
            Column {
                Image(
                    painter = painterResource(id = R.drawable.img_classroom_banner_accent),
                    contentDescription = "نمای دبیرستان و پنل مدیریت",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .background(Slate100)
                )

                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = BlueTint,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Lock, null, tint = BlueAccent, modifier = Modifier.size(20.dp))
                            }
                        }
                        Column {
                            Text(
                                text = if (needsSetup) "راه‌اندازی حساب مدیر" else "ورود به پنل مدیریت",
                                style = MaterialTheme.typography.headlineSmall,
                                color = NavyPrimary
                            )
                            Text(
                                text = if (needsSetup) {
                                    "برای اولین بار نام کاربری و رمز عبور مدیر کلاس را تعیین کنید."
                                } else if (envConfigured) {
                                    "رمز مدیر از طریق تنظیمات محیطی (ADMIN_PASSCODE) پیکربندی شده است."
                                } else {
                                    "برای ارسال پیام، ویرایش یا مدیریت فایل‌ها وارد شوید."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate600
                            )
                        }
                    }

                    if (authError.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = RedTint,
                            border = BorderStroke(1.dp, RedBorder)
                        ) {
                            Text(
                                text = authError,
                                style = MaterialTheme.typography.bodySmall,
                                color = RedError,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp)
                            )
                        }
                    }

                    if (needsSetup || !envConfigured) {
                        OutlinedTextField(
                            value = username,
                            onValueChange = { username = it },
                            label = { Text("نام کاربری مدیر") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = adminFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_username_input")
                        )
                    }

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text(if (needsSetup) "رمز عبور (حداقل ۶ کاراکتر)" else "رمز عبور") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        shape = RoundedCornerShape(12.dp),
                        colors = adminFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_password_input")
                    )

                    if (needsSetup) {
                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = { confirmPassword = it },
                            label = { Text("تکرار رمز عبور") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            shape = RoundedCornerShape(12.dp),
                            colors = adminFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_confirm_password_input")
                        )
                    }

                    Button(
                        onClick = {
                            if (needsSetup) onSetup(username, password, confirmPassword)
                            else onLogin(username, password)
                        },
                        enabled = !authBusy && authStatus != null,
                        colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("admin_auth_submit_btn")
                    ) {
                        if (authBusy) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = CardWhite, strokeWidth = 2.dp)
                        } else {
                            Text(if (needsSetup) "ایجاد حساب و ورود" else "ورود به پنل مدیریت")
                        }
                    }

                    OutlinedButton(
                        onClick = onBackToSite,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Slate200),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("admin_auth_back_btn")
                    ) {
                        Text("بازگشت به صفحه اصلی", color = Slate700)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminSettingsAndFilesTab(
    settings: StoredSettings,
    envConfigured: Boolean,
    mediaItems: List<MediaItem>,
    viewModel: ClassHubViewModel
) {
    var schoolName by remember(settings.schoolName) { mutableStateOf(settings.schoolName) }
    var className by remember(settings.className) { mutableStateOf(settings.className) }
    var academicYear by remember(settings.academicYear) { mutableStateOf(settings.academicYear) }
    var tagline by remember(settings.tagline) { mutableStateOf(settings.tagline) }
    var maxUploadMb by remember(settings.maxUploadSizeMB) { mutableStateOf(settings.maxUploadSizeMB.toString()) }

    var currentPass by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }
    var confirmPass by remember { mutableStateOf("") }

    var mediaFilter by remember { mutableStateOf("all") }
    var confirmDeleteMediaId by remember { mutableStateOf<String?>(null) }
    var restoringBackup by remember { mutableStateOf(false) }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/zip")
    ) { uri ->
        if (uri != null) {
            viewModel.exportBackup(uri)
        }
    }

    val restoreBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            restoringBackup = true
            viewModel.restoreBackup(uri) {
                restoringBackup = false
            }
        }
    }

    val filteredMedia = remember(mediaItems, mediaFilter) {
        if (mediaFilter == "all") mediaItems
        else mediaItems.filter { it.category == mediaFilter }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceBg),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 900.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Class Settings Card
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
                        Text("تنظیمات کلاس و سامانه", style = MaterialTheme.typography.titleLarge, color = NavyPrimary)
                        OutlinedTextField(
                            value = schoolName,
                            onValueChange = { schoolName = it },
                            label = { Text("نام مدرسه") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = adminFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_school_input")
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = className,
                                onValueChange = { className = it },
                                label = { Text("نام کلاس") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = adminFieldColors(),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_class_input")
                            )
                            OutlinedTextField(
                                value = academicYear,
                                onValueChange = { academicYear = it },
                                label = { Text("سال تحصیلی") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = adminFieldColors(),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_year_input")
                            )
                        }
                        OutlinedTextField(
                            value = tagline,
                            onValueChange = { tagline = it },
                            label = { Text("شعار و عنوان اصلی صفحه") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = adminFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_tagline_input")
                        )
                        OutlinedTextField(
                            value = maxUploadMb,
                            onValueChange = { maxUploadMb = it.filter { ch -> ch.isDigit() } },
                            label = { Text("حداکثر حجم آپلود (مگابایت، ۱ تا ۵۰)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(12.dp),
                            colors = adminFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_max_upload_input")
                        )
                        Button(
                            onClick = {
                                val parsedMax = maxUploadMb.toIntOrNull()?.coerceIn(1, 50) ?: settings.maxUploadSizeMB
                                viewModel.saveSettings(
                                    PublicSettings(
                                        schoolName = schoolName.trim().ifBlank { settings.schoolName },
                                        className = className.trim().ifBlank { settings.className },
                                        academicYear = academicYear.trim().ifBlank { settings.academicYear },
                                        tagline = tagline.trim().ifBlank { settings.tagline },
                                        maxUploadSizeMB = parsedMax,
                                        allowedExtensions = settings.allowedExtensions
                                    )
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BlueAccent),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("settings_save_btn")
                        ) {
                            Text("ذخیره تنظیمات")
                        }
                    }
                }
            }

            // Password Change Card (only when stored credential is in use)
            if (!envConfigured) {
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
                            Text("تغییر رمز عبور مدیر", style = MaterialTheme.typography.titleLarge, color = NavyPrimary)
                            OutlinedTextField(
                                value = currentPass,
                                onValueChange = { currentPass = it },
                                label = { Text("رمز عبور فعلی") },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                shape = RoundedCornerShape(12.dp),
                                colors = adminFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("password_current_input")
                            )
                            OutlinedTextField(
                                value = newPass,
                                onValueChange = { newPass = it },
                                label = { Text("رمز عبور جدید (حداقل ۶ کاراکتر)") },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                shape = RoundedCornerShape(12.dp),
                                colors = adminFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("password_new_input")
                            )
                            OutlinedTextField(
                                value = confirmPass,
                                onValueChange = { confirmPass = it },
                                label = { Text("تکرار رمز عبور جدید") },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                shape = RoundedCornerShape(12.dp),
                                colors = adminFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("password_confirm_input")
                            )
                            Button(
                                onClick = {
                                    viewModel.changeAdminPassword(currentPass, newPass, confirmPass) {
                                        currentPass = ""
                                        newPass = ""
                                        confirmPass = ""
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("password_change_btn")
                            ) {
                                Text("به‌روزرسانی رمز عبور")
                            }
                        }
                    }
                }
            }

            // Backup & Restore Card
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
                        Text("پشتیبان‌گیری و بازیابی (ZIP)", style = MaterialTheme.typography.titleLarge, color = NavyPrimary)
                        Text(
                            text = "تمامی پیام‌ها، تنظیمات و فایل‌های پیوست در قالب فایل ZIP سازگار با کلاس‌هاب ذخیره یا بازیابی می‌شوند.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate600
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    exportBackupLauncher.launch("classhub-backup.zip")
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("backup_export_btn")
                            ) {
                                Icon(Icons.Filled.CloudDownload, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("دریافت نسخه پشتیبان (ZIP)")
                            }

                            OutlinedButton(
                                onClick = {
                                    restoreBackupLauncher.launch(arrayOf("application/zip", "application/octet-stream", "*/*"))
                                },
                                enabled = !restoringBackup,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Slate200),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("backup_restore_btn")
                            ) {
                                if (restoringBackup) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.Filled.CloudUpload, null, modifier = Modifier.size(18.dp), tint = BlueAccent)
                                }
                                Spacer(Modifier.width(6.dp))
                                Text("بازیابی از فایل ZIP", color = NavyPrimary)
                            }
                        }
                    }
                }
            }

            // Media Library Header & Filter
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
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("کتابخانه فایل‌های پیوست", style = MaterialTheme.typography.titleLarge, color = NavyPrimary)
                            Text(
                                text = "${PersianFormat.toPersianDigits(filteredMedia.size)} فایل",
                                style = MaterialTheme.typography.labelMedium,
                                color = BlueAccent
                            )
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                "all" to "همه",
                                "images" to "تصاویر",
                                "pdf" to "PDF",
                                "videos" to "ویدیوها",
                                "documents" to "اسناد و صوت"
                            ).forEach { (key, label) ->
                                val selected = mediaFilter == key
                                FilterChip(
                                    selected = selected,
                                    onClick = { mediaFilter = key },
                                    label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = BlueTint,
                                        selectedLabelColor = BlueAccent
                                    ),
                                    modifier = Modifier.testTag("media_filter_$key")
                                )
                            }
                        }
                    }
                }
            }

            if (filteredMedia.isEmpty()) {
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
                            Text("فایلی در این بخش وجود ندارد.", style = MaterialTheme.typography.bodyMedium, color = Slate500)
                        }
                    }
                }
            } else {
                items(filteredMedia, key = { it.id }) { media ->
                    MediaLibraryRow(
                        item = media,
                        viewModel = viewModel,
                        confirmingDelete = confirmDeleteMediaId == media.id,
                        onOpen = {
                            val opened = viewModel.mediaStorage.openFileInExternalViewer(media.url, media.mimeType)
                            if (!opened) viewModel.showToast("برنامه‌ای برای باز کردن این فایل یافت نشد.")
                        },
                        onRequestDelete = { confirmDeleteMediaId = media.id },
                        onConfirmDelete = {
                            viewModel.deleteMedia(media.id)
                            confirmDeleteMediaId = null
                        },
                        onCancelDelete = { confirmDeleteMediaId = null }
                    )
                }
            }
        }
    }
}

@Composable
private fun MediaLibraryRow(
    item: MediaItem,
    viewModel: ClassHubViewModel,
    confirmingDelete: Boolean,
    onOpen: () -> Unit,
    onRequestDelete: () -> Unit,
    onConfirmDelete: () -> Unit,
    onCancelDelete: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onOpen)
            .testTag("media_item_${item.id}"),
        shape = RoundedCornerShape(14.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, Slate200)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (item.category == "images") {
                    val model: Any = viewModel.mediaStorage.resolveStoredFile(item.url) ?: item.url
                    AsyncImage(
                        model = model,
                        contentDescription = item.originalName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Slate100)
                    )
                } else {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SurfaceBg,
                        border = BorderStroke(1.dp, Slate200),
                        modifier = Modifier.size(52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            val icon = when (item.category) {
                                "pdf" -> Icons.Filled.PictureAsPdf
                                "videos" -> Icons.Filled.VideoFile
                                "images" -> Icons.Filled.Image
                                else -> Icons.Filled.Description
                            }
                            Icon(icon, null, tint = BlueAccent, modifier = Modifier.size(24.dp))
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = item.originalName,
                        style = MaterialTheme.typography.titleSmall,
                        color = NavyPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${PersianFormat.formatFileSize(item.size)} · ${PersianFormat.formatPersianDate(item.uploadedAt)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate500
                    )
                }

                IconButton(
                    onClick = onRequestDelete,
                    modifier = Modifier.testTag("delete_media_${item.id}")
                ) {
                    Icon(Icons.Filled.Delete, contentDescription = "حذف فایل", tint = RedError)
                }
            }

            if (confirmingDelete) {
                HorizontalDivider(color = Slate200)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("آیا از حذف این فایل مطمئن هستید؟", style = MaterialTheme.typography.bodySmall, color = RedError)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(onClick = onCancelDelete, shape = RoundedCornerShape(8.dp)) {
                            Text("انصراف")
                        }
                        Button(
                            onClick = onConfirmDelete,
                            colors = ButtonDefaults.buttonColors(containerColor = RedError),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("حذف")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun adminFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = CardWhite,
    unfocusedContainerColor = SurfaceBg,
    focusedBorderColor = BlueAccent,
    unfocusedBorderColor = Slate200
)
