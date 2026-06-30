package com.example.autocomposeapp.ui.vendedor.conversaciones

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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.autocomposeapp.viewmodel.ConversacionItem
import com.example.autocomposeapp.viewmodel.ConversacionesVendedorViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConversacionesVendedorScreen(
    viewModel: ConversacionesVendedorViewModel = viewModel(),
    onConversacionClick: (clienteId: String, vendedorId: String, autoId: String) -> Unit
) {
    val conversaciones by viewModel.conversaciones.collectAsState()
    val loading by viewModel.loading.collectAsState()
    val error by viewModel.error.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.cargarConversaciones()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            loading && conversaciones.isEmpty() -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            error != null -> Text(text = error!!, modifier = Modifier.align(Alignment.Center), color = MaterialTheme.colorScheme.error)
            conversaciones.isEmpty() -> Text(text = "No tienes conversaciones.", modifier = Modifier.align(Alignment.Center))
            else -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(conversaciones, key = { it.chatId }) { conversacion ->
                        val dismissState = rememberSwipeToDismissBoxState(
                            confirmValueChange = { dismissValue ->
                                if (dismissValue == SwipeToDismissBoxValue.EndToStart) {
                                    viewModel.eliminarConversacion(conversacion.clienteId, conversacion.vendedorId, conversacion.autoId)
                                    return@rememberSwipeToDismissBoxState true
                                }
                                false
                            }
                        )

                        SwipeToDismissBox(
                            state = dismissState,
                            enableDismissFromStartToEnd = false, // Solo permitir deslizar de derecha a izquierda
                            backgroundContent = { SwipeBackground(dismissState) }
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
            Text(text = "Cliente: ${conversacion.clienteId.take(8)}...", style = MaterialTheme.typography.bodySmall)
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
        },
        label = "SwipeColorAnimation"
    )
    val scale by animateFloatAsState(
        if (dismissState.targetValue == SwipeToDismissBoxValue.Settled) 0.75f else 1f,
        label = "SwipeIconScaleAnimation"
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