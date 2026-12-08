package com.example.mpazpro1.data.remote

import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.*

// Recurso recibido desde Spring Boot
data class RecursoRemoto(
    val id: Long,
    val titulo: String,
    val descripcion: String,
    val asignaturaId: Int,
    val autorId: Long,
    val autorNombre: String,
    val estado: String,
    val observacionUtp: String,
    val fechaCreacion: Long,
    val nombreArchivo: String,
    val unidad: String? = null
)

// Solicitud de revision UTP
data class RevisionRequest(
    val aprobar: Boolean,
    val observacion: String
)

interface RecursoApi {

    // ==========================================
    // DOCENTE
    // ==========================================

    // Cargar material educativo
    @Multipart
    @POST("api/docente/recursos")
    suspend fun crearDocente(
        @Part("titulo") titulo: RequestBody,
        @Part("descripcion") descripcion: RequestBody,
        @Part("asignaturaId") asignaturaId: RequestBody,
        @Part archivo: MultipartBody.Part,
        @Part("unidad") unidad: RequestBody? = null
    ): Response<RecursoRemoto>

    // Consultar sus propios materiales
    @GET("api/docente/recursos")
    suspend fun misRecursos(): Response<List<RecursoRemoto>>

    // Consultar materiales publicados
    @GET("api/docente/recursos/publicados")
    suspend fun publicadosDocente(): Response<List<RecursoRemoto>>

    // ==========================================
    // UTP
    // ==========================================

    // Consultar sus propios materiales
    @GET("api/utp/recursos")
    suspend fun misRecursosUtp(): Response<List<RecursoRemoto>>

    // Consultar materiales publicados
    @GET("api/utp/recursos/publicados")
    suspend fun publicadosUtp(): Response<List<RecursoRemoto>>

    // Consultar materiales pendientes
    @GET("api/utp/recursos/pendientes")
    suspend fun pendientes(): Response<List<RecursoRemoto>>

    // Cargar material directamente
    @Multipart
    @POST("api/utp/recursos")
    suspend fun crearUtp(
        @Part("titulo") titulo: RequestBody,
        @Part("descripcion") descripcion: RequestBody,
        @Part("asignaturaId") asignaturaId: RequestBody,
        @Part archivo: MultipartBody.Part,
        @Part("unidad") unidad: RequestBody? = null
    ): Response<RecursoRemoto>

    // Aprobar o rechazar material
    @PUT("api/utp/recursos/{id}/revision")
    suspend fun revisar(
        @Path("id") id: Long,
        @Body revision: RevisionRequest
    ): Response<RecursoRemoto>

    // Visualizar PDF antes de aprobarlo
    @Streaming
    @GET("api/utp/recursos/{id}/archivo")
    suspend fun visualizarUtp(
        @Path("id") id: Long
    ): Response<ResponseBody>

    // ==========================================
    // ESTUDIANTE
    // ==========================================

    // Consultar material por asignatura
    @GET("api/estudiante/recursos/{asignaturaId}")
    suspend fun publicados(
        @Path("asignaturaId") asignaturaId: Int,
        @Query("unidad") unidad: String? = null
    ): Response<List<RecursoRemoto>>

    // Descargar archivo PDF
    @Streaming
    @GET("api/estudiante/recursos/{id}/descargar")
    suspend fun descargar(
        @Path("id") id: Long
    ): Response<ResponseBody>
}