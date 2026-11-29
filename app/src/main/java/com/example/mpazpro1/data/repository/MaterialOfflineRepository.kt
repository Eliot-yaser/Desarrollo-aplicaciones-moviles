package com.example.mpazpro1.data.repository

import android.content.Context
import android.util.AtomicFile
import com.example.mpazpro1.data.remote.RecursoRemoto
import org.json.JSONObject
import org.json.JSONException
import java.io.File
import java.io.IOException

class MaterialOfflineRepository(context: Context) {

    private val raiz = File(
        context.applicationContext.noBackupFilesDir,
        "materiales_offline"
    )

    private val maxPdf = 5 * 1024 * 1024

    // ==========================================
    // CARPETA PRIVADA POR ESTUDIANTE Y ASIGNATURA
    // ==========================================

    private fun carpeta(
        estudianteId: Int,
        asignaturaId: Int
    ): File {

        require(estudianteId > 0)
        require(asignaturaId in 1..4)

        return File(
            File(raiz, "estudiante_$estudianteId"),
            "asignatura_$asignaturaId"
        )
    }

    private fun archivoPdf(
        estudianteId: Int,
        asignaturaId: Int,
        recursoId: Long
    ): File {

        require(recursoId > 0)

        return File(
            carpeta(estudianteId, asignaturaId),
            "recurso_$recursoId.pdf"
        )
    }

    private fun archivoDatos(
        estudianteId: Int,
        asignaturaId: Int,
        recursoId: Long
    ): File {

        require(recursoId > 0)

        return File(
            carpeta(estudianteId, asignaturaId),
            "recurso_$recursoId.json"
        )
    }

    // ==========================================
    // GUARDAR PDF Y METADATOS
    // ==========================================

    fun guardar(
        estudianteId: Int,
        recurso: RecursoRemoto,
        contenido: ByteArray
    ) {

        require(recurso.estado == "APROBADO") {
            "Solo se pueden guardar materiales autorizados"
        }

        validarPdf(contenido)

        val directorio = carpeta(
            estudianteId,
            recurso.asignaturaId
        )

        if (!directorio.exists() && !directorio.mkdirs()) {
            throw IOException(
                "No se pudo crear la carpeta de materiales"
            )
        }

        val pdf = archivoPdf(
            estudianteId,
            recurso.asignaturaId,
            recurso.id
        )

        val datos = archivoDatos(
            estudianteId,
            recurso.asignaturaId,
            recurso.id
        )

        val json = JSONObject().apply {

            put("id", recurso.id)
            put("titulo", recurso.titulo)
            put("descripcion", recurso.descripcion)
            put("asignaturaId", recurso.asignaturaId)
            put("autorId", recurso.autorId)
            put("autorNombre", recurso.autorNombre)
            put("estado", recurso.estado)
            put("observacionUtp", recurso.observacionUtp)
            put("fechaCreacion", recurso.fechaCreacion)
            put("nombreArchivo", recurso.nombreArchivo)
        }

        escribirSeguro(pdf, contenido)

        escribirSeguro(
            datos,
            json.toString().toByteArray(Charsets.UTF_8)
        )
    }

    // ==========================================
    // COMPROBAR SI EL PDF ESTA DESCARGADO
    // ==========================================

    fun estaDescargado(
        estudianteId: Int,
        asignaturaId: Int,
        recursoId: Long
    ): Boolean {

        val pdf = archivoPdf(
            estudianteId,
            asignaturaId,
            recursoId
        )

        val datos = archivoDatos(
            estudianteId,
            asignaturaId,
            recursoId
        )

        return pdf.isFile &&
                pdf.length() in 5L..maxPdf.toLong() &&
                datos.isFile
    }

    // ==========================================
    // ABRIR PDF SIN CONEXION
    // ==========================================

