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
import com.example.mpazpro1.ui.componentes.asignaturasUi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

// ==========================================
// MODELO DEL DESAFIO EDUCATIVO
// ==========================================

private data class DesafioEstudiante(
    val id: Int,
    val titulo: String,
    val descripcion: String,
    val pregunta: String,
    val alternativas: List<String>,
    val respuestaCorrecta: String,
    val explicacion: String
)

// ==========================================
// DESAFIOS POR ASIGNATURA
// ==========================================

private fun obtenerDesafios(
    asignaturaId: Int
): List<DesafioEstudiante> {

    return when (asignaturaId) {

        // LENGUAJE Y COMUNICACION

        1 -> listOf(

            DesafioEstudiante(
                id = 1,
                titulo = "Desafío 1: Encuentra las vocales",
                descripcion = "Reconocer las vocales.",
                pregunta = "¿Cuál de estas letras es una vocal?",
                alternativas = listOf("B", "E", "T"),
                respuestaCorrecta = "E",
                explicacion = "La letra E es una vocal."
            ),

            DesafioEstudiante(
                id = 2,
                titulo = "Desafío 2: Palabras con vocales",
                descripcion = "Identificar vocales en palabras.",
                pregunta = "¿Con qué vocal comienza la palabra Oso?",
                alternativas = listOf("A", "I", "O"),
                respuestaCorrecta = "O",
                explicacion = "La palabra Oso comienza con O."
            )
        )

        // MATEMATICA

        2 -> listOf(

            DesafioEstudiante(
                id = 1,
                titulo = "Desafío 1: Contar objetos",
                descripcion = "Reconocer cantidades del 1 al 10.",
                pregunta = "¿Cuántas estrellas hay? ★ ★ ★ ★",
                alternativas = listOf("3", "4", "5"),
                respuestaCorrecta = "4",
                explicacion = "Hay cuatro estrellas."
            ),

            DesafioEstudiante(
                id = 2,
                titulo = "Desafío 2: Sumas sencillas",
                descripcion = "Resolver sumas pequeñas.",
                pregunta = "Si tienes dos manzanas y recibes tres más, ¿cuántas tienes?",
                alternativas = listOf("4", "5", "6"),
                respuestaCorrecta = "5",
                explicacion = "Dos más tres es igual a cinco."
            )
        )

        // CIENCIAS NATURALES

        3 -> listOf(

            DesafioEstudiante(
                id = 1,
                titulo = "Desafío 1: Seres vivos",
                descripcion = "Reconocer seres vivos.",
                pregunta = "¿Cuál de estos elementos es un ser vivo?",
                alternativas = listOf(
                    "Piedra",
                    "Perro",
                    "Silla"
                ),
                respuestaCorrecta = "Perro",
                explicacion = "El perro es un animal y un ser vivo."
            ),

            DesafioEstudiante(
                id = 2,
                titulo = "Desafío 2: Cuidemos la naturaleza",
                descripcion = "Aprender a cuidar nuestro entorno.",
                pregunta = "¿Qué acción ayuda a cuidar la naturaleza?",
                alternativas = listOf(
                    "Botar basura al suelo",
                    "Regar las plantas",
                    "Romper las ramas"
                ),
                respuestaCorrecta = "Regar las plantas",
                explicacion = "Regar las plantas ayuda a cuidarlas."
            )
        )

        // HISTORIA Y GEOGRAFIA

        4 -> listOf(

            DesafioEstudiante(
                id = 1,
                titulo = "Desafío 1: Mi comunidad",
                descripcion = "Reconocer lugares de la comunidad.",
                pregunta = "¿Dónde podemos recibir atención médica?",
                alternativas = listOf(
                    "Escuela",
                    "Hospital",
                    "Plaza"
                ),
                respuestaCorrecta = "Hospital",
                explicacion = "En el hospital recibimos atención médica."
            ),

            DesafioEstudiante(
                id = 2,
                titulo = "Desafío 2: Buena convivencia",
                descripcion = "Reconocer normas de convivencia.",
                pregunta = "¿Qué acción ayuda a convivir mejor?",
                alternativas = listOf(
                    "Empujar a los compañeros",
                    "Gritar a otras personas",
                    "Respetar y ayudar"
                ),
                respuestaCorrecta = "Respetar y ayudar",
                explicacion = "Respetar y ayudar mejora la convivencia."
            )
        )

        else -> emptyList()
    }
}

