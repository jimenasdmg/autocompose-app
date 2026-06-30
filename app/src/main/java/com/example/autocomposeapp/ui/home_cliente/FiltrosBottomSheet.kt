package com.example.autocomposeapp.ui.home_cliente

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.autocomposeapp.viewmodel.Filtros

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FiltrosBottomSheet(
    filtrosActuales: Filtros,
    onDismiss: () -> Unit,
    onAplicarFiltros: (Filtros) -> Unit,
    onGuardarAlerta: (Filtros) -> Unit
) {
    val sheetState = rememberModalBottomSheetState()
    var filtrosTemporales by remember { mutableStateOf(filtrosActuales) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text("Filtrar Búsqueda", style = androidx.compose.material3.MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = filtrosTemporales.marca,
                onValueChange = { filtrosTemporales = filtrosTemporales.copy(marca = it) },
                label = { Text("Marca") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = filtrosTemporales.precioMin,
                onValueChange = { filtrosTemporales = filtrosTemporales.copy(precioMin = it) },
                label = { Text("Precio Mínimo") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = filtrosTemporales.precioMax,
                onValueChange = { filtrosTemporales = filtrosTemporales.copy(precioMax = it) },
                label = { Text("Precio Máximo") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(24.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { 
                        onGuardarAlerta(filtrosTemporales)
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Crear Alerta")
                }
                Spacer(modifier = Modifier.width(16.dp))
                Button(
                    onClick = {
                        onAplicarFiltros(filtrosTemporales)
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Aplicar Filtros")
                }
            }
        }
    }
}