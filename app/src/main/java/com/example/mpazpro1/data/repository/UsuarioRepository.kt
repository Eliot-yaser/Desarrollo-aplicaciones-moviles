package com.example.mpazpro1.data.repository

import com.example.mpazpro1.data.local.Usuario
import com.example.mpazpro1.data.local.UsuarioDao
import com.example.mpazpro1.data.remote.LoginRequest
import com.example.mpazpro1.data.remote.RetrofitClient
import com.example.mpazpro1.data.remote.SessionManager
import com.example.mpazpro1.domain.Roles

class UsuarioRepository(private val usuarioDao: UsuarioDao) {

    suspend fun login(username: String, clave: String): Usuario? {

        SessionManager.cerrarSesion()

        val respuesta = RetrofitClient.authApi.login(
            LoginRequest(
                username = username.trim(),
                clave = clave
            )
        )

        if (respuesta.code() == 401) {
            return null
        }

        if (!respuesta.isSuccessful) {
            throw IllegalStateException(
                "Error del servidor: ${respuesta.code()}"
            )
        }

        val usuario = respuesta.body()
            ?: throw IllegalStateException("Respuesta vacia")

        require(usuario.id in 1L..Int.MAX_VALUE.toLong())

        require(usuario.rol in setOf(
            Roles.ESTUDIANTE,
            Roles.DOCENTE,
            Roles.UTP
        ))

        require(usuario.token.isNotBlank())

        SessionManager.guardarToken(usuario.token)

        return Usuario(
            id = usuario.id.toInt(),
            nombre = usuario.nombre,
            username = usuario.username,
            clave = "",
            rol = usuario.rol
        )
    }

    suspend fun cerrarSesion() {

        val authorization =
            SessionManager.obtenerAuthorization()

        try {
            if (authorization != null) {
                val respuesta = RetrofitClient.authApi
                    .logout(authorization)

                if (!respuesta.isSuccessful &&
                    respuesta.code() != 401) {

                    throw IllegalStateException(
                        "Error al cerrar sesion"
                    )
                }
            }
        } finally {
            SessionManager.cerrarSesion()
        }
    }

    suspend fun existeUsername(username: String): Boolean {
        return usuarioDao.contarPorUsername(username.trim()) > 0
    }

    suspend fun registrarEstudiante(
        nombre: String,
        username: String,
        clave: String
    ) {
        throw IllegalStateException(
            "El registro de usuarios no está habilitado en esta versión."
        )
    }
}