package com.example.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateUtils {
    private val dateFmt: ThreadLocal<SimpleDateFormat> = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue(): SimpleDateFormat =
            SimpleDateFormat("yyyy-MM-dd", Locale.US)
    }

    private val timeFmt: ThreadLocal<SimpleDateFormat> = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue(): SimpleDateFormat =
            SimpleDateFormat("hh:mm a", Locale.US)
    }

    private val dateTimeFmt: ThreadLocal<SimpleDateFormat> = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue(): SimpleDateFormat =
            SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
    }

    fun todayDate(): String = dateFmt.get()?.format(Date()) ?: ""

    fun currentTime(): String = timeFmt.get()?.format(Date()) ?: ""

    fun formatMillis(millis: Long): String = dateFmt.get()?.format(Date(millis)) ?: ""

    fun formatDateTime(millis: Long): String = dateTimeFmt.get()?.format(Date(millis)) ?: ""

    fun isPastDate(dateStr: String): Boolean {
        if (dateStr.isBlank()) return false
        return try {
            val parsed = dateFmt.get()?.parse(dateStr.trim()) ?: return false
            val today = dateFmt.get()?.parse(todayDate()) ?: return false
            parsed.before(today)
        } catch (_: Exception) {
            false
        }
    }
}
