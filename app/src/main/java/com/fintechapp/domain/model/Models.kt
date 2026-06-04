package com.fintechapp.domain.model

import java.math.BigDecimal
import java.time.Instant

// ─── Account ─────────────────────────────────────────────────────────────────
// Pure domain model — no Room annotations here (those live in entity/)
data class Account(
    val id: String,
    val ownerName: String,
    val accountNumber: String,
    val balance: BigDecimal,        // BigDecimal — NEVER Double for money
    val currency: String = "KES",
    val isActive: Boolean = true
) {
    // Domain logic lives in the model
    fun canTransfer(amount: BigDecimal): Boolean =
        isActive && balance >= amount && amount > BigDecimal.ZERO

    fun formattedBalance(): String =
        "$currency ${balance.setScale(2)}"
}

// ─── Transaction ──────────────────────────────────────────────────────────────
data class Transaction(
    val id: String,
    val fromAccountId: String,
    val toAccountId: String,
    val amount: BigDecimal,
    val currency: String = "KES",
    val type: TransactionType,
    val status: TransactionStatus,
    val reference: String,          // Idempotency key / M-Pesa ref
    val description: String,
    val timestamp: Instant,
    val fee: BigDecimal = BigDecimal.ZERO
) {
    val totalDeducted: BigDecimal get() = amount + fee
}

enum class TransactionType {
    SEND, RECEIVE, MPESA_PAYBILL, MPESA_TILL, AIRTIME, WITHDRAW, DEPOSIT
}

enum class TransactionStatus {
    PENDING, COMPLETED, FAILED, REVERSED
}

// ─── Transfer Request ─────────────────────────────────────────────────────────
data class TransferRequest(
    val fromAccountId: String,
    val toAccountId: String,
    val amount: BigDecimal,
    val description: String,
    val idempotencyKey: String = java.util.UUID.randomUUID().toString()
)

// ─── UI State wrapper — every screen uses this ────────────────────────────────
sealed class UiState<out T> {
    object Idle : UiState<Nothing>()
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String, val code: Int? = null) : UiState<Nothing>()
}
