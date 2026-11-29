package com.example.mpazpro1.data.repository

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

// ==========================================
// RESULTADO DE UNA EVALUACION
// ==========================================

data class ResultadoEvaluacion(
    val intento: Int,
    val identificador: String,
    val correctas: Int,
    val total: Int
) {

    val porcentaje: Int
        get() = if (total > 0) {
            correctas * 100 / total
        } else {
            0
        }
}

// ==========================================
// AVANCE REAL POR ASIGNATURA
// ==========================================

data class AvanceAsignatura(
    val asignaturaId: Int,
    val actividadCompletada: Boolean,
    val desafio1Completado: Boolean,
    val desafio2Completado: Boolean,
    val materialesAbiertos: Int,
    val evaluaciones: List<ResultadoEvaluacion>
) {

    val desafiosCompletados: Int
        get() = listOf(
            desafio1Completado,
            desafio2Completado
        ).count { it }

    val totalDesafios: Int
        get() = 2

    val intentos: Int
        get() = evaluaciones.size

    val pruebaCompletada: Boolean
        get() = evaluaciones.isNotEmpty()

    val mejorResultado: Int?
        get() = evaluaciones.maxOfOrNull {
            it.porcentaje
        }

    val progresoGeneral: Int
        get() = listOf(
            actividadCompletada,
            desafio1Completado,
            desafio2Completado,
            pruebaCompletada
        ).count { it } * 25
}

// ==========================================
// REPOSITORIO DE PROGRESO DEL ESTUDIANTE
// ==========================================

