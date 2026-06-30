
package com.example.autocomposeapp.data.model

import com.google.firebase.Timestamp

data class Mensaje(
    val id: String = "",
    val emisorId: String = "",
    val texto: String = "",
    val timestamp: Timestamp = Timestamp.now()
)
