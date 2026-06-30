package com.example.autocomposeapp.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.autocomposeapp.data.model.Auto
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CatalogoVendedorViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val _autos = MutableStateFlow<List<Auto>>(emptyList())
    val autos = _autos.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    fun cargarMisAutos() {
        val vendedorId = auth.currentUser?.uid ?: return
        _loading.value = true
        viewModelScope.launch {
            db.collection("autos")
                .whereEqualTo("vendedorId", vendedorId)
                .addSnapshotListener { snapshot, e ->
                    if (e != null) {
                        _error.value = "Error al cargar mis autos: ${e.message}"
                        _loading.value = false
                        return@addSnapshotListener
                    }

                    val listaAutos = snapshot?.documents?.map { doc ->
                        Auto(
                            id = doc.id,
                            vendedorId = doc.getString("vendedorId") ?: "",
                            marca = doc.getString("marca") ?: "",
                            modelo = doc.getString("modelo") ?: "",
                            version = doc.getString("version") ?: "",
                            anio = doc.getLong("anio")?.toInt() ?: 0,
                            color = doc.getString("color") ?: "",
                            kilometraje = doc.getLong("kilometraje")?.toInt() ?: 0,
                            transmision = doc.getString("transmision") ?: "",
                            equipamiento = doc.getString("equipamiento") ?: "",
                            sistemaAsistencia = doc.getString("sistemaAsistencia") ?: "",
                            propietarios = doc.getLong("propietarios")?.toInt() ?: 0,
                            precio = doc.getDouble("precio") ?: 0.0,
                            ubicacion = doc.getString("ubicacion") ?: "",
                            descripcion = doc.getString("descripcion") ?: "",
                            imageUrls = doc.get("imageUrls") as? List<String> ?: emptyList(),
                            creadoEn = doc.getTimestamp("creadoEn")
                        )
                    } ?: emptyList()

                    listaAutos.forEach {
                        Log.d(
                            "MIS_AUTOS",
                            "ID=${it.id} MARCA=${it.marca}"
                        )
                    }

                    _autos.value = listaAutos
                    _loading.value = false
                }
        }
    }
}
