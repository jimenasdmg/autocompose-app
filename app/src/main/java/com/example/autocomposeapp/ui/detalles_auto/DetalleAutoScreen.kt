package com.example.autocomposeapp.ui.detalles_auto

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.autocomposeapp.data.model.Auto
import com.example.autocomposeapp.viewmodel.DetalleAutoViewModel
import com.google.firebase.auth.FirebaseAuth
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun DetalleAutoScreen(
    autoId: String?,
    viewModel: DetalleAutoViewModel = viewModel(),
    onNavigateBack: () -> Unit,
    onContactar: (clienteId: String, vendedorId: String, autoId: String) -> Unit
) {
    LaunchedEffect(autoId) {
        autoId?.let { viewModel.cargarAuto(it) }
    }

    val auto by viewModel.auto.collectAsState()
    val isFavorito by viewModel.isFavorito.collectAsState()
    val loading by viewModel.loading.collectAsState()
    val error by viewModel.error.collectAsState()
    val currentUser = FirebaseAuth.getInstance().currentUser

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(auto?.let { "${it.marca} ${it.modelo}" } ?: "Detalle del Auto") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    if (currentUser != null && auto?.vendedorId != currentUser.uid) {
                        IconButton(onClick = { viewModel.toggleFavorito() }) {
                            Icon(
                                imageVector = if (isFavorito) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = "Favorito",
                                tint = if (isFavorito) Color.Red else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                error != null -> Text(text = error!!, modifier = Modifier.align(Alignment.Center))
                auto == null -> Text(text = "Auto no encontrado.", modifier = Modifier.align(Alignment.Center))
                else -> {
                    auto?.let { autoDetalle ->
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                        ) {
                            val pagerState = rememberPagerState { autoDetalle.imageUrls.size.coerceAtLeast(1) }
                            if (autoDetalle.imageUrls.isNotEmpty()) {
                                HorizontalPager(
                                    state = pagerState,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(16f / 9f)
                                ) { page ->
                                    AsyncImage(
                                        model = autoDetalle.imageUrls[page],
                                        contentDescription = "Imagen del auto",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }

                            Column(modifier = Modifier.padding(16.dp)) {
                                val formattedPrice = NumberFormat.getCurrencyInstance(Locale.US).apply {
                                    maximumFractionDigits = 0
                                }.format(autoDetalle.precio)

                                Text(
                                    text = formattedPrice,
                                    style = MaterialTheme.typography.headlineLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(text = autoDetalle.descripcion, style = MaterialTheme.typography.bodyLarge)
                                Spacer(modifier = Modifier.height(24.dp))
                                HorizontalDivider()
                                Spacer(modifier = Modifier.height(16.dp))

                                Text("Especificaciones", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(16.dp))

                                SpecRow("Marca", autoDetalle.marca)
                                SpecRow("Modelo", autoDetalle.modelo)
                                SpecRow("Versión", autoDetalle.version)
                                SpecRow("Año", autoDetalle.anio.toString())
                                SpecRow("Color", autoDetalle.color)
                                SpecRow("Kilometraje", "${autoDetalle.kilometraje} km")
                                SpecRow("Transmisión", autoDetalle.transmision)
                                SpecRow("Equipamiento", autoDetalle.equipamiento)
                                SpecRow("Asistencia", autoDetalle.sistemaAsistencia)
                                SpecRow("Dueños Anteriores", autoDetalle.propietarios.toString())
                                SpecRow("Ubicación", autoDetalle.ubicacion)

                                Spacer(modifier = Modifier.height(32.dp))

                                if (currentUser != null && autoDetalle.vendedorId != currentUser.uid) {
                                    Button(
                                        onClick = {
                                            onContactar(currentUser.uid, autoDetalle.vendedorId, autoDetalle.id)
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Contactar al Vendedor")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpecRow(label: String, value: String) {
    if (value.isNotBlank()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
        }
    }
}
