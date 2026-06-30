package com.example.autocomposeapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class AuthState {
    object Loading : AuthState()
    object NoAuth : AuthState()
    data class Authenticated(val rol: String) : AuthState()
}

class MainViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private val _authState = MutableStateFlow<AuthState>(AuthState.Loading)
    val authState = _authState.asStateFlow()

    init {
        _authState.value = AuthState.Loading
        checkAuth()
    }

    fun checkAuth() {
        val user = auth.currentUser
        if (user == null) {
            _authState.value = AuthState.NoAuth
            return
        }

        db.collection("users").document(user.uid).get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    val rol = doc.getString("role")
                    if (!rol.isNullOrBlank()) {
                        _authState.value = AuthState.Authenticated(rol)
                    } else {
                        retryOnce(user.uid)
                    }
                } else {
                    retryOnce(user.uid)
                }
            }
            .addOnFailureListener {
                 _authState.value = AuthState.NoAuth
            }
    }

    private fun retryOnce(uid: String) {
        viewModelScope.launch {
            delay(700)
            db.collection("users").document(uid).get()
                .addOnSuccessListener { doc ->
                    if (doc.exists()) {
                        val rol = doc.getString("role")
                        if (!rol.isNullOrBlank()) {
                            _authState.value = AuthState.Authenticated(rol)
                        } else {
                            _authState.value = AuthState.NoAuth
                        }
                    } else {
                        _authState.value = AuthState.NoAuth
                    }
                }
                .addOnFailureListener {
                    _authState.value = AuthState.NoAuth
                }
        }
    }
    fun signOut() {
        auth.signOut()
        _authState.value = AuthState.NoAuth
    }
}