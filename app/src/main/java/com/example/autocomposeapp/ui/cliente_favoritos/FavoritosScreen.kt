package com.example.autocomposeapp.ui.cliente_favoritos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.autocomposeapp.ui.home_cliente.AutoCard
import com.example.autocomposeapp.viewmodel.FavoritosViewModel

@Composable
fun FavoritosScreen(
    onAutoClick: (String) -> Unit,
    viewModel: FavoritosViewModel = viewModel()
) {
    val favoritos by viewModel.favoritos.collectAsState()
    val loading by viewModel.loading.collectAsState()
    val error by viewModel.error.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.cargarFavoritos()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            error != null -> Text(text = error!!, modifier = Modifier.align(Alignment.Center))
            favoritos.isEmpty() -> Text(text = "Aún no has añadido autos a favoritos.", modifier = Modifier.align(Alignment.Center))
            else -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(favoritos) {
                        auto ->
                        AutoCard(auto = auto) {
                            android.util.Log.d(
                                "AUTO_CLICK",
                                "ID = ${auto.id} | MARCA = ${auto.marca} | MODELO = ${auto.modelo}"
                            )
                            onAutoClick(auto.id)
                        }
                    }
                }
            }
        }
    }
}
