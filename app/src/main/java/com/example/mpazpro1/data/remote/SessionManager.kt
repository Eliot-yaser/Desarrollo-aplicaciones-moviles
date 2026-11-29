package com.example.mpazpro1.data.remote

object SessionManager {

    @Volatile
    private var token: String? = null

    fun guardarToken(nuevoToken: String) {
        token = nuevoToken
    }

    fun obtenerToken(): String? {
        return token
    }

    fun obtenerAuthorization(): String? {
        return token?.let { "Bearer $it" }
    }

    fun tieneSesion(): Boolean {
        return !token.isNullOrBlank()
    }

    fun cerrarSesion() {
        token = null
    }
}