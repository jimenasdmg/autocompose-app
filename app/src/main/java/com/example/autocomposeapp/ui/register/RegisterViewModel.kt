package com.example.autocomposeapp.ui.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class RegisterViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private val _name = MutableStateFlow("")
    val name = _name.asStateFlow()

    private val _email = MutableStateFlow("")
    val email = _email.asStateFlow()

    private val _password = MutableStateFlow("")
    val password = _password.asStateFlow()

    private val _confirmPassword = MutableStateFlow("")
    val confirmPassword = _confirmPassword.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage = _errorMessage.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    fun onNameChange(value: String) { _name.value = value }
    fun onEmailChange(value: String) { _email.value = value }
    fun onPasswordChange(value: String) { _password.value = value }
    fun onConfirmPasswordChange(value: String) { _confirmPassword.value = value }

    fun register(role: String, onRegisterSuccess: () -> Unit) {
        if (_name.value.isBlank() || _email.value.isBlank() || _password.value.isBlank()) {
            _errorMessage.value = "Todos los campos son obligatorios"
            return
        }

        if (_password.value != _confirmPassword.value) {
            _errorMessage.value = "Las contraseñas no coinciden"
            return
        }

        if (_password.value.length < 6) {
            _errorMessage.value = "La contraseña debe tener al menos 6 caracteres"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                val authResult = auth.createUserWithEmailAndPassword(_email.value, _password.value).await()
                val uid = authResult.user?.uid

                if (uid == null) {
                    _errorMessage.value = "No se pudo crear el usuario."
                    _isLoading.value = false
                    return@launch
                }

                val userData = hashMapOf(
                    "name" to _name.value,
                    "email" to _email.value,
                    "role" to role,
                    "createdAt" to FieldValue.serverTimestamp()
                )

                db.collection("users").document(uid).set(userData).await()
                
                onRegisterSuccess()

            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Error desconocido durante el registro"
            } finally {
                _isLoading.value = false
            }
        }
    }
}
