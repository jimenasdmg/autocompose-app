package com.example.autocomposeapp.ui.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.autocomposeapp.data.model.Mensaje
import com.example.autocomposeapp.viewmodel.ChatViewModel
import com.google.firebase.auth.FirebaseAuth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    clienteId: String,
    vendedorId: String,
    autoId: String,
    viewModel: ChatViewModel = viewModel()
) {
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: return

    LaunchedEffect(Unit) {
        viewModel.iniciarChat(clienteId, vendedorId, autoId)
    }

    val mensajes by viewModel.mensajes.collectAsState()
    val loading by viewModel.loading.collectAsState()
    val error by viewModel.error.collectAsState()
    var textoMensaje by remember { mutableStateOf("") }

    val nombreCliente by viewModel.nombreCliente.collectAsState()
    val nombreVendedor by viewModel.nombreVendedor.collectAsState()

    val chatTitle = if (currentUserId == clienteId) {
        "Chat con $nombreVendedor"
    } else {
        "Chat con $nombreCliente"
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text(chatTitle) }) },
        bottomBar = {
            Row(
                modifier = Modifier
                    .padding(8.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextField(
                    value = textoMensaje,
                    onValueChange = { textoMensaje = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Escribe un mensaje...") }
                )
                IconButton(onClick = {
                    viewModel.enviarMensaje(textoMensaje, currentUserId, clienteId, vendedorId, autoId)
                    textoMensaje = ""
                }) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Enviar")
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                loading && mensajes.isEmpty() -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                error != null -> Text(text = error!!, modifier = Modifier.align(Alignment.Center), color = MaterialTheme.colorScheme.error)
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        reverseLayout = true // Muestra los mensajes desde abajo
                    ) {
                        items(mensajes.reversed()) { // Revertimos para que el mas nuevo quede abajo
                            mensaje -> MensajeItem(mensaje = mensaje, esMio = mensaje.emisorId == currentUserId)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MensajeItem(mensaje: Mensaje, esMio: Boolean) {
    val alignment = if (esMio) Alignment.CenterEnd else Alignment.CenterStart
    val backgroundColor = if (esMio) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer

    Box(modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 4.dp), contentAlignment = alignment) {
        Text(
            text = mensaje.texto,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(backgroundColor)
                .padding(12.dp)
        )
    }
}