package com.example.data.media

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import com.example.model.MediaCategory
import com.example.model.MediaItem
import com.example.model.StoredSettings
import java.io.File
import java.time.Instant
import java.util.UUID

class MediaStorageManager(private val context: Context) {

    companion object {
        val BLOCKED_EXTENSIONS = setOf(
            "php", "phtml", "php3", "php4", "php5", "phar",
            "js", "mjs", "cjs", "ts", "jsx", "tsx",
            "html", "htm", "svg", "xml", "xhtml",
            "exe", "dll", "bat", "cmd", "sh", "bash", "ps1", "py", "rb", "pl", "cgi",
            "dex", "jar", "so", "apk"
        )
    }

    val uploadsRoot: File
        get() = File(context.filesDir, "uploads").also { root ->
            if (!root.exists()) root.mkdirs()
            MediaCategory.entries.forEach { cat ->
                val sub = File(root, cat.folder)
                if (!sub.exists()) sub.mkdirs()
            }
        }

    fun resolveStoredFile(urlOrPath: String?): File? {
        if (urlOrPath.isNullOrBlank()) return null
        val trimmed = urlOrPath.trim()
        if (trimmed.startsWith("/uploads/")) {
            val rel = trimmed.removePrefix("/uploads/")
            val candidate = File(uploadsRoot, rel).canonicalFile
            if (candidate.path.startsWith(uploadsRoot.canonicalPath + File.separator) && candidate.exists()) {
                return candidate
            }
            return null
        }
        if (trimmed.startsWith("file://")) {
            val path = Uri.parse(trimmed).path ?: return null
            val f = File(path)
            return if (f.exists()) f else null
        }
        if (trimmed.startsWith("/")) {
            val f = File(trimmed)
            return if (f.exists()) f else null
        }
        return null
    }

