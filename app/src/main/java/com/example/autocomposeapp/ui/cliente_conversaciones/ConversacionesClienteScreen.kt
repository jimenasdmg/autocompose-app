package com.example.autocomposeapp.ui.cliente_conversaciones

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.autocomposeapp.ui.theme.AutoComposeAppTheme
import com.example.autocomposeapp.viewmodel.ConversacionItem
import com.example.autocomposeapp.viewmodel.ConversacionesClienteViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConversacionesClienteScreen(
    viewModel: ConversacionesClienteViewModel = viewModel(),
    onConversacionClick: (clienteId: String, vendedorId: String, autoId: String) -> Unit
) {
    val conversaciones by viewModel.conversaciones.collectAsState()
    val loading by viewModel.loading.collectAsState()
    val error by viewModel.error.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.cargarConversaciones()
    }

    ConversacionesClienteScreenContent(
        conversaciones = conversaciones,
        loading = loading,
        error = error,
        onConversacionClick = onConversacionClick,
        onDeleteConversacion = { clienteId, vendedorId, autoId ->
            viewModel.eliminarConversacion(clienteId, vendedorId, autoId)
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConversacionesClienteScreenContent(
    conversaciones: List<ConversacionItem>,
    loading: Boolean,
    error: String?,
    onConversacionClick: (clienteId: String, vendedorId: String, autoId: String) -> Unit,
    onDeleteConversacion: (clienteId: String, vendedorId: String, autoId: String) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        when {
            loading && conversaciones.isEmpty() -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            error != null -> Text(text = error, modifier = Modifier.align(Alignment.Center), color = MaterialTheme.colorScheme.error)
            conversaciones.isEmpty() -> Text(text = "No has iniciado ninguna conversación.", modifier = Modifier.align(Alignment.Center))
            else -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(conversaciones, key = { it.chatId }) { conversacion ->
                        val dismissState = rememberSwipeToDismissBoxState(
                            confirmValueChange = { dismissValue ->
                                if (dismissValue == SwipeToDismissBoxValue.EndToStart) {
                                    onDeleteConversacion(conversacion.clienteId, conversacion.vendedorId, conversacion.autoId)
                                    return@rememberSwipeToDismissBoxState true
                                }
                                false
                            }
                        )

                        SwipeToDismissBox(
                            state = dismissState,
                            enableDismissFromStartToEnd = false,
                            backgroundContent = { SwipeBackground(dismissState) },
                        ) {
                            ConversacionCard(conversacion = conversacion) {
                                onConversacionClick(conversacion.clienteId, conversacion.vendedorId, conversacion.autoId)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ConversacionCard(
    conversacion: ConversacionItem,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "Chat sobre: ${conversacion.autoInfo}", style = MaterialTheme.typography.titleMedium)
            Text(text = "Vendedor: ${conversacion.vendedorId.take(8)}...", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeBackground(dismissState: SwipeToDismissBoxState) {
    val color by animateColorAsState(
        when (dismissState.targetValue) {
            SwipeToDismissBoxValue.EndToStart -> Color.Red.copy(alpha = 0.8f)
            else -> Color.Transparent
        }
    )
    val scale by animateFloatAsState(
        if (dismissState.targetValue == SwipeToDismissBoxValue.Settled) 0.75f else 1f
    )

    Box(
        Modifier
            .fillMaxSize()
            .background(color)
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.CenterEnd
    ) {
        Icon(
            Icons.Default.Delete,
            contentDescription = "Eliminar",
            modifier = Modifier.scale(scale)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ConversacionesClienteScreenPreview() {
    val sampleConversaciones = listOf(
        ConversacionItem(
            chatId = "1",
            clienteId = "cliente1",
            vendedorId = "vendedor1",
            autoId = "auto1",
            autoInfo = "Toyota Corolla 2023"
        ),
        ConversacionItem(
            chatId = "2",
            clienteId = "cliente2",
            vendedorId = "vendedor2",
            autoId = "auto2",
            autoInfo = "Honda Civic 2022"
        )
    )
    AutoComposeAppTheme {
        ConversacionesClienteScreenContent(
            conversaciones = sampleConversaciones,
            loading = false,
            error = null,
            onConversacionClick = { _, _, _ -> },
            onDeleteConversacion = { _, _, _ -> }
        )
    }
}