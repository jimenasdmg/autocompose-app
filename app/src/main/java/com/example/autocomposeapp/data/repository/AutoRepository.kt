package com.example.autocomposeapp.data.repository

import com.example.autocomposeapp.data.model.Auto
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class AutoRepository {

    private val db = FirebaseFirestore.getInstance()
    private val autosRef = db.collection("autos")

    suspend fun publicarAuto(auto: Auto) {
        autosRef.add(auto).await()
    }

    suspend fun obtenerAutosPorVendedor(vendedorId: String): List<Auto> {
        return autosRef
            .whereEqualTo("vendedorId", vendedorId)
            .get()
            .await()
            .toObjects(Auto::class.java)
    }
    
    fun obtenerAutosPorVendedor(
        vendedorId: String,
        onSuccess: (List<Auto>) -> Unit,
        onError: (String) -> Unit
    ) {
        db.collection("autos")
            .whereEqualTo("vendedorId", vendedorId)
            .get()
            .addOnSuccessListener { result ->
                val autos = result.toObjects(Auto::class.java)
                onSuccess(autos)
            }
            .addOnFailureListener {
                onError(it.message ?: "Error al cargar autos")
            }
    }

    fun escucharAutos(onNuevoAuto: (Auto) -> Unit) {
        FirebaseFirestore.getInstance()
            .collection("autos")
            .addSnapshotListener { snapshots, _ ->
                snapshots?.documentChanges?.forEach { change ->
                    if (change.type == DocumentChange.Type.ADDED) {
                        val auto = change.document.toObject(Auto::class.java)
                        onNuevoAuto(auto)
                    }
                }
            }
    }
}