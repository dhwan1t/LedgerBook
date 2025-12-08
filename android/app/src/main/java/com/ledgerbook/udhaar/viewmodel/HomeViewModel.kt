package com.ledgerbook.udhaar.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ledgerbook.udhaar.data.entity.Contact
import com.ledgerbook.udhaar.data.entity.ContactStatus
import com.ledgerbook.udhaar.data.entity.TransactionType
import com.ledgerbook.udhaar.data.repository.ContactRepository
import com.ledgerbook.udhaar.data.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeSummary(
    val youWillGive: Double = 0.0,  // Total BORROW (money given out)
    val youWillGet: Double = 0.0    // Total DEPOSIT (money to receive)
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val contactRepository: ContactRepository,
    private val transactionRepository: TransactionRepository
) : ViewModel() {
    
    val contacts: StateFlow<List<Contact>> = contactRepository
        .getAllContacts(ContactStatus.ACTIVE)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    
    private val _summary = MutableStateFlow(HomeSummary())
    val summary: StateFlow<HomeSummary> = _summary.asStateFlow()
    
    private val _selectedTab = MutableStateFlow(0) // 0 = Customers, 1 = Suppliers
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()
    
    init {
        loadSummary()
    }
    
    fun selectTab(index: Int) {
        _selectedTab.value = index
    }
    
    private fun loadSummary() {
        viewModelScope.launch {
            val totalBorrow = transactionRepository.getTotalByType(TransactionType.BORROW)
            val totalDeposit = transactionRepository.getTotalByType(TransactionType.DEPOSIT)
            
            _summary.value = HomeSummary(
                youWillGive = totalBorrow,
                youWillGet = totalDeposit
            )
        }
    }
    
    fun refreshData() {
        loadSummary()
    }
}
