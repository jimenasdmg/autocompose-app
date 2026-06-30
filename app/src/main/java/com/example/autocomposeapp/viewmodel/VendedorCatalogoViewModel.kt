package com.example.autocomposeapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.autocomposeapp.data.model.Auto
import com.example.autocomposeapp.data.repository.AutoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class VendedorCatalogoViewModel(
    private val repository: AutoRepository = AutoRepository()
) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    fun publicarAuto(auto: Auto, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                repository.publicarAuto(auto)
                onSuccess()
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }
}