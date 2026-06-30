package com.example.autocomposeapp.ui.home_cliente

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.autocomposeapp.data.model.Auto
import com.example.autocomposeapp.viewmodel.AlertasClienteViewModel
import com.example.autocomposeapp.viewmodel.ClienteCatalogoViewModel
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

@Composable
fun HomeClienteScreen(
    userId: String,
    onAutoClick: (String) -> Unit,
    clienteCatalogoViewModel: ClienteCatalogoViewModel = viewModel(),
    alertasClienteViewModel: AlertasClienteViewModel = viewModel()
) {
    val autos by clienteCatalogoViewModel.autos.collectAsState()
    val loading by clienteCatalogoViewModel.loading.collectAsState()
    val error by clienteCatalogoViewModel.error.collectAsState()
    val filtros by clienteCatalogoViewModel.filtros.collectAsState()
    val alertaGuardada by clienteCatalogoViewModel.alertaGuardada.collectAsState()
    val mostrarAlerta = alertasClienteViewModel.mostrarAlerta

    var mostrarFiltros by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(userId) {
    }

    LaunchedEffect(alertaGuardada, error) {
        if (alertaGuardada) {
            scope.launch { snackbarHostState.showSnackbar("¡Alerta guardada con éxito!") }
            clienteCatalogoViewModel.resetAlertaGuardada()
        }
        error?.let {
            if (it.contains("alerta")) {
                scope.launch { snackbarHostState.showSnackbar("Error: $it") }
            }
        }
    }

    if (mostrarAlerta) {
        AlertDialog(
            onDismissRequest = { alertasClienteViewModel.cerrarAlerta() },
            title = { Text("¡Nuevo auto disponible!") },
            text = { Text("Hay un auto que coincide con tu búsqueda reciente.") },
            confirmButton = {
                Button(onClick = { alertasClienteViewModel.cerrarAlerta() }) {
                    Text("Ver")
                }
            }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = { mostrarFiltros = true }) {
                Icon(Icons.Default.FilterList, contentDescription = "Filtrar")
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            when {
                loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                error != null -> Text(text = error.orEmpty(), modifier = Modifier.align(Alignment.Center))
                autos.isEmpty() && !loading -> Text(text = "No se encontraron autos.", modifier = Modifier.align(Alignment.Center))
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(autos) { auto ->
                            AutoCard(auto = auto) {
                                android.util.Log.d(
                                    "AUTO_CLICK",
                                    "ID ENVIADO = ${auto.id} | MARCA = ${auto.marca}"
                                )
                                onAutoClick(auto.id)
                            }
                        }
                    }
                }
            }

            if (mostrarFiltros) {
                FiltrosBottomSheet(
                    filtrosActuales = filtros,
                    onDismiss = { mostrarFiltros = false },
                    onAplicarFiltros = {
                        nuevosFiltros ->
                        clienteCatalogoViewModel.onFiltroChange(nuevosFiltros)
                        clienteCatalogoViewModel.aplicarFiltros()
                    },
                    onGuardarAlerta = {
                        nuevosFiltros ->
                        clienteCatalogoViewModel.guardarAlerta(nuevosFiltros)
                    }
                )
            }
        }
    }
}

@Composable
fun AutoCard(auto: Auto, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column {
            AsyncImage(
                model = auto.imageUrls.firstOrNull(),
                contentDescription = "Imagen de ${auto.marca} ${auto.modelo}",
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f),
                contentScale = ContentScale.Crop
            )
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "${auto.marca} ${auto.modelo}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))

                val formattedPrice = NumberFormat.getCurrencyInstance(Locale.US).apply {
                    maximumFractionDigits = 0
                }.format(auto.precio)

                Text(
                    text = formattedPrice,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = auto.ubicacion,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
