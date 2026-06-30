package com.example.autocomposeapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class Notificacion(
    val autoId: String = "",
    val mensaje: String,
    val fecha: String
)

class NotificacionesViewModel : ViewModel() {

    private val _notificaciones = MutableStateFlow<List<Notificacion>>(emptyList())
    val notificaciones = _notificaciones.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    private var simulacionEjecutada = false

    fun simularNotificacionSiHaceFalta() {
        if (simulacionEjecutada) return

        agregarNotificacion(
            mensaje = "¡Auto espectacular! Basado en tu búsqueda.",
            autoId = "ID_DEL_AUTO_DE_PRUEBA"
        )

        simulacionEjecutada = true
    }

    fun cargarNotificaciones() {
        viewModelScope.launch {
            _loading.value = true
            delay(1000)
            _loading.value = false
        }
    }

    fun agregarNotificacion(mensaje: String, autoId: String = "") {
        val nuevaNotificacion = Notificacion(
            autoId = autoId,
            mensaje = mensaje,
            fecha = "Hoy"
        )
        _notificaciones.value = listOf(nuevaNotificacion) + _notificaciones.value
    }
}