    fun leer(
        estudianteId: Int,
        asignaturaId: Int,
        recursoId: Long
    ): ByteArray {

        check(
            estaDescargado(
                estudianteId,
                asignaturaId,
                recursoId
            )
        ) {
            "El material no esta disponible sin conexion"
        }

        val archivo = archivoPdf(
            estudianteId,
            asignaturaId,
            recursoId
        )

        val contenido = AtomicFile(archivo).readFully()

        validarPdf(contenido)

        return contenido
    }

    // ==========================================
    // LISTAR MATERIALES GUARDADOS OFFLINE
    // ==========================================

    fun listar(
        estudianteId: Int,
        asignaturaId: Int
    ): List<RecursoRemoto> {

        val directorio = carpeta(
            estudianteId,
            asignaturaId
        )

        if (!directorio.exists()) {
            return emptyList()
        }

        val archivos = directorio.listFiles()
            ?: throw IOException(
                "No se pudieron consultar los materiales"
            )

        return archivos

            .filter {
                it.isFile &&
                        it.name.matches(
                            Regex("recurso_[0-9]+\\.json")
                        )
            }

            .mapNotNull { archivo ->

                try {

                    val contenido =
                        AtomicFile(archivo).readFully()

                    val json = JSONObject(
                        contenido.toString(Charsets.UTF_8)
                    )

                    val recurso = convertir(json)

                    if (
                        recurso.asignaturaId == asignaturaId &&
                        recurso.estado == "APROBADO" &&
                        recurso.id > 0 &&
                        archivo.name ==
                        "recurso_${recurso.id}.json" &&
                        estaDescargado(
                            estudianteId,
                            asignaturaId,
                            recurso.id
                        )
                    ) {
                        recurso
                    } else {
                        null
                    }

                } catch (e: IOException) {

                    null

                } catch (e: JSONException) {

                    null
                }
            }

            .sortedByDescending {
                it.fechaCreacion
            }
    }

    // ==========================================
    // ELIMINAR MATERIAL DESCARGADO
    // ==========================================

    fun eliminar(
        estudianteId: Int,
        asignaturaId: Int,
        recursoId: Long
    ) {

        AtomicFile(
            archivoDatos(
                estudianteId,
                asignaturaId,
                recursoId
            )
        ).delete()

        AtomicFile(
            archivoPdf(
                estudianteId,
                asignaturaId,
                recursoId
            )
        ).delete()
    }

    // ==========================================
    // CONVERTIR JSON A RECURSO
    // ==========================================

    private fun convertir(
        json: JSONObject
    ): RecursoRemoto {

        return RecursoRemoto(
            id = json.getLong("id"),
            titulo = json.getString("titulo"),
            descripcion = json.getString("descripcion"),
            asignaturaId = json.getInt("asignaturaId"),
            autorId = json.getLong("autorId"),
            autorNombre = json.getString("autorNombre"),
            estado = json.getString("estado"),
            observacionUtp =
                json.optString("observacionUtp"),
            fechaCreacion = json.getLong("fechaCreacion"),
            nombreArchivo = json.getString("nombreArchivo")
        )
    }

    // ==========================================
    // VALIDAR ARCHIVO PDF
    // ==========================================

    private fun validarPdf(contenido: ByteArray) {

        require(contenido.size in 5..maxPdf) {
            "Archivo vacio o superior a 5 MB"
        }

        require(
            contenido.copyOfRange(0, 5).contentEquals(
                "%PDF-".toByteArray(Charsets.US_ASCII)
            )
        ) {
            "El archivo no es un PDF valido"
        }
    }

    // ==========================================
    // ESCRITURA SEGURA DE ARCHIVOS
    // ==========================================

    private fun escribirSeguro(
        archivo: File,
        contenido: ByteArray
    ) {

        val atomico = AtomicFile(archivo)
        val salida = atomico.startWrite()

        try {

            salida.write(contenido)
            atomico.finishWrite(salida)

        } catch (e: Exception) {

            atomico.failWrite(salida)
            throw e
        }
    }
}