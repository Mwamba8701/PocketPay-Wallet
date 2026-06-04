package com.fintechapp.data.remote.api

import com.fintechapp.data.remote.dto.*
import retrofit2.http.*

// ─── Core Banking API ─────────────────────────────────────────────────────────
interface BankingApi {

    @GET("accounts/{id}")
    suspend fun getAccount(@Path("id") accountId: String): AccountResponse

    @GET("accounts/{id}/balance")
    suspend fun getBalance(@Path("id") accountId: String): BalanceResponse

    @POST("transfers")
    suspend fun transfer(
        @Header("Idempotency-Key") idempotencyKey: String,  // Critical for fintech!
        @Body request: TransferRequest
    ): TransferResponse

    @GET("transactions")
    suspend fun getTransactions(
        @Query("accountId") accountId: String,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20
    ): TransactionsResponse

    @GET("transactions/{id}")
    suspend fun getTransaction(@Path("id") txId: String): TransactionResponse
}

// ─── M-Pesa Daraja API ────────────────────────────────────────────────────────
interface MpesaApi {

    // Step 1: Get OAuth token (expires every 1 hour)
    @GET("oauth/v1/generate?grant_type=client_credentials")
    suspend fun getAccessToken(): MpesaTokenResponse

    // Step 2: STK Push — triggers M-Pesa prompt on customer's phone
    @POST("mpesa/stkpush/v1/processrequest")
    suspend fun stkPush(
        @Header("Authorization") authorization: String,
        @Body request: StkPushRequest
    ): StkPushResponse

    // Step 3: Query if STK Push completed (poll after 10s)
    @POST("mpesa/stkpushquery/v1/query")
    suspend fun queryStkStatus(
        @Header("Authorization") authorization: String,
        @Body request: StkQueryRequest
    ): StkQueryResponse

    // B2C — send money to customer (for disbursements / refunds)
    @POST("mpesa/b2c/v1/paymentrequest")
    suspend fun b2cPayment(
        @Header("Authorization") authorization: String,
        @Body request: B2CRequest
    ): B2CResponse
}
