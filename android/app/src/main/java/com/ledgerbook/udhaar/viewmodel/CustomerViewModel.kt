package com.ledgerbook.udhaar.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ledgerbook.udhaar.data.entity.Contact
import com.ledgerbook.udhaar.data.repository.ContactRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CustomerFormState(
    val name: String = "",
    val phone: String = "",
    val photoUri: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class CustomerViewModel @Inject constructor(
    private val contactRepository: ContactRepository
) : ViewModel() {
    
    private val _formState = MutableStateFlow(CustomerFormState())
    val formState: StateFlow<CustomerFormState> = _formState.asStateFlow()
    
    private val _saveSuccess = MutableStateFlow(false)
    val saveSuccess: StateFlow<Boolean> = _saveSuccess.asStateFlow()
    
    fun updateName(name: String) {
        _formState.value = _formState.value.copy(name = name)
    }
    
    fun updatePhone(phone: String) {
        _formState.value = _formState.value.copy(phone = phone)
    }
    
    fun updatePhotoUri(uri: String?) {
        _formState.value = _formState.value.copy(photoUri = uri)
    }
    
    fun saveCustomer() {
        val state = _formState.value
        
        if (state.name.isBlank()) {
            _formState.value = state.copy(error = "Name is required")
            return
        }
        
        if (state.phone.isBlank()) {
            _formState.value = state.copy(error = "Phone number is required")
            return
        }
        
        _formState.value = state.copy(isLoading = true, error = null)
        
        viewModelScope.launch {
            try {
                val contact = Contact(
                    name = state.name,
                    phone = state.phone,
                    photoUri = state.photoUri
                )
                contactRepository.insertContact(contact)
                _saveSuccess.value = true
                resetForm()
            } catch (e: Exception) {
                _formState.value = state.copy(
                    isLoading = false,
                    error = "Failed to save customer: ${e.message}"
                )
            }
        }
    }
    
    fun resetForm() {
        _formState.value = CustomerFormState()
        _saveSuccess.value = false
    }
    
    fun loadCustomer(contactId: Long) {
        viewModelScope.launch {
            val contact = contactRepository.getContactByIdSync(contactId)
            contact?.let {
                _formState.value = CustomerFormState(
                    name = it.name,
                    phone = it.phone,
                    photoUri = it.photoUri
                )
            }
        }
    }
}
