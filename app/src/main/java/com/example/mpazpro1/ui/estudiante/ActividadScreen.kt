package com.example.mpazpro1.ui.estudiante

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.mpazpro1.data.repository.ProgresoEstudianteRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private data class PreguntaEstudiante(
    val titulo: String,
    val pregunta: String,
    val alternativas: List<String>,
    val respuestaCorrecta: String,
    val explicacion: String
)

@Composable
fun ActividadScreen(
    onVolver: () -> Unit,
    asignaturaId: Int,
    estudianteId: Int
) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val repository = remember(context, estudianteId) {
        ProgresoEstudianteRepository(
            context,
            estudianteId
        )
    }

    // ==========================================
    // ACTIVIDADES POR ASIGNATURA
    // ==========================================

    val actividad = when (asignaturaId) {

        1 -> PreguntaEstudiante(
            titulo = "Actividad de Lenguaje",
            pregunta = "¿Cuál de estas letras es una vocal?",
            alternativas = listOf("M", "A", "P"),
            respuestaCorrecta = "A",
            explicacion = "La letra A es una vocal."
        )

        2 -> PreguntaEstudiante(
            titulo = "Actividad de Matemática",
            pregunta = "¿Cuánto es 2 + 3?",
            alternativas = listOf("4", "5", "6"),
            respuestaCorrecta = "5",
            explicacion = "Dos más tres es igual a cinco."
        )

        3 -> PreguntaEstudiante(
            titulo = "Actividad de Ciencias Naturales",
            pregunta = "¿Cuál de estos es un ser vivo?",
            alternativas = listOf(
                "Piedra",
                "Árbol",
                "Mesa"
            ),
            respuestaCorrecta = "Árbol",
            explicacion = "El árbol es un ser vivo porque " +
                    "crece y necesita agua y luz."
        )

        4 -> PreguntaEstudiante(
            titulo = "Actividad de Historia y Geografía",
            pregunta = "¿A qué lugar vamos para estudiar " +
                    "y aprender con nuestros profesores?",
            alternativas = listOf(
                "Supermercado",
                "Escuela",
                "Hospital"
            ),
            respuestaCorrecta = "Escuela",
            explicacion = "En la escuela aprendemos " +
                    "y convivimos con otras personas."
        )

        else -> return
    }

    // ==========================================
    // ESTADOS DE LA ACTIVIDAD
    // ==========================================

    var respuesta by remember(estudianteId, asignaturaId) {
        mutableStateOf("")
    }

    var resultado by remember(estudianteId, asignaturaId) {
        mutableStateOf<String?>(null)
    }

    var completada by remember(estudianteId, asignaturaId) {
        mutableStateOf(false)
    }

    var guardando by remember(estudianteId, asignaturaId) {
        mutableStateOf(false)
    }

    var cargando by remember(estudianteId, asignaturaId) {
        mutableStateOf(true)
    }

    var error by remember(estudianteId, asignaturaId) {
        mutableStateOf<String?>(null)
    }

    val ocupado = guardando || cargando

    // ==========================================
    // RECUPERAR PROGRESO GUARDADO
    // ==========================================

    LaunchedEffect(estudianteId, asignaturaId) {

        try {

            val avance = repository.consultar(
                asignaturaId
            )

            completada = avance.actividadCompletada

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            error = "No se pudo consultar el progreso."

        } finally {

            cargando = false
        }
    }

    BackHandler(enabled = guardando) {
        // Evitar salir mientras se guarda el resultado.
    }

    // ==========================================
    // INTERFAZ DE LA ACTIVIDAD
    // ==========================================

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),

        verticalArrangement =
            Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = actividad.titulo,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = "Lee la pregunta y selecciona " +
                    "la respuesta correcta.",
            style = MaterialTheme.typography.bodyMedium
        )

        if (completada) {

            Card(
                modifier = Modifier.fillMaxWidth(),

                colors = CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme.colorScheme.secondaryContainer
                )
            ) {

                Text(
                    text = "✓ Actividad completada",
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        if (ocupado) {

            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth()
            )
        }

        HorizontalDivider()

        Text(
            text = actividad.pregunta,
            style = MaterialTheme.typography.titleLarge
        )

        actividad.alternativas.forEach { alternativa ->

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {

                RadioButton(
                    selected = respuesta == alternativa,

                    onClick = {
                        respuesta = alternativa
                        resultado = null
                        error = null
                    },

                    enabled = !ocupado
                )

                Text(
                    text = alternativa,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        // ======================================
        // COMPROBAR Y REGISTRAR RESPUESTA
        // ======================================

        Button(
            onClick = {

                error = null

                if (
                    respuesta == actividad.respuestaCorrecta
                ) {

                    guardando = true

                    scope.launch {

                        try {

                            repository.registrarActividad(
                                asignaturaId
                            )

                            completada = true

                            resultado =
                                "¡Muy bien! ${actividad.explicacion}" +
                                        "\nTu progreso ha sido guardado."

                        } catch (e: CancellationException) {

                            throw e

                        } catch (e: Exception) {

                            error =
                                "No se pudo guardar el progreso. Inténtalo nuevamente."

                        } finally {

                            guardando = false
                        }
                    }

                } else {

                    resultado =
                        "Inténtalo nuevamente. " +
                                "Lee la pregunta y vuelve a elegir."
                }
            },

            enabled = respuesta.isNotEmpty() && !ocupado,

            modifier = Modifier.fillMaxWidth()
        ) {

            Text(
                if (guardando) {
                    "Guardando progreso..."
                } else {
                    "Comprobar respuesta"
                }
            )
        }

        resultado?.let { mensaje ->

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {

                Text(
                    text = mensaje,
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        error?.let {

            Text(
                text = it,
                color = MaterialTheme.colorScheme.error
            )
        }

        Text(
            text = "Actividad educativa de práctica. " +
                    "Tu progreso se guarda en este dispositivo.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedButton(
            onClick = onVolver,
            enabled = !guardando,
            modifier = Modifier.fillMaxWidth()
        ) {

            Text("← Volver a la asignatura")
        }
    }
}