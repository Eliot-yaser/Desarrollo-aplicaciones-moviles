package com.example.mpazpro1.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mpazpro1.data.local.Usuario
import com.example.mpazpro1.data.repository.UsuarioRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException

class LoginViewModel(
    private val repository: UsuarioRepository
) : ViewModel() {

    private val _usuarioLogueado =
        MutableStateFlow<Usuario?>(null)

    val usuarioLogueado: StateFlow<Usuario?> =
        _usuarioLogueado.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)

    val error: StateFlow<String?> =
        _error.asStateFlow()

    private var operacion: Job? = null

    fun login(username: String, clave: String) {

        if (operacion?.isActive == true) {
            return
        }

        if (username.isBlank() || clave.isBlank()) {
            _error.value = "Escribe tu usuario y tu contraseña"
            return
        }

        operacion = viewModelScope.launch {

            _error.value = null
            _usuarioLogueado.value = null

            try {

                val usuario = repository.login(username, clave)

                if (usuario != null) {
                    _usuarioLogueado.value = usuario
                } else {
                    _error.value =
                        "Usuario o contraseña incorrectos"
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: IOException) {
                _error.value =
                    "No se pudo conectar con el servidor"

            } catch (e: Exception) {
                _error.value =
                    "Error al iniciar sesión. Intenta nuevamente"
            }
        }
    }

    fun limpiarError() {
        _error.value = null
    }

    fun cerrarSesion() {

        operacion?.cancel()

        _usuarioLogueado.value = null
        _error.value = null

        operacion = viewModelScope.launch {

            try {
                repository.cerrarSesion()

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                // El repositorio elimina el token local
                // incluso si el servidor no responde.
            }
        }
    }
}