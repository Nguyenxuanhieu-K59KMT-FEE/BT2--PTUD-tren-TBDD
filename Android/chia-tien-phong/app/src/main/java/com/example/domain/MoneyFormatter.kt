package com.example.domain

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

/**
 * Tiện ích định dạng tiền tệ (VNĐ) và ngày tháng thuần Kotlin, không dùng số thực.
 */
object MoneyFormatter {
    private val DATE_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

    /**
     * Định dạng số nguyên Long thành chuỗi dạng "150.000 đ".
     * Hỗ trợ cả số âm (ví dụ "-50.000 đ").
     */
    fun formatVnd(amount: Long): String {
        val isNegative = amount < 0L
        val digits = if (isNegative) {
            if (amount == Long.MIN_VALUE) "9223372036854775808" else (-amount).toString()
        } else {
            amount.toString()
        }
        val formattedDigits = buildString {
            val len = digits.length
            for (i in 0 until len) {
                if (i > 0 && (len - i) % 3 == 0) {
                    append('.')
                }
                append(digits[i])
            }
        }
        return if (isNegative) "-$formattedDigits đ" else "$formattedDigits đ"
    }

    /**
     * Định dạng số nguyên không kèm hậu tố "đ", ví dụ "150.000".
     */
    fun formatNumber(amount: Long): String {
        val isNegative = amount < 0L
        val digits = if (isNegative) (-amount).toString() else amount.toString()
        val formattedDigits = buildString {
            val len = digits.length
            for (i in 0 until len) {
                if (i > 0 && (len - i) % 3 == 0) {
                    append('.')
                }
                append(digits[i])
            }
        }
        return if (isNegative) "-$formattedDigits" else formattedDigits
    }

    /**
     * Chuyển chuỗi người dùng nhập (có thể chứa dấu chấm, phẩy hoặc khoảng trắng) thành Long.
     * Trả về null nếu không phải số nguyên hợp lệ.
     */
    fun parseAmountInput(raw: String): Long? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null
        val cleaned = trimmed.replace(".", "").replace(",", "").replace(" ", "")
        if (cleaned.isEmpty() || !cleaned.all { it.isDigit() }) return null
        return cleaned.toLongOrNull()
    }

    /**
     * Chuyển epoch day sang chuỗi dd/MM/yyyy.
     */
    fun formatDate(epochDay: Long): String = LocalDate.ofEpochDay(epochDay).format(DATE_FORMATTER)

    /**
     * Chuyển UTC millis (từ Material 3 DatePicker) sang epoch day mà không bị lệch múi giờ.
     */
    fun utcMillisToEpochDay(utcMillis: Long): Long =
        Instant.ofEpochMilli(utcMillis).atZone(ZoneOffset.UTC).toLocalDate().toEpochDay()

    /**
     * Chuyển epoch day sang UTC millis (00:00 UTC) để truyền vào Material 3 DatePicker.
     */
    fun epochDayToUtcMillis(epochDay: Long): Long =
        LocalDate.ofEpochDay(epochDay).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

    /**
     * Ngày hôm nay theo múi giờ máy, dạng epoch day.
     */
    fun todayEpochDay(): Long = LocalDate.now().toEpochDay()
}
