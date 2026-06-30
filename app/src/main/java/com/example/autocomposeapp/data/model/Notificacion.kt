package com.example.autocomposeapp.data.model

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class Notificacion(
    @DocumentId
    val id: String = "",
    val userId: String = "",
    val autoId: String = "",
    val marca: String = "",
    val modelo: String = "",
    val precio: Double = 0.0,
    val leida: Boolean = false,
    @ServerTimestamp
    val createdAt: Date? = null
)
