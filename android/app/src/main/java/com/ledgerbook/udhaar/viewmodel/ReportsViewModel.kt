package com.ledgerbook.udhaar.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ledgerbook.udhaar.data.entity.Contact
import com.ledgerbook.udhaar.data.repository.ContactRepository
import com.ledgerbook.udhaar.data.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ReportState(
    val selectedContact: Contact? = null,
    val pdfPath: String? = null,
    val isGenerating: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ReportsViewModel @Inject constructor(
    private val contactRepository: ContactRepository,
    private val transactionRepository: TransactionRepository
) : ViewModel() {
    
    private val _reportState = MutableStateFlow(ReportState())
    val reportState: StateFlow<ReportState> = _reportState.asStateFlow()
    
    private val _contacts = MutableStateFlow<List<Contact>>(emptyList())
    val contacts: StateFlow<List<Contact>> = _contacts.asStateFlow()
    
    init {
        loadContacts()
    }
    
    private fun loadContacts() {
        viewModelScope.launch {
            contactRepository.getAllContacts().collect { contactList ->
                _contacts.value = contactList
            }
        }
    }
    
    fun selectContact(contact: Contact?) {
        _reportState.value = _reportState.value.copy(selectedContact = contact)
    }
    
    fun generatePdf(outputPath: String) {
        _reportState.value = _reportState.value.copy(isGenerating = true, error = null)
        
        viewModelScope.launch {
            try {
                // PDF generation will be handled by PdfGenerator utility
                // For now, just simulate success
                _reportState.value = _reportState.value.copy(
                    isGenerating = false,
                    pdfPath = outputPath
                )
            } catch (e: Exception) {
                _reportState.value = _reportState.value.copy(
                    isGenerating = false,
                    error = "Failed to generate PDF: ${e.message}"
                )
            }
        }
    }
}