    fun getShareableUri(urlOrPath: String): Uri? {
        val file = resolveStoredFile(urlOrPath) ?: return null
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    fun openFileInExternalViewer(urlOrPath: String, mimeType: String): Boolean {
        val file = resolveStoredFile(urlOrPath)
        if (file != null) {
            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(contentUri, mimeType.ifBlank { "*/*" })
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            return try {
                context.startActivity(Intent.createChooser(intent, file.name).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                true
            } catch (_: Exception) {
                false
            }
        }
        if (urlOrPath.startsWith("http://") || urlOrPath.startsWith("https://")) {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(urlOrPath)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            return try {
                context.startActivity(intent)
                true
            } catch (_: Exception) {
                false
            }
        }
        return false
    }

    fun copyStoredFileToDestination(urlOrPath: String, destinationUri: Uri): Boolean {
        val file = resolveStoredFile(urlOrPath) ?: return false
        return try {
            context.contentResolver.openOutputStream(destinationUri)?.use { out ->
                file.inputStream().use { input ->
                    input.copyTo(out)
                }
            } != null
        } catch (_: Exception) {
            false
        }
    }

    fun importUri(uri: Uri, settings: StoredSettings): Result<MediaItem> {
        return try {
            val resolver = context.contentResolver
            val resolvedMime = resolver.getType(uri).orEmpty()
            var originalName = queryDisplayName(uri) ?: "file_${System.currentTimeMillis()}"
            var ext = originalName.substringAfterLast('.', "").lowercase()
            if (ext == originalName.lowercase() || ext.isBlank()) {
                val guessed = MimeTypeMap.getSingleton().getExtensionFromMimeType(resolvedMime)?.lowercase()
                if (!guessed.isNullOrBlank()) {
                    ext = guessed
                    originalName = "$originalName.$ext"
                } else {
                    ext = ""
                }
            }

            if (ext.isBlank() || BLOCKED_EXTENSIONS.contains(ext)) {
                return Result.failure(IllegalArgumentException("پسوند فایل (.${ext.ifBlank { "نامشخص" }}) مجاز نیست."))
            }

            val allowed = settings.allowedExtensions.map { it.lowercase() }
            if (!allowed.contains(ext)) {
                return Result.failure(IllegalArgumentException("پسوند فایل (.$ext) در تنظیمات مجاز نیست."))
            }

            val bytes = resolver.openInputStream(uri)?.use { it.readBytes() }
                ?: return Result.failure(IllegalStateException("خواندن فایل ناموفق بود."))

            val maxBytes = settings.maxUploadSizeMB.coerceIn(1, 50).toLong() * 1024L * 1024L
            if (bytes.size > maxBytes) {
                return Result.failure(
                    IllegalArgumentException("حجم فایل از حد مجاز (${settings.maxUploadSizeMB} مگابایت) بیشتر است.")
                )
            }

            val validation = validateCategoryAndMagic(ext, bytes, resolvedMime)
                ?: return Result.failure(
                    IllegalArgumentException("محتوای فایل با پسوند آن هم‌خوانی ندارد یا فرمت فایل غیرمجاز است.")
                )

            val root = uploadsRoot
            val safeFilename = "${UUID.randomUUID()}.$ext"
            val catDir = File(root, validation.first.folder)
            if (!catDir.exists()) catDir.mkdirs()
            val destFile = File(catDir, safeFilename)
            destFile.writeBytes(bytes)

            val item = MediaItem(
                id = "media-${UUID.randomUUID().toString().take(8)}",
                filename = safeFilename,
                originalName = originalName.take(180),
                category = validation.first.folder,
                mimeType = validation.second,
                size = bytes.size.toLong(),
                url = "/uploads/${validation.first.folder}/$safeFilename",
                uploadedAt = Instant.now().toString()
            )
            Result.success(item)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun deleteMediaFile(item: MediaItem) {
        val cat = MediaCategory.fromFolder(item.category)
        val catDir = File(uploadsRoot, cat.folder).canonicalFile
        val target = File(catDir, File(item.filename).name).canonicalFile
        if (target.path.startsWith(catDir.path + File.separator) && target.exists()) {
            target.delete()
        }
    }

    fun validateCategoryAndMagic(
        ext: String,
        buffer: ByteArray,
        fallbackMime: String = ""
    ): Pair<MediaCategory, String>? {
        val lower = ext.lowercase()
        if (BLOCKED_EXTENSIONS.contains(lower)) return null

        return when (lower) {
            "jpg", "jpeg" -> {
                val ok = buffer.size >= 3 &&
                    (buffer[0].toInt() and 0xFF) == 0xFF &&
                    (buffer[1].toInt() and 0xFF) == 0xD8 &&
                    (buffer[2].toInt() and 0xFF) == 0xFF
                if (ok) MediaCategory.IMAGES to "image/jpeg" else null
            }
            "png" -> {
                val ok = buffer.size >= 8 &&
                    (buffer[0].toInt() and 0xFF) == 0x89 &&
                    buffer[1] == 0x50.toByte() &&
                    buffer[2] == 0x4E.toByte() &&
                    buffer[3] == 0x47.toByte()
                if (ok) MediaCategory.IMAGES to "image/png" else null
            }
            "gif" -> {
                val head = if (buffer.size >= 6) String(buffer, 0, 6, Charsets.US_ASCII) else ""
                if (head == "GIF87a" || head == "GIF89a") MediaCategory.IMAGES to "image/gif" else null
            }
            "webp" -> {
                val riff = buffer.size >= 12 && String(buffer, 0, 4, Charsets.US_ASCII) == "RIFF"
                val webp = buffer.size >= 12 && String(buffer, 8, 4, Charsets.US_ASCII) == "WEBP"
                if (riff && webp) MediaCategory.IMAGES to "image/webp" else null
            }
            "pdf" -> {
                val ok = buffer.size >= 5 && String(buffer, 0, 5, Charsets.US_ASCII) == "%PDF-"
                if (ok) MediaCategory.PDF to "application/pdf" else null
            }
            "mp4" -> {
                val ok = buffer.size >= 8 && String(buffer, 4, 4, Charsets.US_ASCII) == "ftyp"
                if (ok) MediaCategory.VIDEOS to "video/mp4" else null
            }
            "webm" -> {
                val ok = buffer.size >= 4 &&
                    (buffer[0].toInt() and 0xFF) == 0x1A &&
                    (buffer[1].toInt() and 0xFF) == 0x45 &&
                    (buffer[2].toInt() and 0xFF) == 0xDF &&
                    (buffer[3].toInt() and 0xFF) == 0xA3
                if (ok) MediaCategory.VIDEOS to "video/webm" else null
            }
            "docx", "pptx", "xlsx", "zip" -> {
                val ok = buffer.size >= 4 && buffer[0] == 0x50.toByte() && buffer[1] == 0x4B.toByte()
                val mime = when (lower) {
                    "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                    "pptx" -> "application/vnd.openxmlformats-officedocument.presentationml.presentation"
                    "xlsx" -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                    else -> "application/zip"
                }
                if (ok) MediaCategory.DOCUMENTS to mime else null
            }
            "mp3" -> {
                val id3 = buffer.size >= 3 && String(buffer, 0, 3, Charsets.US_ASCII) == "ID3"
                val sync = buffer.size >= 2 &&
                    (buffer[0].toInt() and 0xFF) == 0xFF &&
                    (buffer[1].toInt() and 0xE0) == 0xE0
                if (id3 || sync) MediaCategory.DOCUMENTS to "audio/mpeg" else null
            }
            "ogg" -> {
                val ok = buffer.size >= 4 && String(buffer, 0, 4, Charsets.US_ASCII) == "OggS"
                if (ok) MediaCategory.DOCUMENTS to "audio/ogg" else null
            }
            "wav" -> {
                val riff = buffer.size >= 12 && String(buffer, 0, 4, Charsets.US_ASCII) == "RIFF"
                val wave = buffer.size >= 12 && String(buffer, 8, 4, Charsets.US_ASCII) == "WAVE"
                if (riff && wave) MediaCategory.DOCUMENTS to "audio/wav" else null
            }
            "m4a" -> {
                val ok = buffer.size >= 8 && String(buffer, 4, 4, Charsets.US_ASCII) == "ftyp"
                if (ok) MediaCategory.DOCUMENTS to "audio/mp4" else null
            }
            "txt" -> {
                val hasNull = buffer.any { it == 0.toByte() }
                if (!hasNull) MediaCategory.DOCUMENTS to "text/plain" else null
            }
            else -> {
                if (fallbackMime.startsWith("image/")) MediaCategory.IMAGES to fallbackMime
                else if (fallbackMime.startsWith("video/")) MediaCategory.VIDEOS to fallbackMime
                else MediaCategory.DOCUMENTS to (fallbackMime.ifBlank { "application/octet-stream" })
            }
        }
    }

    private fun queryDisplayName(uri: Uri): String? {
        return try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) cursor.getString(idx) else null
                } else null
            }
        } catch (_: Exception) {
            null
        }
    }
}
