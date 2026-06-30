package com.example.autocomposeapp.data.repository

import com.example.autocomposeapp.api.RetrofitClient
import com.example.autocomposeapp.data.model.Auto

class AutoApiRepository {

    suspend fun obtenerAutos(): List<Auto> {
        return RetrofitClient.api.obtenerAutos().map { response ->
            Auto(
                id = response.id,
                vendedorId = response.vendedorId,
                marca = response.marca,
                modelo = response.modelo,
                version = response.version,
                anio = response.anio,
                color = response.color,
                kilometraje = response.kilometraje,
                transmision = response.transmision,
                equipamiento = response.equipamiento,
                sistemaAsistencia = response.sistemaAsistencia,
                propietarios = response.propietarios,
                precio = response.precio,
                ubicacion = response.ubicacion,
                descripcion = response.descripcion,
                imageUrls = response.imageUrls
            )
        }
    }
}