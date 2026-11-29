package com.example.mpazpro1.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

// Datos enviados al iniciar sesion
data class LoginRequest(
    val username: String,
    val clave: String
)

// Datos del usuario autenticado
data class UsuarioApi(
    val id: Long,
    val nombre: String,
    val username: String,
    val rol: String
)

// Respuesta del nuevo inicio de sesion
data class LoginResponse(
    val id: Long,
    val nombre: String,
    val username: String,
    val rol: String,
    val token: String,
    val tipoToken: String,
    val expiraEn: Long
)

interface AuthApi {

    // Iniciar sesion y obtener token
    @POST("api/auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>

    // Consultar usuario autenticado
    @GET("api/auth/me")
    suspend fun obtenerUsuario(
        @Header("Authorization") authorization: String
    ): Response<UsuarioApi>

    // Cerrar sesion e invalidar token
    @POST("api/auth/logout")
    suspend fun logout(
        @Header("Authorization") authorization: String
    ): Response<Unit>
}