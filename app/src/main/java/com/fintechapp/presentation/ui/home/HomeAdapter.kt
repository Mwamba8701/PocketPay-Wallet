package com.fintechapp.presentation.ui.home

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.fintechapp.databinding.ItemHomeHeaderBinding
import com.fintechapp.databinding.ItemTransactionBinding
import com.fintechapp.domain.model.Account
import com.fintechapp.domain.model.Transaction
import com.fintechapp.domain.model.TransactionType
import com.fintechapp.domain.model.UiState
import com.fintechapp.util.DateFormatter
import com.fintechapp.util.maskAccount
import com.fintechapp.util.toDisplay
import java.math.BigDecimal

class HomeAdapter(
    private val onSendClick: () -> Unit,
    private val onMpesaClick: () -> Unit,
    private val onSeeAllClick: () -> Unit,
    private val onRefreshClick: () -> Unit,
    private val onToggleBalanceClick: () -> Unit
) : ListAdapter<HomeAdapter.HomeItem, RecyclerView.ViewHolder>(DiffCallback) {

    sealed class HomeItem {
        data class Header(
            val account: Account?,
            val balanceState: UiState<BigDecimal>,
            val balanceVisible: Boolean
        ) : HomeItem()
        data class TransactionItem(val transaction: Transaction) : HomeItem()
    }

    override fun getItemViewType(position: Int): Int {
        return when (getItem(position)) {
            is HomeItem.Header -> VIEW_TYPE_HEADER
            is HomeItem.TransactionItem -> VIEW_TYPE_TRANSACTION
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            VIEW_TYPE_HEADER -> HeaderViewHolder(
                ItemHomeHeaderBinding.inflate(inflater, parent, false)
            )
            VIEW_TYPE_TRANSACTION -> TransactionViewHolder(
                ItemTransactionBinding.inflate(inflater, parent, false)
            )
            else -> throw IllegalArgumentException("Invalid view type")
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = getItem(position)) {
            is HomeItem.Header -> (holder as HeaderViewHolder).bind(item)
            is HomeItem.TransactionItem -> (holder as TransactionViewHolder).bind(item.transaction)
        }
    }

    inner class HeaderViewHolder(private val binding: ItemHomeHeaderBinding) :
        RecyclerView.ViewHolder(binding.root) {

        init {
            binding.btnSend.setOnClickListener { onSendClick() }
            binding.btnMpesa.setOnClickListener { onMpesaClick() }
            binding.btnSeeAll.setOnClickListener { onSeeAllClick() }
            binding.btnRefresh.setOnClickListener { onRefreshClick() }
            binding.btnToggleBalance.setOnClickListener { onToggleBalanceClick() }
        }

        fun bind(header: HomeItem.Header) {
            binding.ownerName.text = header.account?.ownerName ?: "Loading..."
            binding.accountNumber.text = header.account?.accountNumber?.maskAccount() ?: "****"

            when (val state = header.balanceState) {
                is UiState.Loading -> {
                    binding.balanceProgress.isVisible = true
                    binding.balanceText.isVisible = false
                }
                is UiState.Success -> {
                    binding.balanceProgress.isVisible = false
                    binding.balanceText.isVisible = true
                    binding.balanceText.text = if (header.balanceVisible) {
                        state.data.toDisplay()
                    } else {
                        "KES ****.**"
                    }
                }
                is UiState.Error -> {
                    binding.balanceProgress.isVisible = false
                    binding.balanceText.isVisible = true
                    binding.balanceText.text = "Unavailable"
                }
                else -> {}
            }

            binding.btnToggleBalance.setImageResource(
                if (header.balanceVisible) com.fintechapp.R.drawable.ic_visibility_off
                else com.fintechapp.R.drawable.ic_visibility
            )
        }
    }

    inner class TransactionViewHolder(private val binding: ItemTransactionBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(transaction: Transaction) {
            val isCredit = transaction.type == TransactionType.RECEIVE ||
                           transaction.type == TransactionType.DEPOSIT

            binding.transactionDescription.text = transaction.description
            binding.transactionTime.text = DateFormatter.formatRelative(transaction.timestamp)
            binding.transactionAmount.text = "${if (isCredit) "+" else "-"} ${transaction.amount.toDisplay()}"
            binding.transactionStatus.text = transaction.status.name.lowercase().replaceFirstChar { it.uppercase() }

            val colorRes = if (isCredit) com.fintechapp.R.color.primary else com.fintechapp.R.color.error
            binding.transactionAmount.setTextColor(binding.root.context.getColor(colorRes))

            binding.transactionIcon.setImageResource(
                if (isCredit) com.fintechapp.R.drawable.ic_arrow_downward
                else com.fintechapp.R.drawable.ic_arrow_upward
            )
            
            val containerColor = if (isCredit) 0x221B5E20 else 0x224CAF50 // Simplified
            binding.iconContainer.setCardBackgroundColor(containerColor.toInt())
        }
    }

    companion object {
        private const val VIEW_TYPE_HEADER = 0
        private const val VIEW_TYPE_TRANSACTION = 1

        private val DiffCallback = object : DiffUtil.ItemCallback<HomeItem>() {
            override fun areItemsTheSame(oldItem: HomeItem, newItem: HomeItem): Boolean {
                return when {
                    oldItem is HomeItem.Header && newItem is HomeItem.Header -> true
                    oldItem is HomeItem.TransactionItem && newItem is HomeItem.TransactionItem ->
                        oldItem.transaction.id == newItem.transaction.id
                    else -> false
                }
            }

            override fun areContentsTheSame(oldItem: HomeItem, newItem: HomeItem): Boolean {
                return oldItem == newItem
            }
        }
    }
}
