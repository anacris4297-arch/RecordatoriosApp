package com.example.recordatoriosapp

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// Estados de autenticacion
data class AuthUiState(
    val uid: String? = null,
    val cargando: Boolean = true,
    val error: String? = null
)

class AuthViewModel : ViewModel() {

    private val repositorio = AuthRepository()

    private val _estado = MutableStateFlow(AuthUiState())
    val estado: StateFlow<AuthUiState> = _estado.asStateFlow()

    // Observa los cambios de sesion
    private val dejarDeObservar = repositorio.observarSesion { uid ->
        _estado.update {
            it.copy(uid = uid, cargando = false, error = null)
        }
    }

    // Registra un nuevo usuario
    fun registrar(correo: String, contrasena: String) {

        if (_estado.value.cargando) return

        if (correo.isBlank() || contrasena.isBlank()) {
            _estado.update {
                it.copy(error = "Completa todos los campos")
            }
            return
        }

        if (contrasena.length < 6) {
            _estado.update {
                it.copy(error = "La contraseña debe tener al menos 6 caracteres")
            }
            return
        }

        _estado.update {
            it.copy(cargando = true, error = null)
        }

        repositorio.registrar(correo.trim(), contrasena) { exito, error ->
            _estado.update {
                it.copy(
                    cargando = false,
                    uid = repositorio.obtenerUid(),
                    error = if (exito) null else error
                )
            }
        }
    }

    // Inicia sesion
    fun iniciarSesion(correo: String, contrasena: String) {

        if (_estado.value.cargando) return

        if (correo.isBlank() || contrasena.isBlank()) {
            _estado.update {
                it.copy(error = "Completa todos los campos")
            }
            return
        }

        _estado.update {
            it.copy(cargando = true, error = null)
        }

        repositorio.iniciarSesion(correo.trim(), contrasena) { exito, error ->
            _estado.update {
                it.copy(
                    cargando = false,
                    uid = repositorio.obtenerUid(),
                    error = if (exito) null else error
                )
            }
        }
    }

    // Cierra la sesion
    fun cerrarSesion() {
        repositorio.cerrarSesion()
        _estado.value = AuthUiState(cargando = false)
    }

    // Elimina el mensaje de error
    fun limpiarError() {
        _estado.update {
            it.copy(error = null)
        }
    }

    // Libera el observador de autenticacion
    override fun onCleared() {
        dejarDeObservar()
        super.onCleared()
    }
}