package com.fintechapp.data.remote.dto

import com.google.gson.annotations.SerializedName

// ─── Banking DTOs ─────────────────────────────────────────────────────────────

data class AccountResponse(
    val id: String,
    val ownerName: String,
    val accountNumber: String,
    val balance: String,        // API returns String to avoid float precision
    val currency: String,
    val isActive: Boolean
)

data class BalanceResponse(
    val accountId: String,
    val balance: String,
    val currency: String,
    val asOf: Long
)

data class TransferRequest(
    val fromAccountId: String,
    val toAccountId: String,
    val amount: String,         // Send as String — never float
    val currency: String = "KES",
    val description: String,
    val pin: String             // Encrypted PIN (never plain text over wire)
)

data class TransferResponse(
    val transactionId: String,
    val reference: String,
    val status: String,
    val fee: String,
    val timestamp: Long
)

data class TransactionsResponse(
    val transactions: List<TransactionResponse>,
    val totalPages: Int,
    val totalElements: Int
)

data class TransactionResponse(
    val id: String,
    val fromAccountId: String,
    val toAccountId: String,
    val amount: String,
    val fee: String,
    val currency: String,
    val type: String,
    val status: String,
    val reference: String,
    val description: String,
    val timestamp: Long
)

// ─── M-Pesa DTOs ──────────────────────────────────────────────────────────────

data class MpesaTokenResponse(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("expires_in") val expiresIn: String
)

data class StkPushRequest(
    @SerializedName("BusinessShortCode") val businessShortCode: String,
    @SerializedName("Password") val password: String,       // base64(shortcode+passkey+timestamp)
    @SerializedName("Timestamp") val timestamp: String,     // yyyyMMddHHmmss
    @SerializedName("TransactionType") val transactionType: String = "CustomerPayBillOnline",
    @SerializedName("Amount") val amount: Int,
    @SerializedName("PartyA") val partyA: String,           // Customer phone: 2547XXXXXXXX
    @SerializedName("PartyB") val partyB: String,           // Your shortcode
    @SerializedName("PhoneNumber") val phoneNumber: String,
    @SerializedName("CallBackURL") val callBackURL: String,
    @SerializedName("AccountReference") val accountReference: String,
    @SerializedName("TransactionDesc") val transactionDesc: String
)

data class StkPushResponse(
    @SerializedName("MerchantRequestID") val merchantRequestId: String,
    @SerializedName("CheckoutRequestID") val checkoutRequestId: String,
    @SerializedName("ResponseCode") val responseCode: String,
    @SerializedName("ResponseDescription") val responseDescription: String,
    @SerializedName("CustomerMessage") val customerMessage: String
) {
    val isSuccess: Boolean get() = responseCode == "0"
}

data class StkQueryRequest(
    @SerializedName("BusinessShortCode") val businessShortCode: String,
    @SerializedName("Password") val password: String,
    @SerializedName("Timestamp") val timestamp: String,
    @SerializedName("CheckoutRequestID") val checkoutRequestId: String
)

data class StkQueryResponse(
    @SerializedName("ResponseCode") val responseCode: String,
    @SerializedName("ResultCode") val resultCode: String,
    @SerializedName("ResultDesc") val resultDescription: String
) {
    val isCompleted: Boolean get() = resultCode == "0"
    val isCancelled: Boolean get() = resultCode == "1032"
}

data class B2CRequest(
    @SerializedName("InitiatorName") val initiatorName: String,
    @SerializedName("SecurityCredential") val securityCredential: String,
    @SerializedName("CommandID") val commandId: String = "BusinessPayment",
    @SerializedName("Amount") val amount: Int,
    @SerializedName("PartyA") val partyA: String,
    @SerializedName("PartyB") val partyB: String,
    @SerializedName("Remarks") val remarks: String,
    @SerializedName("QueueTimeOutURL") val queueTimeOutURL: String,
    @SerializedName("ResultURL") val resultURL: String
)

data class B2CResponse(
    @SerializedName("ConversationID") val conversationId: String,
    @SerializedName("OriginatorConversationID") val originatorConversationId: String,
    @SerializedName("ResponseCode") val responseCode: String,
    @SerializedName("ResponseDescription") val responseDescription: String
)
