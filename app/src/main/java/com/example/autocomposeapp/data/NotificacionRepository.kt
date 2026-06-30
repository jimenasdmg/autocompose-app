package com.example.autocomposeapp.data

import com.example.autocomposeapp.data.model.Notificacion
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class NotificacionRepository {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    fun getNotificaciones(): Flow<List<Notificacion>> = callbackFlow {
        val userId = auth.currentUser?.uid ?: run {
            close(IllegalStateException("User not logged in"))
            return@callbackFlow
        }

        val listener = db.collection("notificaciones")
            .whereEqualTo("userId", userId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    close(e)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val notificaciones = snapshot.toObjects(Notificacion::class.java)
                    trySend(notificaciones).isSuccess
                }
            }

        awaitClose { listener.remove() }
    }

    suspend fun marcarComoLeida(notificacionId: String) {
        db.collection("notificaciones").document(notificacionId).update("leida", true).await()
    }
}
