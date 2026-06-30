package com.example.autocomposeapp.api

data class AutoResponse(
    val id: String = "",
    val vendedorId: String = "",
    val marca: String = "",
    val modelo: String = "",
    val version: String = "",
    val anio: Int = 0,
    val color: String = "",
    val kilometraje: Int = 0,
    val transmision: String = "",
    val equipamiento: String = "",
    val sistemaAsistencia: String = "",
    val propietarios: Int = 0,
    val precio: Double = 0.0,
    val ubicacion: String = "",
    val descripcion: String = "",
    val imageUrls: List<String> = emptyList()
)