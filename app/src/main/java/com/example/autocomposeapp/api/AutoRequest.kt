package com.example.autocomposeapp.api

data class AutoRequest(
    val vendedorId: String,
    val marca: String,
    val modelo: String,
    val version: String,
    val anio: Int,
    val color: String,
    val kilometraje: Int,
    val transmision: String,
    val equipamiento: String,
    val sistemaAsistencia: String,
    val propietarios: Int,
    val precio: Double,
    val ubicacion: String,
    val descripcion: String,
    val imageUrls: List<String>
)