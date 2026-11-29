package com.footballanalytics.presentation.ui.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

fun formatDate(utcDateString: String, pattern: String = "dd MMM"): String {
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault()).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val outputFormat = SimpleDateFormat(pattern, Locale.getDefault())
        val date = inputFormat.parse(utcDateString)
        outputFormat.format(date)
    } catch (e: Exception) {
        utcDateString
    }
}

fun formatTime(utcDateString: String): String {
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault()).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val outputFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        val date = inputFormat.parse(utcDateString)
        outputFormat.format(date)
    } catch (e: Exception) {
        ""
    }
}

fun formatFullDateTime(utcDateString: String): String {
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault()).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val outputFormat = SimpleDateFormat("EEEE، dd MMMM yyyy - HH:mm", Locale.getDefault())
        val date = inputFormat.parse(utcDateString)
        outputFormat.format(date)
    } catch (e: Exception) {
        utcDateString
    }
}

fun getRelativeTime(utcDateString: String): String {
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault()).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val date = inputFormat.parse(utcDateString)
        val now = Date()
        val diffMs = now.time - date.time
        val diffMinutes = diffMs / (1000 * 60)
        val diffHours = diffMinutes / 60
        val diffDays = diffHours / 24

        return when {
            diffMinutes < 1 -> "الآن"
            diffMinutes < 60 -> "منذ $diffMinutes دقيقة"
            diffHours < 24 -> "منذ $diffHours ساعة"
            diffDays < 7 -> "منذ $diffDays يوم"
            else -> formatDate(utcDateString)
        }
    } catch (e: Exception) {
        ""
    }
}