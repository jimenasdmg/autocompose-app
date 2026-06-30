package com.example.autocomposeapp.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.autocomposeapp.api.RetrofitClient
import com.example.autocomposeapp.data.model.Auto
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class DetalleAutoViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val _auto = MutableStateFlow<Auto?>(null)
    val auto = _auto.asStateFlow()

    private val _isFavorito = MutableStateFlow(false)
    val isFavorito = _isFavorito.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    fun cargarAuto(autoId: String) {
        Log.d("DETALLE_AUTO", "autoId recibido: $autoId")
        val userId = auth.currentUser?.uid
        if (userId == null) {
            _error.value = "Usuario no autenticado."
            return
        }

        _loading.value = true
        viewModelScope.launch {
            try {
                val autoApi = RetrofitClient.api.obtenerAutoPorId(autoId)

                _auto.value = Auto(
                    id = autoApi.id,
                    vendedorId = autoApi.vendedorId,
                    marca = autoApi.marca,
                    modelo = autoApi.modelo,
                    version = autoApi.version,
                    anio = autoApi.anio,
                    color = autoApi.color,
                    kilometraje = autoApi.kilometraje,
                    transmision = autoApi.transmision,
                    equipamiento = autoApi.equipamiento,
                    sistemaAsistencia = autoApi.sistemaAsistencia,
                    propietarios = autoApi.propietarios,
                    precio = autoApi.precio,
                    ubicacion = autoApi.ubicacion,
                    descripcion = autoApi.descripcion,
                    imageUrls = autoApi.imageUrls
                )

                val favoritoDoc = db.collection("users").document(userId).collection("favoritos").document(autoId).get().await()
                _isFavorito.value = favoritoDoc.exists()

            } catch (e: Exception) {
                _error.value = "Error al cargar el auto: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun toggleFavorito() {
        val userId = auth.currentUser?.uid ?: return
        val autoId = _auto.value?.id ?: return

        viewModelScope.launch {
            try {
                val favRef = db.collection("users").document(userId).collection("favoritos").document(autoId)

                if (_isFavorito.value) {
                    favRef.delete().await()
                    _isFavorito.value = false
                } else {
                    favRef.set(mapOf("agregadoEn" to com.google.firebase.Timestamp.now())).await()
                    _isFavorito.value = true
                }
            } catch (e: Exception) {
                _error.value = "Error al actualizar favoritos: ${e.message}"
            }
        }
    }
}