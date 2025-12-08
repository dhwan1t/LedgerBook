package com.ledgerbook.udhaar.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ledgerbook.udhaar.data.entity.Contact
import com.ledgerbook.udhaar.data.entity.Transaction
import com.ledgerbook.udhaar.data.entity.TransactionType
import com.ledgerbook.udhaar.data.repository.ContactRepository
import com.ledgerbook.udhaar.data.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TransactionFormState(
    val contactId: Long = 0,
    val type: TransactionType = TransactionType.BORROW,
    val amount: String = "",
    val note: String = "",
    val photoUri: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class TransactionViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val contactRepository: ContactRepository
) : ViewModel() {
    
    private val _formState = MutableStateFlow(TransactionFormState())
    val formState: StateFlow<TransactionFormState> = _formState.asStateFlow()
    
    private val _saveSuccess = MutableStateFlow(false)
    val saveSuccess: StateFlow<Boolean> = _saveSuccess.asStateFlow()
    
    private val _currentContact = MutableStateFlow<Contact?>(null)
    val currentContact: StateFlow<Contact?> = _currentContact.asStateFlow()
    
    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())
    val transactions: StateFlow<List<Transaction>> = _transactions.asStateFlow()
    
    private val _balance = MutableStateFlow(0.0)
    val balance: StateFlow<Double> = _balance.asStateFlow()
    
    fun loadContact(contactId: Long) {
        _formState.value = _formState.value.copy(contactId = contactId)
        
        viewModelScope.launch {
            contactRepository.getContactById(contactId).collect { contact ->
                _currentContact.value = contact
            }
        }
        
        viewModelScope.launch {
            transactionRepository.getTransactionsByContact(contactId).collect { txns ->
                _transactions.value = txns
            }
        }
        
        viewModelScope.launch {
            val bal = transactionRepository.getContactBalance(contactId)
            _balance.value = bal
        }
    }
    
    fun updateType(type: TransactionType) {
        _formState.value = _formState.value.copy(type = type)
    }
    
    fun updateAmount(amount: String) {
        _formState.value = _formState.value.copy(amount = amount)
    }
    
    fun updateNote(note: String) {
        _formState.value = _formState.value.copy(note = note)
    }
    
    fun updatePhotoUri(uri: String?) {
        _formState.value = _formState.value.copy(photoUri = uri)
    }
    
    fun saveTransaction() {
        val state = _formState.value
        
        if (state.amount.isBlank()) {
            _formState.value = state.copy(error = "Amount is required")
            return
        }
        
        val amountValue = state.amount.toDoubleOrNull()
        if (amountValue == null || amountValue <= 0) {
            _formState.value = state.copy(error = "Invalid amount")
            return
        }
        
        _formState.value = state.copy(isLoading = true, error = null)
        
        viewModelScope.launch {
            try {
                val transaction = Transaction(
                    contactId = state.contactId,
                    type = state.type,
                    amount = amountValue,
                    note = state.note.ifBlank { null }
                )
                transactionRepository.insertTransaction(transaction)
                _saveSuccess.value = true
                resetForm()
                loadContact(state.contactId) // Refresh data
            } catch (e: Exception) {
                _formState.value = state.copy(
                    isLoading = false,
                    error = "Failed to save transaction: ${e.message}"
                )
            }
        }
    }
    
    fun resetForm() {
        val contactId = _formState.value.contactId
        _formState.value = TransactionFormState(contactId = contactId)
        _saveSuccess.value = false
    }
}
