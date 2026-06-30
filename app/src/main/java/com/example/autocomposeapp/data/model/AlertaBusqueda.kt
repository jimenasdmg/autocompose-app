package com.example.autocomposeapp.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties

@IgnoreExtraProperties
data class AlertaBusqueda(
    @DocumentId
    val id: String = "",
    val userId: String = "",
    val marca: String = "",
    val modelo: String = "",
    val precioMax: Int = 0,
    val anioMin: Int = 0,
    val creadaEn: Timestamp? = null
)