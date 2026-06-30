package com.example.autocomposeapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class ConversacionesClienteViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val _conversaciones = MutableStateFlow<List<ConversacionItem>>(emptyList())
    val conversaciones = _conversaciones.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    fun cargarConversaciones() {
        val clienteId = auth.currentUser?.uid ?: return
        _loading.value = true
        viewModelScope.launch {
            try {
                db.collection("mensajes")
                    .whereEqualTo("clienteId", clienteId)
                    .addSnapshotListener { snapshot, e ->
                        if (e != null) {
                            _error.value = "Error al cargar conversaciones: ${e.message}"
                            _loading.value = false
                            return@addSnapshotListener
                        }

                        if (snapshot == null) {
                            _loading.value = false
                            return@addSnapshotListener
                        }

                        viewModelScope.launch {
                            val distinctConversations = snapshot.documents
                                .mapNotNull {
                                    val vendedorId = it.getString("vendedorId") ?: ""
                                    val autoId = it.getString("autoId") ?: ""
                                    Triple(clienteId, vendedorId, autoId)
                                }
                                .distinct()
                                .mapNotNull { (cId, vId, aId) ->
                                    val autoDoc = db.collection("autos").document(aId).get().await()
                                    val autoInfo = if (autoDoc.exists()) {
                                        "${autoDoc.getString("marca")} ${autoDoc.getString("modelo")}"
                                    } else {
                                        "Auto no disponible"
                                    }

                                    ConversacionItem(
                                        chatId = "$cId-$vId-$aId",
                                        clienteId = cId,
                                        vendedorId = vId,
                                        autoId = aId,
                                        autoInfo = autoInfo
                                    )
                                }

                            _conversaciones.value = distinctConversations
                            _loading.value = false
                        }
                    }
            } catch (e: Exception) {
                _error.value = "Excepción: ${e.message}"
                _loading.value = false
            }
        }
    }

    fun eliminarConversacion(clienteId: String, vendedorId: String, autoId: String) {
        viewModelScope.launch {
            _loading.value = true
            try {
                val messagesQuery = db.collection("mensajes")
                    .whereEqualTo("clienteId", clienteId)
                    .whereEqualTo("vendedorId", vendedorId)
                    .whereEqualTo("autoId", autoId)
                    .get()
                    .await()

                val batch = db.batch()
                for (document in messagesQuery.documents) {
                    batch.delete(document.reference)
                }
                batch.commit().await()

                _conversaciones.update { currentConversations ->
                    currentConversations.filterNot { it.autoId == autoId && it.vendedorId == vendedorId }
                }

            } catch (e: Exception) {
                _error.value = "Error al eliminar la conversación: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }
}
