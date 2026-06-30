package com.example.autocomposeapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.autocomposeapp.api.RetrofitClient
import com.example.autocomposeapp.data.model.Auto
import com.example.autocomposeapp.data.repository.AutoApiRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class Filtros(
    val marca: String = "",
    val precioMin: String = "",
    val precioMax: String = "",
)

class ClienteCatalogoViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val apiRepository = AutoApiRepository()
    private var autosListener: ListenerRegistration? = null

    private val _autos = MutableStateFlow<List<Auto>>(emptyList())
    val autos = _autos.asStateFlow()

    private val _filtros = MutableStateFlow(Filtros())
    val filtros = _filtros.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    private val _alertaGuardada = MutableStateFlow(false)
    val alertaGuardada = _alertaGuardada.asStateFlow()

    init {
        cargarAutos()
    }

    private fun cargarAutos() {

        viewModelScope.launch {

            _loading.value = true

            try {

                val autosApi = RetrofitClient.api.obtenerAutos()

                _autos.value = autosApi.map {

                    Auto(
                        id = it.id,
                        vendedorId = it.vendedorId,
                        marca = it.marca,
                        modelo = it.modelo,
                        version = it.version,
                        anio = it.anio,
                        color = it.color,
                        kilometraje = it.kilometraje,
                        transmision = it.transmision,
                        equipamiento = it.equipamiento,
                        sistemaAsistencia = it.sistemaAsistencia,
                        propietarios = it.propietarios,
                        precio = it.precio,
                        ubicacion = it.ubicacion,
                        descripcion = it.descripcion,
                        imageUrls = it.imageUrls
                    )

                }

                _error.value = null

            } catch (e: Exception) {

                _error.value = "Error API: ${e.message}"

            } finally {

                _loading.value = false

            }

        }

    }

    fun onFiltroChange(nuevosFiltros: Filtros) {
        _filtros.value = nuevosFiltros
    }

    fun aplicarFiltros() {
        viewModelScope.launch {
            _loading.value = true
            try {
                var query: Query = db.collection("autos")

                if (_filtros.value.marca.isNotBlank()) {
                    query = query.whereEqualTo("marca", _filtros.value.marca)
                }
                _filtros.value.precioMin.toDoubleOrNull()?.let {
                    query = query.whereGreaterThanOrEqualTo("precio", it)
                }
                _filtros.value.precioMax.toDoubleOrNull()?.let {
                    query = query.whereLessThanOrEqualTo("precio", it)
                }

                val result = query.orderBy("creadoEn", Query.Direction.DESCENDING).get().await()
                _autos.value = result.toObjects(Auto::class.java)
                _error.value = null
            } catch (e: Exception) {
                _error.value = "Error al aplicar filtros: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun guardarAlerta(filtros: Filtros) {
        val user = auth.currentUser
        if (user == null) {
            _error.value = "Usuario no autenticado."
            return
        }

        val alertaData = mutableMapOf<String, Any>(
            "userId" to user.uid,
            "creadaEn" to FieldValue.serverTimestamp()
        )

        if (filtros.marca.isNotBlank()) {
            alertaData["marca"] = filtros.marca
        }
        filtros.precioMin.toDoubleOrNull()?.let {
            if (it > 0) alertaData["precioMin"] = it
        }
        filtros.precioMax.toDoubleOrNull()?.let {
             if (it > 0) alertaData["precioMax"] = it
        }

        if (alertaData.size <= 2) { // userId y createdAt
            _error.value = "No se puede guardar una alerta sin criterios."
            return
        }

        viewModelScope.launch {
            _error.value = null
            try {
                db.collection("alertas").add(alertaData).await()
                _alertaGuardada.value = true
                resetFiltros()
                cargarAutos()
            } catch (e: Exception) {
                _error.value = "Error al guardar la alerta: ${e.message}"
            }
        }
    }

    fun resetFiltros() {
        _filtros.value = Filtros()
    }

    fun resetAlertaGuardada() { _alertaGuardada.value = false }

    override fun onCleared() {
        super.onCleared()
        autosListener?.remove()
    }
}
