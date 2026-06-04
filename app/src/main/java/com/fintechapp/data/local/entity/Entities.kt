package com.fintechapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.fintechapp.domain.model.Account
import com.fintechapp.domain.model.Transaction
import com.fintechapp.domain.model.TransactionStatus
import com.fintechapp.domain.model.TransactionType
import java.math.BigDecimal
import java.time.Instant

// ─── Account Entity ───────────────────────────────────────────────────────────
@Entity(tableName = "accounts")
@TypeConverters(BigDecimalConverter::class)
data class AccountEntity(
    @PrimaryKey val id: String,
    val ownerName: String,
    val accountNumber: String,
    val balanceRaw: String,         // Store as String to preserve precision
    val currency: String,
    val isActive: Boolean,
    val lastSyncedAt: Long = System.currentTimeMillis()
) {
    // Map to domain model — data layer knows nothing about UI
    fun toDomain(): Account = Account(
        id = id,
        ownerName = ownerName,
        accountNumber = accountNumber,
        balance = BigDecimal(balanceRaw),
        currency = currency,
        isActive = isActive
    )

    companion object {
        fun fromDomain(account: Account) = AccountEntity(
            id = account.id,
            ownerName = account.ownerName,
            accountNumber = account.accountNumber,
            balanceRaw = account.balance.toPlainString(),
            currency = account.currency,
            isActive = account.isActive
        )
    }
}

// ─── Transaction Entity ───────────────────────────────────────────────────────
@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey val id: String,
    val fromAccountId: String,
    val toAccountId: String,
    val amountRaw: String,
    val feeRaw: String,
    val currency: String,
    val type: String,               // Stored as string, mapped to enum
    val status: String,
    val reference: String,
    val description: String,
    val timestamp: Long             // Epoch millis
) {
    fun toDomain(): Transaction = Transaction(
        id = id,
        fromAccountId = fromAccountId,
        toAccountId = toAccountId,
        amount = BigDecimal(amountRaw),
        fee = BigDecimal(feeRaw),
        currency = currency,
        type = TransactionType.valueOf(type),
        status = TransactionStatus.valueOf(status),
        reference = reference,
        description = description,
        timestamp = Instant.ofEpochMilli(timestamp)
    )

    companion object {
        fun fromDomain(tx: Transaction) = TransactionEntity(
            id = tx.id,
            fromAccountId = tx.fromAccountId,
            toAccountId = tx.toAccountId,
            amountRaw = tx.amount.toPlainString(),
            feeRaw = tx.fee.toPlainString(),
            currency = tx.currency,
            type = tx.type.name,
            status = tx.status.name,
            reference = tx.reference,
            description = tx.description,
            timestamp = tx.timestamp.toEpochMilli()
        )
    }
}

// ─── Type Converters ──────────────────────────────────────────────────────────
class BigDecimalConverter {
    @TypeConverter fun fromBigDecimal(value: BigDecimal?): String? = value?.toPlainString()
    @TypeConverter fun toBigDecimal(value: String?): BigDecimal? = value?.let { BigDecimal(it) }
}
