package com.example.mpazpro1.data.repository

import com.example.mpazpro1.data.remote.RecursoRemoto
import com.example.mpazpro1.data.remote.RetrofitClient
import com.example.mpazpro1.data.remote.RevisionRequest
import com.example.mpazpro1.domain.Roles
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.ResponseBody
import retrofit2.HttpException
import retrofit2.Response

class RecursoRemotoRepository {

    private val api = RetrofitClient.recursoApi

    // ==========================================
    // DOCENTE Y UTP: CONSULTAR RECURSOS PROPIOS
    // ==========================================

    suspend fun misRecursos(
        rol: String = Roles.DOCENTE
    ): List<RecursoRemoto> {

        require(rol == Roles.DOCENTE || rol == Roles.UTP)

        val respuesta = if (rol == Roles.UTP) {
            api.misRecursosUtp()
        } else {
            api.misRecursos()
        }

        return obtenerRespuesta(respuesta)
    }

    // ==========================================
    // DOCENTE Y UTP: CONSULTAR PUBLICADOS
    // ==========================================

    suspend fun todosPublicados(
        rol: String
    ): List<RecursoRemoto> {

        require(rol == Roles.DOCENTE || rol == Roles.UTP)

        val respuesta = if (rol == Roles.UTP) {
            api.publicadosUtp()
        } else {
            api.publicadosDocente()
        }

        return obtenerRespuesta(respuesta)
    }

    // ==========================================
    // ESTUDIANTE: RECURSOS POR ASIGNATURA
    // ==========================================

    suspend fun publicados(
        asignaturaId: Int,
        unidad: String? = null
    ): List<RecursoRemoto> {

        require(asignaturaId in 1..4)

        return obtenerRespuesta(
            api.publicados(asignaturaId, unidad)
        )
    }

    // ==========================================
    // UTP: CONSULTAR RECURSOS PENDIENTES
    // ==========================================

    suspend fun pendientes(): List<RecursoRemoto> {

        return obtenerRespuesta(
            api.pendientes()
        )
    }

    // ==========================================
    // DOCENTE Y UTP: CARGAR MATERIAL PDF
    // ==========================================

    suspend fun crear(
        rol: String,
        titulo: String,
        descripcion: String,
        asignaturaId: Int,
        nombreArchivo: String,
        contenido: ByteArray,
        unidad: String? = null
    ): RecursoRemoto {

        require(rol == Roles.DOCENTE || rol == Roles.UTP)

        require(titulo.isNotBlank()) {
            "Escribe el titulo del recurso"
        }

        require(titulo.trim().length <= 200) {
            "El titulo no puede superar los 200 caracteres"
        }

        require(descripcion.isNotBlank()) {
            "Escribe la descripcion del recurso"
        }

        require(descripcion.trim().length <= 5000) {
            "La descripcion no puede superar los 5000 caracteres"
        }

        require(asignaturaId in 1..4) {
            "Selecciona una asignatura valida"
        }

        require(nombreArchivo.endsWith(".pdf", true)) {
            "Selecciona un archivo PDF"
        }

        require(contenido.isNotEmpty()) {
            "El archivo esta vacio"
        }

        require(contenido.size <= 5 * 1024 * 1024) {
            "El archivo no puede superar los 5 MB"
        }

        require(unidad == null || unidad in listOf("Unidad 1", "Unidad 2", "Unidad 3")) {
            "Selecciona una unidad válida"
        }

        val texto = "text/plain".toMediaType()
        val unidadBody = unidad?.toRequestBody(texto)

        val tituloBody =
            titulo.trim().toRequestBody(texto)

        val descripcionBody =
            descripcion.trim().toRequestBody(texto)

        val asignaturaBody =
            asignaturaId.toString().toRequestBody(texto)

        val archivoBody = contenido.toRequestBody(
            "application/pdf".toMediaType()
        )

        val archivo = MultipartBody.Part.createFormData(
            "archivo",
            nombreArchivo,
            archivoBody
        )

        val respuesta = if (rol == Roles.UTP) {

            api.crearUtp(
                tituloBody,
                descripcionBody,
                asignaturaBody,
                archivo,
                unidadBody
            )

        } else {

            api.crearDocente(
                tituloBody,
                descripcionBody,
                asignaturaBody,
                archivo,
                unidadBody
            )
        }

        return obtenerRespuesta(respuesta)
    }

    // ==========================================
    // UTP: APROBAR O RECHAZAR MATERIAL
    // ==========================================

    suspend fun revisar(
        recursoId: Long,
        aprobar: Boolean,
        observacion: String
    ): RecursoRemoto {

        require(aprobar || observacion.isNotBlank()) {
            "Escribe el motivo del rechazo"
        }

        return obtenerRespuesta(
            api.revisar(
                recursoId,
                RevisionRequest(
                    aprobar = aprobar,
                    observacion = observacion.trim()
                )
            )
        )
    }

    // ==========================================
    // UTP: VISUALIZAR PDF PARA REVISION
    // ==========================================

    suspend fun visualizarUtp(
        recursoId: Long
    ): ResponseBody {

        return obtenerRespuesta(
            api.visualizarUtp(recursoId)
        )
    }

    // ==========================================
    // ESTUDIANTE: DESCARGAR PDF
    // ==========================================

    suspend fun descargar(
        recursoId: Long
    ): ResponseBody {

        return obtenerRespuesta(
            api.descargar(recursoId)
        )
    }

    // ==========================================
    // VALIDACION DE RESPUESTAS HTTP
    // ==========================================

    private fun <T : Any> obtenerRespuesta(
        respuesta: Response<T>
    ): T {

        if (!respuesta.isSuccessful) {
            throw HttpException(respuesta)
        }

        return respuesta.body()
            ?: throw IllegalStateException(
                "Respuesta vacia del servidor"
            )
    }
}