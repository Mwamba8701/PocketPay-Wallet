package com.fintechapp.data.repository

import com.fintechapp.data.local.dao.AccountDao
import com.fintechapp.data.local.dao.TransactionDao
import com.fintechapp.data.local.entity.AccountEntity
import com.fintechapp.data.local.entity.TransactionEntity
import com.fintechapp.data.remote.api.BankingApi
import com.fintechapp.data.remote.api.MpesaApi
import com.fintechapp.data.remote.dto.StkPushRequest
import com.fintechapp.domain.model.*
import com.fintechapp.util.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.math.BigDecimal
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Base64
import javax.inject.Inject
import javax.inject.Singleton

// ─── Account Repository ───────────────────────────────────────────────────────
@Singleton
class AccountRepository @Inject constructor(
    private val accountDao: AccountDao,
    private val bankingApi: BankingApi
) {
    // Observe local DB — UI gets updates automatically via Flow
    fun observeAccount(accountId: String): Flow<Account?> =
        accountDao.observeAccount(accountId).map { it?.toDomain() }

    // Sync from API, save locally — "offline first" pattern
    suspend fun syncAccount(accountId: String): Result<Account> = runCatching {
        val remote = bankingApi.getAccount(accountId)
        val entity = AccountEntity(
            id = remote.id,
            ownerName = remote.ownerName,
            accountNumber = remote.accountNumber,
            balanceRaw = remote.balance,
            currency = remote.currency,
            isActive = remote.isActive
        )
        accountDao.upsertAccount(entity)
        entity.toDomain()
    }.fold(
        onSuccess = { Result.Success(it) },
        onFailure = { Result.Error(it.message ?: "Sync failed") }
    )

    suspend fun getBalance(accountId: String): Result<BigDecimal> = runCatching {
        // Try fresh from API first, fall back to local cache
        val remote = bankingApi.getBalance(accountId)
        accountDao.updateBalance(accountId, remote.balance)
        BigDecimal(remote.balance)
    }.fold(
        onSuccess = { Result.Success(it) },
        onFailure = {
            // Network failed — serve cached balance
            val cached = accountDao.getBalance(accountId)
            if (cached != null) Result.Success(BigDecimal(cached))
            else Result.Error("No balance available")
        }
    )
}

// ─── Transaction Repository ───────────────────────────────────────────────────
@Singleton
class TransactionRepository @Inject constructor(
    private val transactionDao: TransactionDao,
    private val bankingApi: BankingApi
) {
    // Live-updating transaction list from local DB
    fun observeTransactions(accountId: String): Flow<List<Transaction>> =
        transactionDao.observeTransactions(accountId).map { list ->
            list.map { it.toDomain() }
        }

    suspend fun transfer(request: TransferRequest): Result<Transaction> = runCatching {
        // 1. Check idempotency — don't double-send
        val exists = transactionDao.countByReference(request.idempotencyKey)
        if (exists > 0) return Result.Error("Duplicate transaction detected")

        // 2. Call API with idempotency key in header
        val response = bankingApi.transfer(
            idempotencyKey = request.idempotencyKey,
            request = com.fintechapp.data.remote.dto.TransferRequest(
                fromAccountId = request.fromAccountId,
                toAccountId = request.toAccountId,
                amount = request.amount.toPlainString(),
                description = request.description,
                pin = ""  // Supplied by security layer before calling repo
            )
        )

        // 3. Persist locally immediately so UI reflects change offline
        val tx = Transaction(
            id = response.transactionId,
            fromAccountId = request.fromAccountId,
            toAccountId = request.toAccountId,
            amount = request.amount,
            currency = "KES",
            type = TransactionType.SEND,
            status = TransactionStatus.valueOf(response.status),
            reference = response.reference,
            description = request.description,
            timestamp = java.time.Instant.ofEpochMilli(response.timestamp),
            fee = BigDecimal(response.fee)
        )
        transactionDao.insertTransaction(TransactionEntity.fromDomain(tx))
        tx
    }.fold(
        onSuccess = { Result.Success(it) },
        onFailure = { Result.Error(it.message ?: "Transfer failed") }
    )
}

// ─── M-Pesa Repository ────────────────────────────────────────────────────────
@Singleton
class MpesaRepository @Inject constructor(
    private val mpesaApi: MpesaApi,
    private val transactionDao: TransactionDao
) {
    private var cachedToken: String? = null
    private var tokenExpiry: Long = 0L

    // Get fresh token (cached for ~50 mins, M-Pesa tokens last 1hr)
    private suspend fun getToken(): String {
        if (cachedToken != null && System.currentTimeMillis() < tokenExpiry) {
            return cachedToken!!
        }
        val response = mpesaApi.getAccessToken()
        cachedToken = response.accessToken
        tokenExpiry = System.currentTimeMillis() + (50 * 60 * 1000)  // 50 minutes
        return response.accessToken
    }

    suspend fun stkPush(
        phoneNumber: String,
        amount: Int,
        accountReference: String,
        description: String
    ): Result<String> = runCatching {
        val token = getToken()
        val shortCode = "174379"   // From BuildConfig in production
        val passKey = "bfb279f9aa9bdbcf158e97dd71a467cd2e0c893059b10f78e6b72ada1ed2c919"
        val timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
        val password = Base64.getEncoder().encodeToString("$shortCode$passKey$timestamp".toByteArray())

        val response = mpesaApi.stkPush(
            authorization = "Bearer $token",
            request = StkPushRequest(
                businessShortCode = shortCode,
                password = password,
                timestamp = timestamp,
                amount = amount,
                partyA = phoneNumber,
                partyB = shortCode,
                phoneNumber = phoneNumber,
                callBackURL = "https://yourbackend.com/mpesa/callback",
                accountReference = accountReference,
                transactionDesc = description
            )
        )

        if (!response.isSuccess) throw Exception(response.responseDescription)
        response.checkoutRequestId  // Poll this to check completion
    }.fold(
        onSuccess = { Result.Success(it) },
        onFailure = { Result.Error(it.message ?: "M-Pesa request failed") }
    )

    // Poll until completed or failed (call every 5 seconds)
    suspend fun queryPaymentStatus(checkoutRequestId: String): Result<Boolean> = runCatching {
        val token = getToken()
        val shortCode = "174379"
        val passKey = "bfb279f9aa9bdbcf158e97dd71a467cd2e0c893059b10f78e6b72ada1ed2c919"
        val timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
        val password = Base64.getEncoder().encodeToString("$shortCode$passKey$timestamp".toByteArray())

        val response = mpesaApi.queryStkStatus(
            authorization = "Bearer $token",
            request = com.fintechapp.data.remote.dto.StkQueryRequest(
                businessShortCode = shortCode,
                password = password,
                timestamp = timestamp,
                checkoutRequestId = checkoutRequestId
            )
        )
        response.isCompleted
    }.fold(
        onSuccess = { Result.Success(it) },
        onFailure = { Result.Error(it.message ?: "Status check failed") }
    )
}
