package com.fintechapp.domain.usecase

import com.fintechapp.data.repository.AccountRepository
import com.fintechapp.data.repository.MpesaRepository
import com.fintechapp.data.repository.TransactionRepository
import com.fintechapp.domain.model.*
import com.fintechapp.util.Result
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal
import javax.inject.Inject

/**
 * Use Cases = the app's business rules.
 * They sit between ViewModel and Repository.
 * Each class does EXACTLY ONE thing — easy to test, easy to reuse.
 */

// ─── Get Balance ──────────────────────────────────────────────────────────────
class GetBalanceUseCase @Inject constructor(
    private val accountRepository: AccountRepository
) {
    suspend operator fun invoke(accountId: String): Result<BigDecimal> =
        accountRepository.getBalance(accountId)
}

// ─── Get Transactions ─────────────────────────────────────────────────────────
class GetTransactionsUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository
) {
    operator fun invoke(accountId: String): Flow<List<Transaction>> =
        transactionRepository.observeTransactions(accountId)
}

// ─── Transfer Funds ───────────────────────────────────────────────────────────
class TransferFundsUseCase @Inject constructor(
    private val accountRepository: AccountRepository,
    private val transactionRepository: TransactionRepository
) {
    suspend operator fun invoke(request: TransferRequest): Result<Transaction> {
        // Business rule: fetch current balance and validate before calling API
        val balanceResult = accountRepository.getBalance(request.fromAccountId)

        if (balanceResult is Result.Error) {
            return Result.Error("Could not verify balance: ${balanceResult.message}")
        }

        val balance = (balanceResult as Result.Success).data

        // Business rule: sufficient funds check (domain logic, not in ViewModel)
        if (balance < request.amount) {
            return Result.Error("Insufficient funds. Available: KES $balance")
        }

        // Business rule: minimum transfer amount
        if (request.amount < BigDecimal("10.00")) {
            return Result.Error("Minimum transfer is KES 10.00")
        }

        // Business rule: maximum single transfer
        if (request.amount > BigDecimal("999999.00")) {
            return Result.Error("Maximum single transfer is KES 999,999")
        }

        return transactionRepository.transfer(request)
    }
}

// ─── M-Pesa Pay ───────────────────────────────────────────────────────────────
class MpesaPayUseCase @Inject constructor(
    private val mpesaRepository: MpesaRepository
) {
    /**
     * Initiates an STK Push and returns a checkoutRequestId.
     * The caller should poll queryStatus() every 5s to check completion.
     */
    suspend fun initiate(
        phoneNumber: String,
        amount: Int,
        reference: String
    ): Result<String> {
        // Normalize phone: 07XXXXXXXX → 2547XXXXXXXX
        val normalized = normalizePhone(phoneNumber)
            ?: return Result.Error("Invalid phone number format")

        if (amount < 1) return Result.Error("Amount must be at least KES 1")
        if (amount > 150000) return Result.Error("M-Pesa limit is KES 150,000")

        return mpesaRepository.stkPush(
            phoneNumber = normalized,
            amount = amount,
            accountReference = reference,
            description = "Wallet top-up"
        )
    }

    suspend fun queryStatus(checkoutRequestId: String): Result<Boolean> =
        mpesaRepository.queryPaymentStatus(checkoutRequestId)

    private fun normalizePhone(phone: String): String? {
        val digits = phone.filter { it.isDigit() }
        return when {
            digits.startsWith("254") && digits.length == 12 -> digits
            digits.startsWith("0") && digits.length == 10 -> "254${digits.drop(1)}"
            digits.startsWith("7") && digits.length == 9 -> "254$digits"
            else -> null
        }
    }
}

// ─── Observe Account ─────────────────────────────────────────────────────────
class ObserveAccountUseCase @Inject constructor(
    private val accountRepository: AccountRepository
) {
    operator fun invoke(accountId: String): Flow<Account?> =
        accountRepository.observeAccount(accountId)
}
