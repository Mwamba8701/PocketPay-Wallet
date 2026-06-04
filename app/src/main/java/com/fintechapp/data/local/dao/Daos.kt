package com.fintechapp.data.local.dao

import androidx.room.*
import com.fintechapp.data.local.entity.AccountEntity
import com.fintechapp.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

// ─── Account DAO ──────────────────────────────────────────────────────────────
@Dao
interface AccountDao {

    @Query("SELECT * FROM accounts WHERE id = :accountId")
    fun observeAccount(accountId: String): Flow<AccountEntity?>
    //  ^ Flow means the UI auto-updates whenever the DB row changes

    @Query("SELECT * FROM accounts WHERE isActive = 1")
    fun observeAllAccounts(): Flow<List<AccountEntity>>

    @Query("SELECT balanceRaw FROM accounts WHERE id = :accountId")
    suspend fun getBalance(accountId: String): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAccount(account: AccountEntity)

    @Query("UPDATE accounts SET balanceRaw = :balance WHERE id = :accountId")
    suspend fun updateBalance(accountId: String, balance: String)

    @Query("DELETE FROM accounts WHERE id = :accountId")
    suspend fun deleteAccount(accountId: String)
}

// ─── Transaction DAO ──────────────────────────────────────────────────────────
@Dao
interface TransactionDao {

    // All transactions for an account, newest first — returns a Flow
    @Query("""
        SELECT * FROM transactions 
        WHERE fromAccountId = :accountId OR toAccountId = :accountId
        ORDER BY timestamp DESC
    """)
    fun observeTransactions(accountId: String): Flow<List<TransactionEntity>>

    // Paginated — for large transaction lists
    @Query("""
        SELECT * FROM transactions
        WHERE fromAccountId = :accountId OR toAccountId = :accountId
        ORDER BY timestamp DESC
        LIMIT :limit OFFSET :offset
    """)
    suspend fun getTransactionsPaged(accountId: String, limit: Int, offset: Int): List<TransactionEntity>

    // Check if a transaction already exists (idempotency check)
    @Query("SELECT COUNT(*) FROM transactions WHERE reference = :reference")
    suspend fun countByReference(reference: String): Int

    // Spending total for a date range — BigDecimal stored as String, we sum in Kotlin
    @Query("""
        SELECT * FROM transactions
        WHERE fromAccountId = :accountId
        AND type IN ('SEND','MPESA_PAYBILL','MPESA_TILL','WITHDRAW')
        AND timestamp BETWEEN :from AND :to
    """)
    suspend fun getOutgoingTransactions(accountId: String, from: Long, to: Long): List<TransactionEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)  // IGNORE prevents duplicates
    suspend fun insertTransaction(tx: TransactionEntity): Long

    @Query("UPDATE transactions SET status = :status WHERE id = :txId")
    suspend fun updateStatus(txId: String, status: String)

    @Query("DELETE FROM transactions WHERE timestamp < :before")
    suspend fun deleteOldTransactions(before: Long)
}
