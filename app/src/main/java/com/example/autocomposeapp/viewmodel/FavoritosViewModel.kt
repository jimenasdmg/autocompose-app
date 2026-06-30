package com.example.autocomposeapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.autocomposeapp.data.model.Auto
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class FavoritosViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val _favoritos = MutableStateFlow<List<Auto>>(emptyList())
    val favoritos = _favoritos.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    fun cargarFavoritos() {
        val userId = auth.currentUser?.uid
        if (userId == null) {
            _error.value = "Usuario no autenticado."
            return
        }

        _loading.value = true
        viewModelScope.launch {
            try {
                val favoritosSnapshot = db.collection("users").document(userId).collection("favoritos").get().await()
                val autoIds = favoritosSnapshot.documents.map { it.id }

                if (autoIds.isEmpty()) {
                    _favoritos.value = emptyList()
                    _loading.value = false
                    return@launch
                }

                val autosList = mutableListOf<Auto>()
                for (autoId in autoIds) {
                    val autoDoc = db.collection("autos").document(autoId).get().await()
                    autoDoc.toObject(Auto::class.java)?.let {
                        autosList.add(it)
                    }
                }
                _favoritos.value = autosList

            } catch (e: Exception) {
                _error.value = "Error al cargar favoritos: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }
}