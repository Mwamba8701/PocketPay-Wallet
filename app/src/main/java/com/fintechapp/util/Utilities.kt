package com.fintechapp.util

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

// ─── Result Wrapper ───────────────────────────────────────────────────────────
// Simpler than Kotlin's built-in Result — easier to pattern match in when()
sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val message: String, val code: Int? = null) : Result<Nothing>()

    val isSuccess get() = this is Success
    val isError get() = this is Error

    fun getOrNull(): T? = (this as? Success)?.data
    fun errorOrNull(): String? = (this as? Error)?.message

    inline fun onSuccess(block: (T) -> Unit): Result<T> {
        if (this is Success) block(data)
        return this
    }

    inline fun onError(block: (String) -> Unit): Result<T> {
        if (this is Error) block(message)
        return this
    }
}

// ─── Money Formatter ─────────────────────────────────────────────────────────
object MoneyFormatter {

    // Format: KES 1,234.56
    fun format(amount: BigDecimal, currency: String = "KES"): String {
        val formatter = NumberFormat.getNumberInstance(Locale.US).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }
        return "$currency ${formatter.format(amount)}"
    }

    // Compact: KES 1.2K, KES 3.5M
    fun formatCompact(amount: BigDecimal, currency: String = "KES"): String {
        return when {
            amount >= BigDecimal("1000000") ->
                "$currency ${(amount.divide(BigDecimal("1000000"), 1, RoundingMode.HALF_UP))}M"
            amount >= BigDecimal("1000") ->
                "$currency ${(amount.divide(BigDecimal("1000"), 1, RoundingMode.HALF_UP))}K"
            else -> format(amount, currency)
        }
    }

    // Parse user input safely: "1,234.56" or "1234.56" → BigDecimal
    fun parse(input: String): BigDecimal? = runCatching {
        BigDecimal(input.replace(",", "").trim())
    }.getOrNull()
}

// ─── Date Formatters ─────────────────────────────────────────────────────────
object DateFormatter {
    private val zone = ZoneId.of("Africa/Nairobi")  // EAT

    fun formatFull(instant: Instant): String = instant
        .atZone(zone)
        .format(DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm"))

    fun formatDate(instant: Instant): String = instant
        .atZone(zone)
        .format(DateTimeFormatter.ofPattern("dd MMM yyyy"))

    fun formatTime(instant: Instant): String = instant
        .atZone(zone)
        .format(DateTimeFormatter.ofPattern("HH:mm"))

    // "Today", "Yesterday", or date
    fun formatRelative(instant: Instant): String {
        val today = java.time.LocalDate.now(zone)
        val date = instant.atZone(zone).toLocalDate()
        return when {
            date == today -> "Today"
            date == today.minusDays(1) -> "Yesterday"
            else -> formatDate(instant)
        }
    }
}

// ─── Kotlin Extensions ───────────────────────────────────────────────────────
// Extension on String — safe phone number validation
fun String.isValidKenyanPhone(): Boolean {
    val digits = filter { it.isDigit() }
    return when {
        digits.startsWith("254") && digits.length == 12 -> true
        digits.startsWith("0") && digits.length == 10 -> true
        digits.startsWith("7") && digits.length == 9 -> true
        else -> false
    }
}

// Extension on String — mask account number for display
fun String.maskAccount(): String {
    if (length < 4) return "****"
    return "*".repeat(length - 4) + takeLast(4)
}

// Extension on BigDecimal — formatted display
fun BigDecimal.toDisplay(currency: String = "KES") = MoneyFormatter.format(this, currency)
