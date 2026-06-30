package com.example.autocomposeapp.ui.cliente_alertas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.autocomposeapp.data.model.AlertaBusqueda
import com.example.autocomposeapp.viewmodel.AlertasClienteViewModel
import java.text.NumberFormat

@Composable
fun AlertasClienteScreen(
    viewModel: AlertasClienteViewModel = viewModel()
) {
    LaunchedEffect(Unit) {
        viewModel.cargarAlertasDelUsuario()
    }

    val alertas by viewModel.alertas.collectAsState()
    val loading by viewModel.loading.collectAsState()
    val error by viewModel.error.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        when {
            loading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            error != null -> {
                Text(
                    text = error ?: "Ha ocurrido un error inesperado",
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
            }

            alertas.isEmpty() && !loading -> {
                Text(
                    text = "No has guardado ninguna alerta.",
                    modifier = Modifier.align(Alignment.Center),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(alertas, key = { it.id }) { alerta ->
                        AlertaCard(
                            alerta = alerta,
                            onDelete = { viewModel.eliminarAlerta(alerta.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AlertaCard(alerta: AlertaBusqueda, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val title = when {
                    alerta.marca.isNotBlank() && alerta.modelo.isNotBlank() -> "${alerta.marca} ${alerta.modelo}"
                    alerta.marca.isNotBlank() -> "Cualquier ${alerta.marca}"
                    alerta.modelo.isNotBlank() -> "Cualquier modelo ${alerta.modelo}"
                    else -> "Cualquier auto"
                }

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Eliminar alerta")
                }
            }

            val descriptionParts = mutableListOf<String>()
            if (alerta.precioMax > 0) {
                val formattedPrice = NumberFormat.getCurrencyInstance().apply {
                    maximumFractionDigits = 0
                }.format(alerta.precioMax)
                descriptionParts.add("Hasta $formattedPrice")
            }
            if (alerta.anioMin > 0) {
                descriptionParts.add("Año desde ${alerta.anioMin}")
            }

            if (descriptionParts.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = descriptionParts.joinToString(" • "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