class ProgresoEstudianteRepository(
    context: Context,
    private val estudianteId: Int
) {

    companion object {

        const val MAX_INTENTOS = 2

        private val bloqueo = Any()
    }

    init {

        require(estudianteId > 0) {
            "Estudiante no valido"
        }
    }

    private val preferencias =
        context.applicationContext.getSharedPreferences(
            "progreso_estudiante_$estudianteId",
            Context.MODE_PRIVATE
        )

    private fun prefijo(
        asignaturaId: Int
    ): String {

        require(asignaturaId in 1..4) {
            "Asignatura no valida"
        }

        return "asignatura_${asignaturaId}_"
    }

    // ======================================
    // REGISTRAR ACTIVIDAD COMPLETADA
    // ======================================

    suspend fun registrarActividad(
        asignaturaId: Int
    ) = withContext(Dispatchers.IO) {

        synchronized(bloqueo) {

            val clave = prefijo(asignaturaId)

            guardar(
                preferencias.edit()
                    .putBoolean(
                        "${clave}actividad",
                        true
                    )
            )
        }
    }

    // ======================================
    // REGISTRAR DESAFIO COMPLETADO
    // ======================================

    suspend fun registrarDesafio(
        asignaturaId: Int,
        desafioId: Int
    ) = withContext(Dispatchers.IO) {

        require(desafioId in 1..2) {
            "Desafio no valido"
        }

        synchronized(bloqueo) {

            val clave = prefijo(asignaturaId)

            guardar(
                preferencias.edit()
                    .putBoolean(
                        "${clave}desafio_$desafioId",
                        true
                    )
            )
        }
    }

    // ======================================
    // REGISTRAR MATERIAL EDUCATIVO ABIERTO
    // ======================================

    suspend fun registrarMaterialAbierto(
        asignaturaId: Int,
        recursoId: Long
    ) = withContext(Dispatchers.IO) {

        require(recursoId > 0)

        synchronized(bloqueo) {

            val clave =
                "${prefijo(asignaturaId)}materiales"

            val materiales =
                preferencias.getStringSet(
                    clave,
                    emptySet()
                ).orEmpty().toSet()

            guardar(
                preferencias.edit()
                    .putStringSet(
                        clave,
                        materiales + recursoId.toString()
                    )
            )
        }
    }

    // ======================================
    // GUARDAR RESULTADO DE PRUEBA FINAL
    // ======================================

    suspend fun registrarEvaluacion(
        asignaturaId: Int,
        identificador: String,
        correctas: Int,
        total: Int
    ): AvanceAsignatura =
        withContext(Dispatchers.IO) {

            require(identificador.isNotBlank())
            require(total > 0)
            require(correctas in 0..total)

            synchronized(bloqueo) {

                val clave = prefijo(asignaturaId)

                val avance =
                    leerInterno(asignaturaId)

                // Evitar guardar dos veces
                // el mismo intento.

                if (
                    avance.evaluaciones.any {
                        it.identificador == identificador
                    }
                ) {

                    return@synchronized avance
                }

                require(
                    avance.desafiosCompletados == 2
                ) {
                    "Debes completar los dos desafios"
                }

                check(avance.intentos < MAX_INTENTOS) {
                    "Alcanzaste el limite de intentos"
                }

                val nuevoIntento =
                    avance.intentos + 1

                val claveIntento =
                    "${clave}intento_${nuevoIntento}_"

                guardar(
                    preferencias.edit()

                        .putString(
                            "${claveIntento}id",
                            identificador
                        )

                        .putInt(
                            "${claveIntento}correctas",
                            correctas
                        )

                        .putInt(
                            "${claveIntento}total",
                            total
                        )

                        .putInt(
                            "${clave}intentos",
                            nuevoIntento
                        )
                )

                leerInterno(asignaturaId)
            }
        }

    // ======================================
    // CONSULTAR AVANCE DE UNA ASIGNATURA
    // ======================================

    suspend fun consultar(
        asignaturaId: Int
    ): AvanceAsignatura =
        withContext(Dispatchers.IO) {

            synchronized(bloqueo) {

                leerInterno(asignaturaId)
            }
        }

    // ======================================
    // CONSULTAR TODAS LAS ASIGNATURAS
    // ======================================

    suspend fun consultarTodos():
            List<AvanceAsignatura> =
        withContext(Dispatchers.IO) {

            synchronized(bloqueo) {

                (1..4).map { asignaturaId ->

                    leerInterno(asignaturaId)
                }
            }
        }

    // ======================================
    // RECUPERAR PROGRESO GUARDADO
    // ======================================

    private fun leerInterno(
        asignaturaId: Int
    ): AvanceAsignatura {

        val clave = prefijo(asignaturaId)

        val cantidadIntentos =
            preferencias.getInt(
                "${clave}intentos",
                0
            ).coerceIn(0, MAX_INTENTOS)

        val evaluaciones =
            (1..cantidadIntentos).mapNotNull { intento ->

                val claveIntento =
                    "${clave}intento_${intento}_"

                val identificador =
                    preferencias.getString(
                        "${claveIntento}id",
                        null
                    ) ?: return@mapNotNull null

                val correctas =
                    preferencias.getInt(
                        "${claveIntento}correctas",
                        0
                    )

                val total =
                    preferencias.getInt(
                        "${claveIntento}total",
                        0
                    )

                if (
                    total > 0 &&
                    correctas in 0..total
                ) {

                    ResultadoEvaluacion(
                        intento = intento,
                        identificador = identificador,
                        correctas = correctas,
                        total = total
                    )

                } else {

                    null
                }
            }

        return AvanceAsignatura(

            asignaturaId = asignaturaId,

            actividadCompletada =
                preferencias.getBoolean(
                    "${clave}actividad",
                    false
                ),

            desafio1Completado =
                preferencias.getBoolean(
                    "${clave}desafio_1",
                    false
                ),

            desafio2Completado =
                preferencias.getBoolean(
                    "${clave}desafio_2",
                    false
                ),

            materialesAbiertos =
                preferencias.getStringSet(
                    "${clave}materiales",
                    emptySet()
                ).orEmpty().size,

            evaluaciones = evaluaciones
        )
    }

    // ======================================
    // GUARDAR CAMBIOS EN ALMACENAMIENTO LOCAL
    // ======================================

    private fun guardar(
        editor: SharedPreferences.Editor
    ) {

        if (!editor.commit()) {

            throw IOException(
                "No se pudo guardar el progreso"
            )
        }
    }
}