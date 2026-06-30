package com.example.autocomposeapp.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class LoginViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private val _email = MutableStateFlow("")
    val email = _email.asStateFlow()

    private val _password = MutableStateFlow("")
    val password = _password.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage = _errorMessage.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    fun onEmailChange(value: String) {
        _email.value = value
    }

    fun onPasswordChange(value: String) {
        _password.value = value
    }

    fun login(onSuccess: (role: String) -> Unit) {
        if (_email.value.isBlank() || _password.value.isBlank()) {
            _errorMessage.value = "Correo y contraseña son obligatorios"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val authResult = auth.signInWithEmailAndPassword(_email.value, _password.value).await()
                val uid = authResult.user?.uid

                if (uid == null) {
                    _errorMessage.value = "No se pudo obtener el ID del usuario."
                    auth.signOut() // Asegurarse de cerrar la sesión si algo sale mal
                    _isLoading.value = false
                    return@launch
                }

                val userDoc = db.collection("users").document(uid).get().await()

                if (userDoc != null && userDoc.exists()) {
                    val role = userDoc.getString("role")
                    if (role != null) {
                        onSuccess(role)
                    } else {
                        _errorMessage.value = "El usuario no tiene un rol asignado."
                        auth.signOut()
                    }
                } else {
                    _errorMessage.value = "No se encontraron datos para este usuario."
                    auth.signOut()
                }

            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Credenciales incorrectas o error de red"
            } finally {
                _isLoading.value = false
            }
        }
    }
}
