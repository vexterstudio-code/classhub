package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ClassHubApplication
import com.example.data.media.MediaStorageManager
import com.example.model.Announcement
import com.example.model.AuthStatus
import com.example.model.Chapter
import com.example.model.Exam
import com.example.model.FeedAttachment
import com.example.model.FeedItem
import com.example.model.Homework
import com.example.model.MediaItem
import com.example.model.Post
import com.example.model.PublicSettings
import com.example.model.SearchResult
import com.example.model.StoredSettings
import com.example.model.Subject
import com.example.util.PersianFormat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ClassHubViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as ClassHubApplication
    private val repository = app.repository
    val mediaStorage: MediaStorageManager = app.mediaStorage

    val settings: StateFlow<StoredSettings> = repository.settingsFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        StoredSettings()
    )

    val feedItems: StateFlow<List<FeedItem>> = repository.feedItemsFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val mediaItems: StateFlow<List<MediaItem>> = repository.mediaItemsFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val subjects: StateFlow<List<Subject>> = repository.subjectsFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val chapters: StateFlow<List<Chapter>> = repository.chaptersFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val posts: StateFlow<List<Post>> = repository.postsFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val homework: StateFlow<List<Homework>> = repository.homeworkFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val exams: StateFlow<List<Exam>> = repository.examsFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val announcements: StateFlow<List<Announcement>> = repository.announcementsFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    private val _adminLoggedIn = MutableStateFlow(false)
    val adminLoggedIn: StateFlow<Boolean> = _adminLoggedIn.asStateFlow()

    private val _adminUsername = MutableStateFlow("")
    val adminUsername: StateFlow<String> = _adminUsername.asStateFlow()

    private val _authStatus = MutableStateFlow<AuthStatus?>(null)
    val authStatus: StateFlow<AuthStatus?> = _authStatus.asStateFlow()

    private val _authError = MutableStateFlow("")
    val authError: StateFlow<String> = _authError.asStateFlow()

    private val _authBusy = MutableStateFlow(false)
    val authBusy: StateFlow<Boolean> = _authBusy.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _searchResult = MutableStateFlow<SearchResult?>(null)
    val searchResult: StateFlow<SearchResult?> = _searchResult.asStateFlow()

    private val _searchLoading = MutableStateFlow(false)
    val searchLoading: StateFlow<Boolean> = _searchLoading.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureInitializedAndTrackVisit()
            refreshAuthStatus()
        }
    }

    fun showToast(message: String) {
        viewModelScope.launch {
            _toastMessage.value = message
            delay(2800)
            if (_toastMessage.value == message) {
                _toastMessage.value = null
            }
        }
    }

    fun refreshAuthStatus() {
        viewModelScope.launch {
            _authStatus.value = repository.getAuthStatus()
        }
    }

    fun clearAuthError() {
        _authError.value = ""
    }

    fun setupInitialAdmin(username: String, password: String, confirm: String) {
        if (password != confirm) {
            _authError.value = "رمز عبور و تکرار آن یکسان نیستند."
            return
        }
        viewModelScope.launch {
            _authBusy.value = true
            _authError.value = ""
            val result = withContext(Dispatchers.Default) {
                repository.setupInitialAdmin(username, password)
            }
            result.onSuccess { user ->
                _adminLoggedIn.value = true
                _adminUsername.value = user
                _authStatus.value = AuthStatus(needsSetup = false, envConfigured = false)
                showToast("حساب مدیر ایجاد شد و وارد شدید.")
            }.onFailure { err ->
                _authError.value = err.message ?: "خطا در ایجاد حساب مدیر"
            }
            _authBusy.value = false
        }
    }

    fun loginAdmin(username: String, password: String) {
        viewModelScope.launch {
            _authBusy.value = true
            _authError.value = ""
            val result = withContext(Dispatchers.Default) {
                repository.loginAdmin(username, password)
            }
            result.onSuccess { user ->
                _adminLoggedIn.value = true
                _adminUsername.value = user
                showToast("خوش آمدید، $user")
            }.onFailure { err ->
                _authError.value = err.message ?: "ورود ناموفق بود"
            }
            _authBusy.value = false
        }
    }

    fun logoutAdmin() {
        _adminLoggedIn.value = false
        _adminUsername.value = ""
        showToast("از پنل مدیریت خارج شدید.")
    }

    fun changeAdminPassword(currentPassword: String, newPassword: String, confirmPassword: String, onSuccess: () -> Unit) {
        if (newPassword != confirmPassword) {
            showToast("رمز عبور جدید و تکرار آن یکسان نیستند.")
            return
        }
        viewModelScope.launch {
            val result = withContext(Dispatchers.Default) {
                repository.changeAdminPassword(currentPassword, newPassword)
            }
            result.onSuccess {
                showToast("رمز عبور با موفقیت تغییر یافت.")
                onSuccess()
            }.onFailure { err ->
                showToast(err.message ?: "خطا در تغییر رمز عبور")
            }
        }
    }

    fun saveSettings(updated: PublicSettings) {
        viewModelScope.launch {
            repository.updatePublicSettings(updated).onSuccess {
                showToast("تنظیمات ذخیره شد.")
            }.onFailure {
                showToast("خطا در ذخیره تنظیمات.")
            }
        }
    }

    fun uploadAttachments(
        uris: List<Uri>,
        kind: String,
        onUploaded: (List<FeedAttachment>) -> Unit,
        onError: (String) -> Unit
    ) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            val uploadedList = mutableListOf<FeedAttachment>()
            var errMsg: String? = null
            withContext(Dispatchers.IO) {
                for (uri in uris) {
                    val res = repository.uploadMedia(uri)
                    res.onSuccess { m ->
                        uploadedList.add(
                            FeedAttachment(
                                id = m.id,
                                url = m.url,
                                originalName = m.originalName,
                                mimeType = m.mimeType,
                                size = m.size,
                                kind = kind
                            )
                        )
                    }.onFailure { e ->
                        errMsg = e.message ?: "خطا در آپلود فایل"
                    }
                    if (errMsg != null) break
                }
            }
            if (errMsg != null) {
                onError(errMsg!!)
            } else {
                onUploaded(uploadedList)
            }
        }
    }

    fun saveFeedItem(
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
        important: Boolean,
        onSuccess: (Boolean) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.saveFeedItem(
                editingId = editingId,
                section = section,
                subjectName = subjectName,
                dayOfWeek = dayOfWeek,
                persianDate = persianDate,
                title = title,
                text = text,
                linkUrl = linkUrl,
                linkTitle = linkTitle,
                images = images,
                files = files,
                replyToId = replyToId,
                important = important
            )
            result.onSuccess {
                val wasEditing = editingId != null
                showToast(if (wasEditing) "پیام ویرایش شد." else "پیام با موفقیت ارسال شد.")
                onSuccess(wasEditing)
            }.onFailure { e ->
                onError(e.message ?: "خطا در ذخیره پیام")
            }
        }
    }

    fun deleteFeedItem(id: String) {
        viewModelScope.launch {
            repository.deleteFeedItem(id)
            showToast("پیام با موفقیت حذف شد.")
        }
    }

    fun deleteMedia(id: String) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                repository.deleteMedia(id)
            }
            showToast("فایل حذف شد.")
        }
    }

    fun exportBackup(destUri: Uri) {
        viewModelScope.launch {
            val res = withContext(Dispatchers.IO) {
                repository.exportBackup(destUri)
            }
            res.onSuccess {
                showToast("نسخه پشتیبان با موفقیت ذخیره شد.")
            }.onFailure {
                showToast("خطا در تهیه نسخه پشتیبان.")
            }
        }
    }

    fun restoreBackup(sourceUri: Uri, onDone: () -> Unit) {
        viewModelScope.launch {
            val res = withContext(Dispatchers.IO) {
                repository.restoreBackup(sourceUri)
            }
            res.onSuccess { summary ->
                showToast(
                    "بازیابی انجام شد: ${PersianFormat.toPersianDigits(summary.restoredJsonCount)} فایل داده و ${PersianFormat.toPersianDigits(summary.restoredMediaCount)} فایل پیوست."
                )
                onDone()
            }.onFailure { e ->
                showToast(e.message ?: "خطا در بازیابی فایل پشتیبان")
                onDone()
            }
        }
    }

    fun runSearch(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            _searchResult.value = null
            return
        }
        viewModelScope.launch {
            _searchLoading.value = true
            val result = withContext(Dispatchers.Default) {
                repository.searchAll(trimmed)
            }
            _searchResult.value = result
            _searchLoading.value = false
        }
    }

    fun trackPostView(postId: String) {
        viewModelScope.launch {
            repository.incrementPostViews(postId)
        }
    }
}
