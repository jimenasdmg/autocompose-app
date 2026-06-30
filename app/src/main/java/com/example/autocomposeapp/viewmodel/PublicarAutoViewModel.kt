package com.example.autocomposeapp.viewmodel

import android.net.Uri
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID

class PublicarAutoViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val _imageUris = MutableStateFlow<List<Uri>>(emptyList())
    val imageUris = _imageUris.asStateFlow()

    private val _marca = MutableStateFlow("")
    val marca = _marca.asStateFlow()

    private val _modelo = MutableStateFlow("")
    val modelo = _modelo.asStateFlow()

    private val _version = MutableStateFlow("")
    val version = _version.asStateFlow()

    private val _anio = MutableStateFlow("")
    val anio = _anio.asStateFlow()

    private val _color = MutableStateFlow("")
    val color = _color.asStateFlow()

    private val _kilometraje = MutableStateFlow("")
    val kilometraje = _kilometraje.asStateFlow()

    private val _transmision = MutableStateFlow("")
    val transmision = _transmision.asStateFlow()

    private val _equipamiento = MutableStateFlow("")
    val equipamiento = _equipamiento.asStateFlow()

    private val _sistemaAsistencia = MutableStateFlow("")
    val sistemaAsistencia = _sistemaAsistencia.asStateFlow()

    private val _propietarios = MutableStateFlow("")
    val propietarios = _propietarios.asStateFlow()

    private val _precio = MutableStateFlow("")
    val precio = _precio.asStateFlow()

    private val _ubicacion = MutableStateFlow("")
    val ubicacion = _ubicacion.asStateFlow()

    private val _descripcion = MutableStateFlow("")
    val descripcion = _descripcion.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading = _loading.asStateFlow()

    fun onImageUrisChange(uris: List<Uri>) { _imageUris.value = uris }
    fun onMarcaChange(value: String) { _marca.value = value }
    fun onModeloChange(value: String) { _modelo.value = value }
    fun onVersionChange(value: String) { _version.value = value }
    fun onAnioChange(value: String) { _anio.value = value }
    fun onColorChange(value: String) { _color.value = value }
    fun onKilometrajeChange(value: String) { _kilometraje.value = value }
    fun onTransmisionChange(value: String) { _transmision.value = value }
    fun onEquipamientoChange(value: String) { _equipamiento.value = value }
    fun onSistemaAsistenciaChange(value: String) { _sistemaAsistencia.value = value }
    fun onPropietariosChange(value: String) { _propietarios.value = value }
    fun onPrecioChange(value: String) { _precio.value = value }
    fun onUbicacionChange(value: String) { _ubicacion.value = value }
    fun onDescripcionChange(value: String) { _descripcion.value = value }

    fun publicarAuto(vendedorId: String, autoId: String?, onSuccess: () -> Unit) {
        if (_marca.value.isBlank() || _modelo.value.isBlank() || _precio.value.isBlank()) {
            _error.value = "Marca, modelo y precio son obligatorios."
            return
        }

        _error.value = null
        _loading.value = true

        viewModelScope.launch {
            try {
                val imageUrls = uploadImages(_imageUris.value)

                val autoData = hashMapOf(
                    "vendedorId" to (auth.currentUser?.uid ?: ""),
                    "marca" to _marca.value,
                    "modelo" to _modelo.value,
                    "version" to _version.value,
                    "anio" to (_anio.value.toIntOrNull() ?: 0),
                    "color" to _color.value,
                    "kilometraje" to (_kilometraje.value.toIntOrNull() ?: 0),
                    "transmision" to _transmision.value,
                    "equipamiento" to _equipamiento.value,
                    "sistemaAsistencia" to _sistemaAsistencia.value,
                    "propietarios" to (_propietarios.value.toIntOrNull() ?: 0),
                    "precio" to (_precio.value.toDoubleOrNull() ?: 0.0),
                    "ubicacion" to _ubicacion.value,
                    "descripcion" to _descripcion.value,
                    "imageUrls" to imageUrls,
                    "creadoEn" to FieldValue.serverTimestamp()
                )
                
                if (autoId == null || autoId == "new") {
                    db.collection("autos").add(autoData).await()
                } else {
                    db.collection("autos").document(autoId).set(autoData).await()
                }

                onSuccess()

            } catch (e: Exception) {
                _error.value = "Error al publicar el auto: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    private suspend fun uploadImages(uris: List<Uri>): List<String> {
        val imageUrls = mutableListOf<String>()
        for (uri in uris) {
            if (uri.toString().startsWith("https://firebasestorage.googleapis.com")) {
                imageUrls.add(uri.toString())
                continue
            }

            val storageRef = storage.reference.child("autos/${UUID.randomUUID()}")
            val uploadTask = storageRef.putFile(uri).await()
            val downloadUrl = uploadTask.storage.downloadUrl.await().toString()
            imageUrls.add(downloadUrl)
        }
        return imageUrls
    }
}
