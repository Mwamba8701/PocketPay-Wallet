package com.fintechapp.presentation.ui.home

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.fintechapp.R
import com.fintechapp.databinding.FragmentHomeBinding
import com.fintechapp.presentation.ui.HomeViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

@AndroidEntryPoint
class HomeFragment : Fragment(R.layout.fragment_home) {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModels()
    private lateinit var adapter: HomeAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentHomeBinding.bind(view)

        setupRecyclerView()
        setupObservers()

        binding.swipeRefresh.setOnRefreshListener {
            viewModel.loadData()
        }
    }

    private fun setupRecyclerView() {
        adapter = HomeAdapter(
            onSendClick = { findNavController().navigate(R.id.transfer_fragment) },
            onMpesaClick = { findNavController().navigate(R.id.mpesa_fragment) },
            onSeeAllClick = { findNavController().navigate(R.id.transactions_fragment) },
            onRefreshClick = { viewModel.loadData() },
            onToggleBalanceClick = { viewModel.toggleBalanceVisibility() }
        )
        binding.recyclerView.adapter = adapter
    }

    private fun setupObservers() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                combine(
                    viewModel.account,
                    viewModel.balanceState,
                    viewModel.balanceVisible,
                    viewModel.recentTransactions
                ) { account, balanceState, balanceVisible, transactions ->
                    val items = mutableListOf<HomeAdapter.HomeItem>()
                    items.add(HomeAdapter.HomeItem.Header(account, balanceState, balanceVisible))
                    items.addAll(transactions.map { HomeAdapter.HomeItem.TransactionItem(it) })
                    items
                }.collect { items ->
                    adapter.submitList(items)
                    binding.swipeRefresh.isRefreshing = false
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
