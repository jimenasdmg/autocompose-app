package com.example.autocomposeapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.autocomposeapp.data.NotificacionRepository
import com.example.autocomposeapp.data.model.Notificacion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class NotificacionViewModel : ViewModel() {

    private val notificacionRepository = NotificacionRepository()

    private val _notificaciones = MutableStateFlow<List<Notificacion>>(emptyList())
    val notificaciones: StateFlow<List<Notificacion>> = _notificaciones

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    init {
        cargarNotificaciones()
    }

    private fun cargarNotificaciones() {
        viewModelScope.launch {
            _loading.value = true
            notificacionRepository.getNotificaciones()
                .catch { e ->
                    _error.value = "Error al cargar notificaciones: ${e.message}"
                    _loading.value = false
                }
                .collect { notificacionesList ->
                    _notificaciones.value = notificacionesList
                    _loading.value = false
                }
        }
    }

    fun marcarComoLeida(notificacionId: String) {
        viewModelScope.launch {
            try {
                notificacionRepository.marcarComoLeida(notificacionId)
            } catch (e: Exception) {
                _error.value = "Error al marcar como leída: ${e.message}"
            }
        }
    }
}
