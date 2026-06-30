package com.example.autocomposeapp.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.autocomposeapp.data.model.AlertaBusqueda
import com.example.autocomposeapp.data.model.Auto
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class AlertasClienteViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val _alertas = MutableStateFlow<List<AlertaBusqueda>>(emptyList())
    val alertas: StateFlow<List<AlertaBusqueda>> = _alertas

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _debugUserId = MutableStateFlow<String?>(null)
    val debugUserId: StateFlow<String?> = _debugUserId

    var mostrarAlerta by mutableStateOf(false)
        private set

    fun cargarAlertasDelUsuario() {
        _loading.value = true
        _error.value = null // Resetea el error al empezar

        val userId = auth.currentUser?.uid
        _debugUserId.value = userId

        if (userId == null) {
            _error.value = "Usuario no autenticado."
            _loading.value = false
            return
        }

        db.collection("alertas")
            .whereEqualTo("userId", userId)
            .get()
            .addOnSuccessListener { snapshot ->
                if (snapshot != null) {
                    val listaAlertas = snapshot.toObjects(AlertaBusqueda::class.java)
                    _alertas.value = listaAlertas
                }
                _loading.value = false // La carga ha terminado
            }
            .addOnFailureListener { e ->
                _error.value = "Error al cargar las alertas: ${e.message}"
                Log.e("AlertasClienteVM", "Error al obtener alertas de Firestore", e)
                _loading.value = false // La carga ha terminado (con error)
            }
    }

    fun eliminarAlerta(alertaId: String) {
        viewModelScope.launch {
            try {
                db.collection("alertas").document(alertaId).delete().await()
                _alertas.value = _alertas.value.filterNot { it.id == alertaId }
            } catch (e: Exception) {
                _error.value = "Error al eliminar la alerta: ${e.message}"
            }
        }
    }

    fun escucharAutos(userId: String) {
        db.collection("users").document(userId).get().addOnSuccessListener { userDoc ->
            val role = userDoc.getString("role")

            if (role != "cliente") {
                Log.d("AlertasVM", "El usuario $userId no es un cliente. No se activan listeners.")
                return@addOnSuccessListener
            }

            db.collection("alertas")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener { alertasSnapshot ->
                    for (alertaDoc in alertasSnapshot) {
                        val alerta = alertaDoc.toObject(AlertaBusqueda::class.java)
                        val fechaAlerta = alerta.creadaEn ?: continue
                        escucharAutosPosteriores(alerta, fechaAlerta)
                    }
                }
        }
    }

    private fun escucharAutosPosteriores(alerta: AlertaBusqueda, fechaAlerta: Timestamp) {
        db.collection("autos")
            .whereGreaterThan("creadoEn", fechaAlerta)
            .addSnapshotListener { snapshots, _ ->
                snapshots?.documentChanges?.forEach { change ->
                    if (change.type == DocumentChange.Type.ADDED) {
                        val auto = change.document.toObject(Auto::class.java)
                        if (coincide(auto, alerta)) {
                            mostrarAlerta = true
                        }
                    }
                }
            }
    }

    private fun coincide(auto: Auto, alerta: AlertaBusqueda): Boolean {
        val marcaCoincide = alerta.marca.isBlank() || auto.marca.equals(alerta.marca, ignoreCase = true)
        val modeloCoincide = alerta.modelo.isBlank() || auto.modelo.equals(alerta.modelo, ignoreCase = true)
        val precioCoincide = auto.precio <= alerta.precioMax
        val anioCoincide = auto.anio >= alerta.anioMin

        return marcaCoincide && modeloCoincide && precioCoincide && anioCoincide
    }

    fun cerrarAlerta() {
        mostrarAlerta = false
    }
}
