package com.example.autocomposeapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.autocomposeapp.data.model.Mensaje
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class ChatViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()

    private val _mensajes = MutableStateFlow<List<Mensaje>>(emptyList())
    val mensajes = _mensajes.asStateFlow()

    private val _chatId = MutableStateFlow<String?>(null)

    private val _loading = MutableStateFlow(false)
    val loading = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    private val _nombreCliente = MutableStateFlow("Cliente")
    val nombreCliente = _nombreCliente.asStateFlow()

    private val _nombreVendedor = MutableStateFlow("Vendedor")
    val nombreVendedor = _nombreVendedor.asStateFlow()


    fun iniciarChat(clienteId: String, vendedorId: String, autoId: String) {
        viewModelScope.launch {
            _loading.value = true
            try {
                cargarNombres(clienteId, vendedorId)

                val chatQuery = db.collection("mensajes")
                    .whereEqualTo("clienteId", clienteId)
                    .whereEqualTo("vendedorId", vendedorId)
                    .whereEqualTo("autoId", autoId)
                    .limit(1)
                    .get()
                    .await()

                if (!chatQuery.isEmpty) {
                    val chatId = chatQuery.documents.first().id
                    _chatId.value = chatId
                    escucharMensajes(chatId)
                } else {
                    _loading.value = false
                }

            } catch (e: Exception) {
                _error.value = "Error al iniciar el chat: ${e.message}"
                _loading.value = false
            }
        }
    }

    private fun escucharMensajes(chatId: String) {
        db.collection("mensajes").document(chatId)
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    _error.value = "Error al escuchar mensajes: ${e.message}"
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val chatData = snapshot.get("mensajes") as? List<HashMap<String, Any>>
                    val listaMensajes = chatData?.map { msgMap ->
                        Mensaje(
                            emisorId = msgMap["emisorId"] as String,
                            texto = msgMap["texto"] as String,
                            timestamp = msgMap["timestamp"] as com.google.firebase.Timestamp
                        )
                    }?.sortedBy { it.timestamp } ?: emptyList()

                    _mensajes.value = listaMensajes
                }
                _loading.value = false
            }
    }

    fun enviarMensaje(texto: String, emisorId: String, clienteId: String, vendedorId: String, autoId: String) {
        if (texto.isBlank()) return

        viewModelScope.launch {
            val nuevoMensaje = Mensaje(emisorId = emisorId, texto = texto)

            try {
                if (_chatId.value == null) {
                    val nuevoChatDoc = db.collection("mensajes").document()
                    val chatData = mapOf(
                        "clienteId" to clienteId,
                        "vendedorId" to vendedorId,
                        "autoId" to autoId,
                        "mensajes" to listOf(nuevoMensaje)
                    )
                    nuevoChatDoc.set(chatData).await()
                    _chatId.value = nuevoChatDoc.id
                    escucharMensajes(nuevoChatDoc.id)
                } else {
                    db.collection("mensajes").document(_chatId.value!!)
                        .update("mensajes", FieldValue.arrayUnion(nuevoMensaje))
                        .await()
                }
            } catch (e: Exception) {
                _error.value = "Error al enviar el mensaje: ${e.message}"
            }
        }
    }

    private fun cargarNombres(clienteId: String, vendedorId: String) {
        viewModelScope.launch {
            try {
                val clienteDoc = db.collection("users").document(clienteId).get().await()
                val vendedorDoc = db.collection("users").document(vendedorId).get().await()

                _nombreCliente.value = clienteDoc.getString("name") ?: "Cliente"
                _nombreVendedor.value = vendedorDoc.getString("name") ?: "Vendedor"

            } catch (e: Exception) {
                _nombreCliente.value = "Cliente"
                _nombreVendedor.value = "Vendedor"
            }
        }
    }
}