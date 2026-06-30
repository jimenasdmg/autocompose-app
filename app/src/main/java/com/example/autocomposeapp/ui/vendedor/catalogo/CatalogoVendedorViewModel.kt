package com.example.autocomposeapp.ui.vendedor.catalogo

import androidx.lifecycle.ViewModel
import com.example.autocomposeapp.data.model.Auto
import com.example.autocomposeapp.data.repository.AutoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class CatalogoVendedorViewModel : ViewModel() {

    private val repository = AutoRepository()

    private val _autos = MutableStateFlow<List<Auto>>(emptyList())
    val autos = _autos.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading = _loading.asStateFlow()

    fun cargarAutos(vendedorId: String) {
        _loading.value = true

        repository.obtenerAutosPorVendedor(
            vendedorId = vendedorId,
            onSuccess = {
                _autos.value = it
                _loading.value = false
            },
            onError = {
                _loading.value = false
            }
        )
    }
}