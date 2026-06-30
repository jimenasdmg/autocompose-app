package com.example.autocomposeapp.ui.cliente_detalle

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
import com.example.autocomposeapp.viewmodel.DetalleAutoViewModel

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun DetalleAutoScreen(
    autoId: String,
    viewModel: DetalleAutoViewModel = viewModel(),
    onContactarClick: (String) -> Unit
) {
    LaunchedEffect(autoId) {
        viewModel.cargarAuto(autoId)
    }

    val auto by viewModel.auto.collectAsState()
    val isFavorito by viewModel.isFavorito.collectAsState()
    val loading by viewModel.loading.collectAsState()
    val error by viewModel.error.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(auto?.let { "${it.marca} ${it.modelo}" } ?: "Detalle del Auto") },
                actions = {
                    IconButton(onClick = { viewModel.toggleFavorito() }) {
                        Icon(
                            imageVector = if (isFavorito) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Marcar como favorito",
                            tint = if (isFavorito) Color.Red else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            )
        }
    ) {
        paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                error != null -> Text(text = error!!, modifier = Modifier.align(Alignment.Center))
                auto != null -> {
                    val currentAuto = auto!!
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        val pagerState = rememberPagerState { currentAuto.imageUrls.size }
                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                        ) { page ->
                            AsyncImage(
                                model = currentAuto.imageUrls[page],
                                contentDescription = "Imagen del auto ${page + 1}",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(currentAuto.version, style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Precio: $${currentAuto.precio}", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(16.dp))

                            Text("Especificaciones", style = MaterialTheme.typography.titleLarge)
                            Text("Año: ${currentAuto.anio}")
                            Text("Kilometraje: ${currentAuto.kilometraje} km")
                            Text("Transmisión: ${currentAuto.transmision}")
                            Text("Ubicación: ${currentAuto.ubicacion}")
                            Spacer(modifier = Modifier.height(16.dp))

                            Text("Descripción", style = MaterialTheme.typography.titleLarge)
                            Text(currentAuto.descripcion)
                            Spacer(modifier = Modifier.height(16.dp))

                            Button(
                                onClick = { onContactarClick(currentAuto.vendedorId) },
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