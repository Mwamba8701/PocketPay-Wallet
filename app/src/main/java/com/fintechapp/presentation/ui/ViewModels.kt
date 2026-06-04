package com.fintechapp.presentation.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fintechapp.domain.model.*
import com.fintechapp.domain.usecase.*
import com.fintechapp.util.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.math.BigDecimal
import javax.inject.Inject

// ─── Home ViewModel ───────────────────────────────────────────────────────────
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val observeAccount: ObserveAccountUseCase,
    private val getBalance: GetBalanceUseCase,
    private val getTransactions: GetTransactionsUseCase
) : ViewModel() {

    // The account ID — in a real app this comes from your auth session
    private val accountId = "current_user_account_id"

    // UI state — sealed class covers all screen states
    private val _balanceState = MutableStateFlow<UiState<BigDecimal>>(UiState.Loading)
    val balanceState: StateFlow<UiState<BigDecimal>> = _balanceState.asStateFlow()

    private val _account = MutableStateFlow<Account?>(null)
    val account: StateFlow<Account?> = _account.asStateFlow()

    // Recent transactions — top 5 for home screen summary
    val recentTransactions: StateFlow<List<Transaction>> = getTransactions(accountId)
        .map { it.take(5) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Balance visibility toggle
    private val _balanceVisible = MutableStateFlow(true)
    val balanceVisible: StateFlow<Boolean> = _balanceVisible.asStateFlow()

    init {
        loadData()
        // Observe local DB changes — account updates push here automatically
        viewModelScope.launch {
            observeAccount(accountId).collect { _account.value = it }
        }
    }

    fun loadData() {
        viewModelScope.launch {
            _balanceState.value = UiState.Loading
            when (val result = getBalance(accountId)) {
                is Result.Success -> _balanceState.value = UiState.Success(result.data)
                is Result.Error -> _balanceState.value = UiState.Error(result.message)
            }
        }
    }

    fun toggleBalanceVisibility() {
        _balanceVisible.value = !_balanceVisible.value
    }
}

// ─── Transfer ViewModel ───────────────────────────────────────────────────────
@HiltViewModel
class TransferViewModel @Inject constructor(
    private val transferFunds: TransferFundsUseCase,
    private val mpesaPay: MpesaPayUseCase
) : ViewModel() {

    private val _transferState = MutableStateFlow<UiState<Transaction>>(UiState.Idle)
    val transferState: StateFlow<UiState<Transaction>> = _transferState.asStateFlow()

    // M-Pesa specific state
    private val _mpesaState = MutableStateFlow<MpesaState>(MpesaState.Idle)
    val mpesaState: StateFlow<MpesaState> = _mpesaState.asStateFlow()

    // Form input state
    private val _recipientAccount = MutableStateFlow("")
    val recipientAccount: StateFlow<String> = _recipientAccount.asStateFlow()

    private val _amount = MutableStateFlow("")
    val amount: StateFlow<String> = _amount.asStateFlow()

    // Derived: is the form valid?
    val isFormValid: StateFlow<Boolean> = combine(_recipientAccount, _amount) { acct, amt ->
        acct.length >= 10 && amt.toBigDecimalOrNull()?.let { it > BigDecimal.ZERO } == true
    }.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    fun onRecipientChanged(value: String) { _recipientAccount.value = value }
    fun onAmountChanged(value: String) { _amount.value = value }

    fun transfer(fromAccountId: String, description: String) {
        val amount = _amount.value.toBigDecimalOrNull()
            ?: run { _transferState.value = UiState.Error("Invalid amount"); return }

        viewModelScope.launch {
            _transferState.value = UiState.Loading
            val result = transferFunds(
                TransferRequest(
                    fromAccountId = fromAccountId,
                    toAccountId = _recipientAccount.value,
                    amount = amount,
                    description = description
                )
            )
            _transferState.value = when (result) {
                is Result.Success -> UiState.Success(result.data)
                is Result.Error -> UiState.Error(result.message)
            }
        }
    }

    fun initiateMpesa(phoneNumber: String, amount: Int) {
        viewModelScope.launch {
            _mpesaState.value = MpesaState.Initiating
            when (val result = mpesaPay.initiate(phoneNumber, amount, "WALLET_TOPUP")) {
                is Result.Success -> {
                    _mpesaState.value = MpesaState.AwaitingConfirmation(result.data)
                    pollMpesaStatus(result.data)
                }
                is Result.Error -> _mpesaState.value = MpesaState.Failed(result.message)
            }
        }
    }

    private fun pollMpesaStatus(checkoutRequestId: String) {
        viewModelScope.launch {
            repeat(12) {  // Poll for up to 60 seconds (12 × 5s)
                delay(5000)
                when (val result = mpesaPay.queryStatus(checkoutRequestId)) {
                    is Result.Success -> if (result.data) {
                        _mpesaState.value = MpesaState.Completed
                        return@launch
                    }
                    is Result.Error -> {
                        _mpesaState.value = MpesaState.Failed(result.message)
                        return@launch
                    }
                }
            }
            // Timed out
            if (_mpesaState.value is MpesaState.AwaitingConfirmation) {
                _mpesaState.value = MpesaState.Failed("Payment timed out. Check M-Pesa messages.")
            }
        }
    }

    fun resetTransferState() { _transferState.value = UiState.Idle }
    fun resetMpesaState() { _mpesaState.value = MpesaState.Idle }
}

// M-Pesa has multiple distinct states — sealed class models them clearly
sealed class MpesaState {
    object Idle : MpesaState()
    object Initiating : MpesaState()
    data class AwaitingConfirmation(val checkoutId: String) : MpesaState()
    object Completed : MpesaState()
    data class Failed(val reason: String) : MpesaState()
}

// ─── Transactions ViewModel ───────────────────────────────────────────────────
@HiltViewModel
class TransactionsViewModel @Inject constructor(
    private val getTransactions: GetTransactionsUseCase
) : ViewModel() {

    private val accountId = "current_user_account_id"

    // All transactions — observed from local DB
    val transactions: StateFlow<List<Transaction>> = getTransactions(accountId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filter state
    private val _filter = MutableStateFlow(TransactionFilter.ALL)
    val filter: StateFlow<TransactionFilter> = _filter.asStateFlow()

    // Filtered list derived from all transactions + filter
    val filteredTransactions: StateFlow<List<Transaction>> = combine(transactions, filter) { list, f ->
        when (f) {
            TransactionFilter.ALL -> list
            TransactionFilter.SENT -> list.filter { it.type == TransactionType.SEND }
            TransactionFilter.RECEIVED -> list.filter { it.type == TransactionType.RECEIVE }
            TransactionFilter.MPESA -> list.filter {
                it.type in listOf(TransactionType.MPESA_PAYBILL, TransactionType.MPESA_TILL)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setFilter(filter: TransactionFilter) { _filter.value = filter }
}

enum class TransactionFilter { ALL, SENT, RECEIVED, MPESA }
