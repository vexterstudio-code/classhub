package com.example.util

import android.icu.text.SimpleDateFormat
import android.icu.util.ULocale
import java.time.Instant
import java.util.Date

object PersianFormat {
    private val PERSIAN_DIGITS = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

    val PERSIAN_WEEKDAYS = listOf(
        "شنبه",
        "یکشنبه",
        "دوشنبه",
        "سه‌شنبه",
        "چهارشنبه",
        "پنج‌شنبه",
        "جمعه"
    )

    val BLOCK_TYPE_LABELS = mapOf(
        "text" to "متن آموزشی",
        "note" to "نکته مهم",
        "image" to "تصویر",
        "pdf" to "فایل PDF",
        "video_file" to "فایل ویدیویی",
        "video_url" to "ویدیوی اینترنتی",
        "link" to "پیوند وب‌سایت",
        "qa" to "پرسش و پاسخ",
        "homework" to "تکلیف کلاسی",
        "announcement" to "اطلاعیه"
    )

    fun toPersianDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(PERSIAN_DIGITS[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun toPersianDigits(number: Number): String = toPersianDigits(number.toString())

    fun formatFileSize(bytes: Long): String {
        if (bytes <= 0L) return "۰ بایت"
        if (bytes < 1024L) return "${toPersianDigits(bytes)} بایت"
        if (bytes < 1024L * 1024L) {
            val kb = String.format(java.util.Locale.US, "%.1f", bytes / 1024.0)
            return "${toPersianDigits(kb)} کیلوبایت"
        }
        val mb = String.format(java.util.Locale.US, "%.1f", bytes / (1024.0 * 1024.0))
        return "${toPersianDigits(mb)} مگابایت"
    }

    fun formatPersianDate(isoString: String): String {
        if (isoString.isBlank()) return ""
        return try {
            val date = Date.from(Instant.parse(isoString))
            val locale = ULocale("fa_IR@calendar=persian")
            val fmt = SimpleDateFormat("d MMMM yyyy", locale)
            toPersianDigits(fmt.format(date))
        } catch (_: Exception) {
            toPersianDigits(isoString)
        }
    }

    fun formatPersianTime(isoString: String): String {
        if (isoString.isBlank()) return ""
        return try {
            val date = Date.from(Instant.parse(isoString))
            val locale = ULocale("fa_IR@calendar=persian")
            val fmt = SimpleDateFormat("HH:mm", locale)
            toPersianDigits(fmt.format(date))
        } catch (_: Exception) {
            ""
        }
    }

    fun getTodayPersianDateInfo(): Pair<String, String> {
        return try {
            val now = Date()
            val locale = ULocale("fa_IR@calendar=persian")
            val weekday = SimpleDateFormat("EEEE", locale).format(now).ifBlank { "شنبه" }
            val dateStr = toPersianDigits(SimpleDateFormat("yyyy/MM/dd", locale).format(now))
            weekday to dateStr
        } catch (_: Exception) {
            "شنبه" to "۱۴۰۵/۰۹/۲۲"
        }
    }

    fun sanitizeClientUrl(raw: String?): String {
        if (raw.isNullOrBlank()) return ""
        val trimmed = raw.trim()
        if (trimmed.startsWith("/uploads/") || trimmed.startsWith("file://") || trimmed.startsWith("/")) {
            return trimmed
        }
        val lower = trimmed.lowercase()
        return if (lower.startsWith("http://") || lower.startsWith("https://")) trimmed else ""
    }
}
