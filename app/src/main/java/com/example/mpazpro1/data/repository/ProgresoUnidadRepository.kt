package com.example.mpazpro1.data.repository

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

/**
 * Progreso independiente para cada combinación estudiante/asignatura/unidad.
 *
 * La primera unidad puede recuperar los hitos antiguos guardados por
 * ProgresoEstudianteRepository. Al registrar un nuevo hito se copian esos
 * valores a la nueva estructura, evitando perder el avance anterior.
 */
data class AvanceUnidad(
    val actividadCompletada: Boolean = false,
    val desafio1Completado: Boolean = false,
    val desafio2Completado: Boolean = false,
    val pruebaCompletada: Boolean = false,
    val mejorResultado: Int? = null
) {
    val desafiosCompletados: Int
        get() = listOf(desafio1Completado, desafio2Completado).count { it }

    val progresoGeneral: Int
        get() = listOf(
            actividadCompletada,
            desafio1Completado,
            desafio2Completado,
            pruebaCompletada
        ).count { it } * 25
}

class ProgresoUnidadRepository(
    context: Context,
    private val estudianteId: Int
) {
    companion object {
        private val bloqueo = Any()
    }

    private val appContext = context.applicationContext
    private val preferencias = appContext.getSharedPreferences(
        "progreso_unidades_estudiante_$estudianteId",
        Context.MODE_PRIVATE
    )

    private val progresoAnterior = ProgresoEstudianteRepository(
        appContext,
        estudianteId
    )

    init {
        require(estudianteId > 0) { "Estudiante no válido" }
    }

    private fun prefijo(asignaturaId: Int, unidadNumero: Int): String {
        require(asignaturaId in 1..4) { "Asignatura no válida" }
        require(unidadNumero in 1..3) { "Unidad no válida" }
        return "asignatura_${asignaturaId}_unidad_${unidadNumero}_"
    }

    suspend fun consultar(
        asignaturaId: Int,
        unidadNumero: Int
    ): AvanceUnidad = withContext(Dispatchers.IO) {
        val clave = prefijo(asignaturaId, unidadNumero)

        val existeProgresoNuevo = synchronized(bloqueo) {
            preferencias.contains("${clave}actividad") ||
                preferencias.contains("${clave}desafio_1") ||
                preferencias.contains("${clave}desafio_2") ||
                preferencias.contains("${clave}prueba") ||
                preferencias.contains("${clave}mejor_resultado")
        }

        // Recuperar el progreso antiguo de la asignatura como progreso de Unidad 1.
        if (unidadNumero == 1 && !existeProgresoNuevo) {
            val anterior = progresoAnterior.consultar(asignaturaId)
            AvanceUnidad(
                actividadCompletada = anterior.actividadCompletada,
                desafio1Completado = anterior.desafio1Completado,
                desafio2Completado = anterior.desafio2Completado,
                pruebaCompletada = anterior.pruebaCompletada,
                mejorResultado = anterior.mejorResultado
            )
        } else {
            synchronized(bloqueo) {
                leerInterno(clave)
            }
        }
    }

    suspend fun registrarActividad(
        asignaturaId: Int,
        unidadNumero: Int
    ) {
        modificar(asignaturaId, unidadNumero) {
            it.copy(actividadCompletada = true)
        }
    }

    suspend fun registrarDesafio(
        asignaturaId: Int,
        unidadNumero: Int,
        desafioId: Int
    ) {
        require(desafioId in 1..2) { "Desafío no válido" }

        modificar(asignaturaId, unidadNumero) { actual ->
            when (desafioId) {
                1 -> actual.copy(desafio1Completado = true)
                else -> actual.copy(desafio2Completado = true)
            }
        }
    }

    suspend fun registrarEvaluacion(
        asignaturaId: Int,
        unidadNumero: Int,
        correctas: Int,
        total: Int
    ) {
        require(total > 0) { "La prueba debe contener preguntas" }
        require(correctas in 0..total) { "Resultado no válido" }

        val porcentaje = correctas * 100 / total

        modificar(asignaturaId, unidadNumero) { actual ->
            actual.copy(
                pruebaCompletada = true,
                mejorResultado = maxOf(actual.mejorResultado ?: 0, porcentaje)
            )
        }
    }

    private suspend fun modificar(
        asignaturaId: Int,
        unidadNumero: Int,
        transformar: (AvanceUnidad) -> AvanceUnidad
    ) {
        val clave = prefijo(asignaturaId, unidadNumero)
        val actual = consultar(asignaturaId, unidadNumero)
        val nuevo = transformar(actual)

        withContext(Dispatchers.IO) {
            synchronized(bloqueo) {
                val guardado = preferencias.edit()
                    .putBoolean("${clave}actividad", nuevo.actividadCompletada)
                    .putBoolean("${clave}desafio_1", nuevo.desafio1Completado)
                    .putBoolean("${clave}desafio_2", nuevo.desafio2Completado)
                    .putBoolean("${clave}prueba", nuevo.pruebaCompletada)
                    .putInt("${clave}mejor_resultado", nuevo.mejorResultado ?: -1)
                    .commit()

                if (!guardado) {
                    throw IOException("No se pudo guardar el progreso de la unidad.")
                }
            }
        }
    }

    private fun leerInterno(clave: String): AvanceUnidad {
        val mejor = preferencias.getInt("${clave}mejor_resultado", -1)

        return AvanceUnidad(
            actividadCompletada = preferencias.getBoolean("${clave}actividad", false),
            desafio1Completado = preferencias.getBoolean("${clave}desafio_1", false),
            desafio2Completado = preferencias.getBoolean("${clave}desafio_2", false),
            pruebaCompletada = preferencias.getBoolean("${clave}prueba", false),
            mejorResultado = mejor.takeIf { it >= 0 }
        )
    }
}
