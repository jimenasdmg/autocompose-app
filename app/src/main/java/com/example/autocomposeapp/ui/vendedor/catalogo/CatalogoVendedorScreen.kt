
package com.example.autocomposeapp.ui.vendedor.catalogo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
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
import com.example.autocomposeapp.viewmodel.CatalogoVendedorViewModel

@Composable
fun CatalogoVendedorScreen(
    onPublicarClick: () -> Unit,
    onAutoClick: (String) -> Unit,
    viewModel: CatalogoVendedorViewModel = viewModel()
) {
    val autos by viewModel.autos.collectAsState()
    val loading by viewModel.loading.collectAsState()
    val error by viewModel.error.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.cargarMisAutos()
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onPublicarClick) {
                Icon(Icons.Default.Add, contentDescription = "Publicar Auto")
            }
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
                autos.isEmpty() -> Text(text = "Aún no has publicado ningún auto.", modifier = Modifier.align(Alignment.Center))
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(autos) {
                            auto ->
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
        }
    }
}