@Composable
fun DesafiosScreen(
    asignaturaId: Int,
    estudianteId: Int,
    onVolver: () -> Unit
) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val repository = remember(context, estudianteId) {
        ProgresoEstudianteRepository(
            context,
            estudianteId
        )
    }

    val nombreAsignatura = asignaturasUi
        .firstOrNull { it.id == asignaturaId }
        ?.nombre ?: "Asignatura"

    val desafios = remember(asignaturaId) {
        obtenerDesafios(asignaturaId)
    }

    // ==========================================
    // ESTADOS DE LA PANTALLA
    // ==========================================

    var completados by remember(estudianteId, asignaturaId) {
        mutableStateOf<Set<Int>>(emptySet())
    }

    var desafioSeleccionado by remember(estudianteId, asignaturaId) {
        mutableStateOf<DesafioEstudiante?>(null)
    }

    var respuesta by remember(estudianteId, asignaturaId) {
        mutableStateOf("")
    }

    var resultado by remember(estudianteId, asignaturaId) {
        mutableStateOf<String?>(null)
    }

    var error by remember(estudianteId, asignaturaId) {
        mutableStateOf<String?>(null)
    }

    var cargando by remember(estudianteId, asignaturaId) {
        mutableStateOf(true)
    }

    var guardando by remember(estudianteId, asignaturaId) {
        mutableStateOf(false)
    }

    val ocupado = cargando || guardando

    val scrollState = rememberScrollState()

    // ==========================================
    // RECUPERAR DESAFIOS COMPLETADOS
    // ==========================================

    LaunchedEffect(estudianteId, asignaturaId) {

        try {

            val avance = repository.consultar(asignaturaId)

            completados = buildSet {

                if (avance.desafio1Completado) {
                    add(1)
                }

                if (avance.desafio2Completado) {
                    add(2)
                }
            }

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            error = "No se pudo consultar el progreso."

        } finally {

            cargando = false
        }
    }

    LaunchedEffect(desafioSeleccionado) {
        scrollState.scrollTo(0)
    }

    fun volver() {

        if (guardando) return

        if (desafioSeleccionado != null) {

            desafioSeleccionado = null
            respuesta = ""
            resultado = null
            error = null

        } else {

            onVolver()
        }
    }

    BackHandler(
        enabled = desafioSeleccionado != null || guardando
    ) {
        volver()
    }

    // ==========================================
    // INTERFAZ PRINCIPAL
    // ==========================================

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(scrollState)
            .padding(20.dp),

        verticalArrangement =
            Arrangement.spacedBy(16.dp)
    ) {

        OutlinedButton(
            onClick = { volver() },
            enabled = !guardando,
            modifier = Modifier.fillMaxWidth()
        ) {

            Text(
                if (desafioSeleccionado == null) {

                    "← Volver a la asignatura"

                } else {

                    "← Volver a Mis desafíos"
                }
            )
        }

        Text(
            text = if (desafioSeleccionado == null) {

                "Mis desafíos"

            } else {

                "Detalle del desafío"
            },

            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = nombreAsignatura,
            style = MaterialTheme.typography.titleMedium
        )

        if (ocupado) {

            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth()
            )
        }

        error?.let {

            Text(
                text = it,
                color = MaterialTheme.colorScheme.error
            )
        }

        HorizontalDivider()

        // ======================================
        // LISTADO DE DESAFIOS
        // ======================================

        if (desafioSeleccionado == null) {

            Text(
                text = "Desafíos completados: " +
                        "${completados.size} de ${desafios.size}",

                style = MaterialTheme.typography.titleMedium
            )

            LinearProgressIndicator(
                progress = {
                    if (desafios.isNotEmpty()) {

                        completados.size.toFloat() /
                                desafios.size

                    } else {
                        0f
                    }
                },

                modifier = Modifier.fillMaxWidth()
            )

            if (completados.size == 2) {

                Card(
                    modifier = Modifier.fillMaxWidth(),

                    colors = CardDefaults.cardColors(
                        containerColor =
                            MaterialTheme.colorScheme
                                .secondaryContainer
                    )
                ) {

                    Text(
                        text = "¡Felicitaciones! Completaste " +
                                "los dos desafíos. Ya cumples " +
                                "el requisito para la prueba final.",

                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            desafios.forEach { desafio ->

                val completado =
                    desafio.id in completados

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp),

                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        Text(
                            text = desafio.titulo,

                            style = MaterialTheme.typography
                                .titleMedium
                        )

                        Text(desafio.descripcion)

                        Text(
                            text = if (completado) {

                                "✓ Completado"

                            } else {

                                "◷ Pendiente"
                            },

                            color = if (completado) {

                                MaterialTheme.colorScheme.primary

                            } else {

                                MaterialTheme.colorScheme
                                    .onSurfaceVariant
                            }
                        )

                        Button(
                            onClick = {

                                desafioSeleccionado = desafio
                                respuesta = ""
                                resultado = null
                                error = null
                            },

                            enabled = !ocupado,

                            modifier = Modifier.fillMaxWidth()
                        ) {

                            Text(
                                if (completado) {

                                    "Practicar nuevamente"

                                } else {

                                    "Realizar desafío"
                                }
                            )
                        }
                    }
                }
            }

            // ======================================
            // DETALLE Y RESOLUCION DEL DESAFIO
            // ======================================

        } else {

            val desafio = desafioSeleccionado!!

            Text(
                text = desafio.titulo,
                style = MaterialTheme.typography.titleLarge
            )

            Text(desafio.descripcion)

            if (desafio.id in completados) {

                Text(
                    text = "✓ Desafío completado",
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {

                Column(
                    modifier = Modifier.padding(16.dp),

                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    Text(
                        text = desafio.pregunta,

                        style = MaterialTheme.typography
                            .titleLarge
                    )

                    desafio.alternativas.forEach { alternativa ->

                        Row(
                            verticalAlignment =
                                Alignment.CenterVertically,

                            modifier =
                                Modifier.fillMaxWidth()
                        ) {

                            RadioButton(
                                selected =
                                    respuesta == alternativa,

                                onClick = {

                                    respuesta = alternativa
                                    resultado = null
                                    error = null
                                },

                                enabled = !ocupado
                            )

                            Text(
                                text = alternativa,

                                style = MaterialTheme.typography
                                    .bodyLarge
                            )
                        }
                    }
                }
            }

            Button(
                onClick = {

                    error = null

                    if (
                        respuesta == desafio.respuestaCorrecta
                    ) {

                        guardando = true

                        scope.launch {

                            try {

                                repository.registrarDesafio(
                                    asignaturaId = asignaturaId,
                                    desafioId = desafio.id
                                )

                                completados =
                                    completados + desafio.id

                                resultado =
                                    "¡Muy bien! ${desafio.explicacion}" +
                                            "\nDesafío completado y guardado."

                            } catch (e: CancellationException) {

                                throw e

                            } catch (e: Exception) {

                                error =
                                    "No se pudo guardar el desafío."

                            } finally {

                                guardando = false
                            }
                        }

                    } else {

                        resultado =
                            "Inténtalo nuevamente. " +
                                    "Puedes elegir otra respuesta."
                    }
                },

                enabled =
                    respuesta.isNotEmpty() && !ocupado,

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
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            OutlinedButton(
                onClick = { volver() },
                enabled = !guardando,
                modifier = Modifier.fillMaxWidth()
            ) {

                Text("Volver a los desafíos")
            }
        }

        HorizontalDivider()

        Text(
            text = "Tu progreso se guarda en este dispositivo.",
            style = MaterialTheme.typography.bodySmall,

            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(12.dp))
    }
}