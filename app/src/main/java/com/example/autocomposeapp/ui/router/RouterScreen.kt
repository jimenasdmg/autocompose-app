package com.example.autocomposeapp.ui.router

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun RouterScreen(navController: NavController) {
    val user = FirebaseAuth.getInstance().currentUser

    LaunchedEffect(Unit) {
        if (user == null) {
            navController.navigate("role") {
                popUpTo("router") { inclusive = true }
            }
        } else {
            FirebaseFirestore.getInstance()
                .collection("users")
                .document(user.uid)
                .get()
                .addOnSuccessListener { doc ->
                    val rol = doc.getString("rol")
                    val destino = when (rol) {
                        "cliente" -> "cliente_main"
                        "vendedor" -> "vendedor"
                        else -> "role"
                    }

                    navController.navigate(destino) {
                        popUpTo("router") { inclusive = true }
                    }
                }
        }
    }
}
