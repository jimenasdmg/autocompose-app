package com.example.autocomposeapp.ui.vendedor.catalogo

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage

@Composable
fun PublicarAutoScreen(
    vendedorId: String,
    autoId: String,
    onPublicacionExitosa: () -> Unit,
    onAutoEliminado: () -> Unit,
    viewModel: PublicarAutoViewModel = viewModel()
) {
    LaunchedEffect(autoId) {
        if (autoId != "new") {
            viewModel.cargarAutoParaEditar(autoId)
        }
    }

    val marca by viewModel.marca.collectAsState()
    val modelo by viewModel.modelo.collectAsState()
    val version by viewModel.version.collectAsState()
    val anio by viewModel.anio.collectAsState()
    val color by viewModel.color.collectAsState()
    val kilometraje by viewModel.kilometraje.collectAsState()
    val transmision by viewModel.transmision.collectAsState()
    val equipamiento by viewModel.equipamiento.collectAsState()
    val sistemaAsistencia by viewModel.sistemaAsistencia.collectAsState()
    val propietarios by viewModel.propietarios.collectAsState()
    val precio by viewModel.precio.collectAsState()
    val ubicacion by viewModel.ubicacion.collectAsState()
    val descripcion by viewModel.descripcion.collectAsState()
    val imageUris by viewModel.imageUris.collectAsState()
    val error by viewModel.error.collectAsState()
    val loading by viewModel.loading.collectAsState()

    val showDeleteDialog = remember { mutableStateOf(false) } 

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents(),
        onResult = { uris -> viewModel.onImageUrisChange(uris) }
    )

    if (showDeleteDialog.value) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog.value = false },
            title = { Text("Confirmar Eliminación") },
            text = { Text("¿Estás seguro de que quieres eliminar esta publicación? Esta acción no se puede deshacer.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.eliminarAuto(autoId, onAutoEliminado)
                        showDeleteDialog.value = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                Button(onClick = { showDeleteDialog.value = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Scaffold(
        content = {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(it)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val title = if (autoId == "new") "Publicar un Auto Nuevo" else "Editar Auto"
                Text(title, style = MaterialTheme.typography.headlineMedium)
                Spacer(modifier = Modifier.height(16.dp))

                if (error != null) {
                    Text(text = error!!, color = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(4.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Button(onClick = { imagePickerLauncher.launch("image/*") }) {
                            Text("Seleccionar Fotos")
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            items(imageUris) { uri ->
                                AsyncImage(
                                    model = uri,
                                    contentDescription = null,
                                    modifier = Modifier.size(100.dp),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))

                Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(4.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Detalles del Vehículo", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(value = marca, onValueChange = viewModel::onMarcaChange, label = { Text("Marca") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = modelo, onValueChange = viewModel::onModeloChange, label = { Text("Modelo") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = version, onValueChange = viewModel::onVersionChange, label = { Text("Versión") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = anio, onValueChange = viewModel::onAnioChange, label = { Text("Año") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = color, onValueChange = viewModel::onColorChange, label = { Text("Color") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = kilometraje, onValueChange = viewModel::onKilometrajeChange, label = { Text("Kilometraje") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))

                Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(4.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Especificaciones Técnicas", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(value = transmision, onValueChange = viewModel::onTransmisionChange, label = { Text("Transmisión") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = equipamiento, onValueChange = viewModel::onEquipamientoChange, label = { Text("Equipamiento") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = sistemaAsistencia, onValueChange = viewModel::onSistemaAsistenciaChange, label = { Text("Sistema de Asistencia") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = propietarios, onValueChange = viewModel::onPropietariosChange, label = { Text("Propietarios") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))

                Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(4.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Precio, Ubicación y Descripción", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(value = precio, onValueChange = viewModel::onPrecioChange, label = { Text("Precio") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = ubicacion, onValueChange = viewModel::onUbicacionChange, label = { Text("Ubicación") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = descripcion, onValueChange = viewModel::onDescripcionChange, label = { Text("Descripción") }, modifier = Modifier.fillMaxWidth())
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))

                if (loading) {
                    CircularProgressIndicator()
                } else {
                    Button(
                        onClick = { viewModel.publicarAuto(vendedorId, autoId, onPublicacionExitosa) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(if (autoId == "new") "Publicar Auto" else "Guardar Cambios")
                    }
                    
                    if (autoId != "new") {
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { showDeleteDialog.value = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                        ) {
                            Text("Eliminar Auto")
                        }
                    }
                }
            }
        }
    )
}