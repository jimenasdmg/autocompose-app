package com.example.autocomposeapp.ui.notificaciones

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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.autocomposeapp.data.model.Notificacion
import com.example.autocomposeapp.viewmodel.NotificacionViewModel

@Composable
fun NotificacionesScreen(
    viewModel: NotificacionViewModel = viewModel(),
    onNotificacionClick: (String) -> Unit
) {
    val notificaciones by viewModel.notificaciones.collectAsState()
    val loading by viewModel.loading.collectAsState()
    val error by viewModel.error.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            error != null -> Text(
                text = error!!,
                modifier = Modifier.align(Alignment.Center),
                color = MaterialTheme.colorScheme.error
            )
            notificaciones.isEmpty() -> Text("No tienes notificaciones.", modifier = Modifier.align(Alignment.Center))
            else -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(notificaciones) { notificacion ->
                        NotificacionCard(notificacion = notificacion) {
                            viewModel.marcarComoLeida(notificacion.id)
                            onNotificacionClick(notificacion.autoId)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificacionCard(notificacion: Notificacion, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (notificacion.leida) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "¡Nuevo auto que podría interesarte!",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (notificacion.leida) FontWeight.Normal else FontWeight.Bold
            )
            Text(text = "${notificacion.marca} ${notificacion.modelo}")
            Text(text = "Precio: $${notificacion.precio}", style = MaterialTheme.typography.bodyMedium)
        }
    }
}
