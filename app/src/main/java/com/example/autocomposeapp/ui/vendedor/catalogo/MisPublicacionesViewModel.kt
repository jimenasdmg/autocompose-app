package com.example.autocomposeapp.ui.vendedor.catalogo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.autocomposeapp.data.model.Auto
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class MisPublicacionesViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val storage = FirebaseStorage.getInstance()

    private val _publicaciones = MutableStateFlow<List<Auto>>(emptyList())
    val publicaciones = _publicaciones.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    init {
        cargarPublicaciones()
    }

    private fun cargarPublicaciones() {
        _isLoading.value = true
        val vendedorId = auth.currentUser?.uid
        if (vendedorId == null) {
            _error.value = "Usuario no autenticado"
            _isLoading.value = false
            return
        }

        db.collection("autos")
            .whereEqualTo("vendedorId", vendedorId)
            .addSnapshotListener { snapshots, e ->
                if (e != null) {
                    _error.value = "Error al cargar publicaciones: ${e.message}"
                    _isLoading.value = false
                    return@addSnapshotListener
                }

                val autos = snapshots?.map { document ->
                    document.toObject(Auto::class.java).copy(id = document.id)
                } ?: emptyList()
                
                _publicaciones.value = autos
                _isLoading.value = false
            }
    }

    fun eliminarPublicacion(auto: Auto) {
        viewModelScope.launch {
            try {
                auto.imageUrls.forEach { imageUrl ->
                    val imageRef = storage.getReferenceFromUrl(imageUrl)
                    imageRef.delete().await()
                }

                db.collection("autos").document(auto.id).delete().await()

            } catch (e: Exception) {
                _error.value = "Error al eliminar la publicación: ${e.message}"
            }
        }
    }
}