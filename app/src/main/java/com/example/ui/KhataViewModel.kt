package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.CustomerWithTransactions
import com.example.data.repository.KhataRepository
import com.example.data.util.KhataBackupManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class FilterType {
    ALL,
    DUE_ONLY,
    SETTLED_ONLY
}

data class KhataUiState(
    val customers: List<CustomerWithTransactions> = emptyList(),
    val filteredCustomers: List<CustomerWithTransactions> = emptyList(),
    val selectedCustomerId: Long? = null,
    val selectedCustomer: CustomerWithTransactions? = null,
    val searchQuery: String = "",
    val filterType: FilterType = FilterType.ALL,
    val totalDue: Double = 0.0,
    val totalReceived: Double = 0.0,
    val totalCustomers: Int = 0,
    val toastMessage: String? = null
)

class KhataViewModel(
    private val repository: KhataRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _filterType = MutableStateFlow(FilterType.ALL)
    private val _selectedCustomerId = MutableStateFlow<Long?>(null)
    private val _toastMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<KhataUiState> = combine(
        repository.allCustomers,
        _searchQuery,
        _filterType,
        _selectedCustomerId,
        _toastMessage
    ) { customers, query, filter, selectedId, toast ->

        val filtered = customers.filter { item ->
            val matchesQuery = query.isBlank() ||
                item.customer.name.contains(query, ignoreCase = true) ||
                item.customer.phone.contains(query, ignoreCase = true)

            val matchesFilter = when (filter) {
                FilterType.ALL -> true
                FilterType.DUE_ONLY -> item.isDue
                FilterType.SETTLED_ONLY -> !item.isDue
            }

            matchesQuery && matchesFilter
        }

        val effectiveSelectedId = when {
            selectedId != null && customers.any { it.customer.id == selectedId } -> selectedId
            customers.isNotEmpty() -> customers.first().customer.id
            else -> null
        }

        val selectedCustomer = customers.find { it.customer.id == effectiveSelectedId }

        val totalDue = customers.fold(0.0) { acc, c ->
            if (c.netBalance > 0.0) acc + c.netBalance else acc
        }

        val totalReceived = customers.fold(0.0) { acc, c ->
            acc + c.totalPaid
        }

        KhataUiState(
            customers = customers,
            filteredCustomers = filtered,
            selectedCustomerId = effectiveSelectedId,
            selectedCustomer = selectedCustomer,
            searchQuery = query,
            filterType = filter,
            totalDue = totalDue,
            totalReceived = totalReceived,
            totalCustomers = customers.size,
            toastMessage = toast
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = KhataUiState()
    )

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun onFilterChanged(filter: FilterType) {
        _filterType.value = filter
    }

    fun selectCustomer(customerId: Long?) {
        _selectedCustomerId.value = customerId
    }

    fun addCustomer(
        name: String,
        phone: String,
        address: String,
        openingDue: Double
    ) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val newId = repository.addCustomer(name, phone, address, openingDue)
            _selectedCustomerId.value = newId
            _toastMessage.value = "কাস্টমার সফলভাবে সংরক্ষণ করা হয়েছে"
        }
    }

    fun deleteCustomer(customerId: Long) {
        viewModelScope.launch {
            repository.deleteCustomer(customerId)
            _toastMessage.value = "কাস্টমার মুছে ফেলা হয়েছে"
        }
    }

    fun addTransaction(
        customerId: Long,
        type: String,
        amount: Double,
        note: String,
        date: String
    ) {
        if (amount <= 0.0) return
        viewModelScope.launch {
            repository.addTransaction(customerId, type, amount, note, date)
            _toastMessage.value = if (type == "due") "বাকি এন্ট্রি যুক্ত হয়েছে" else "জমা এন্ট্রি যুক্ত হয়েছে"
        }
    }

    fun deleteTransaction(transactionId: Long) {
        viewModelScope.launch {
            repository.deleteTransaction(transactionId)
            _toastMessage.value = "লেনদেন মুছে ফেলা হয়েছে"
        }
    }

    fun exportBackupJson(): String {
        return KhataBackupManager.exportToJson(uiState.value.customers)
    }

    fun importBackupJson(
        jsonString: String,
        onComplete: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val parsed = KhataBackupManager.parseFromJson(jsonString)
                if (parsed.isEmpty()) {
                    onComplete(false, "ফাইলটিতে কোনো কাস্টমার পাওয়া যায়নি")
                    return@launch
                }
                repository.restoreData(parsed)
                _toastMessage.value = "${parsed.size} জন কাস্টমার সফলভাবে রিস্টোর হয়েছে"
                onComplete(true, "ব্যাকআপ রিস্টোর সফল হয়েছে!")
            } catch (e: Exception) {
                onComplete(false, "ভুল ফরম্যাট বা ফাইল পড়তে সমস্যা: ${e.localizedMessage}")
            }
        }
    }

    fun dismissToast() {
        _toastMessage.value = null
    }

    companion object {
        fun provideFactory(repository: KhataRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return KhataViewModel(repository) as T
                }
            }
    }
}
