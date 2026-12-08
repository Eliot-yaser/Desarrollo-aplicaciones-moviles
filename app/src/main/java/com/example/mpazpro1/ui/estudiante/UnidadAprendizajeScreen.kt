package com.example.mpazpro1.ui.estudiante

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mpazpro1.data.repository.AvanceUnidad
import com.example.mpazpro1.data.repository.ProgresoUnidadRepository
import com.example.mpazpro1.ui.componentes.asignaturasUi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private enum class SeccionUnidad {
    INICIO,
    CONTENIDO,
    ACTIVIDAD,
    DESAFIOS,
    PRUEBA
}

@Composable
fun UnidadAprendizajeScreen(
    asignaturaId: Int,
    unidadNumero: Int,
    estudianteId: Int,
    onVolver: () -> Unit
) {
    val unidad = remember(asignaturaId, unidadNumero) {
        CatalogoUnidades.obtener(asignaturaId, unidadNumero)
    }

    if (unidad == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("La unidad solicitada no está disponible.")
            OutlinedButton(onClick = onVolver) {
                Text("Volver")
            }
        }
        return
    }

    val nombreAsignatura = asignaturasUi
        .firstOrNull { it.id == asignaturaId }
        ?.nombre ?: "Asignatura"

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repository = remember(context, estudianteId) {
        ProgresoUnidadRepository(context, estudianteId)
    }

    var seccionSeleccionada by remember(estudianteId, asignaturaId, unidadNumero) {
        mutableStateOf(SeccionUnidad.INICIO)
    }

    var avance by remember(estudianteId, asignaturaId, unidadNumero) {
        mutableStateOf(AvanceUnidad())
    }
    var cargando by remember(estudianteId, asignaturaId, unidadNumero) {
        mutableStateOf(true)
    }
    var guardando by remember(estudianteId, asignaturaId, unidadNumero) {
        mutableStateOf(false)
    }
    var error by remember(estudianteId, asignaturaId, unidadNumero) {
        mutableStateOf<String?>(null)
    }

    var respuestaActividad by remember(estudianteId, asignaturaId, unidadNumero) {
        mutableIntStateOf(-1)
    }
    var mensajeActividad by remember(estudianteId, asignaturaId, unidadNumero) {
        mutableStateOf<String?>(null)
    }

    var respuestasDesafios by remember(estudianteId, asignaturaId, unidadNumero) {
        mutableStateOf<Map<Int, Int>>(emptyMap())
    }
    var mensajesDesafios by remember(estudianteId, asignaturaId, unidadNumero) {
        mutableStateOf<Map<Int, String>>(emptyMap())
    }

    var respuestasPrueba by remember(estudianteId, asignaturaId, unidadNumero) {
        mutableStateOf<Map<Int, Int>>(emptyMap())
    }
    var mensajePrueba by remember(estudianteId, asignaturaId, unidadNumero) {
        mutableStateOf<String?>(null)
    }

    LaunchedEffect(estudianteId, asignaturaId, unidadNumero) {
        cargando = true
        error = null
        try {
            avance = repository.consultar(asignaturaId, unidadNumero)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            error = "No se pudo recuperar el progreso de esta unidad."
        } finally {
            cargando = false
        }
    }

    suspend fun refrescarAvance() {
        avance = repository.consultar(asignaturaId, unidadNumero)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (seccionSeleccionada == SeccionUnidad.INICIO) {
            OutlinedButton(
                onClick = onVolver,
                enabled = !guardando,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("← Volver a ${nombreAsignatura}")
            }

            Text(
                nombreAsignatura,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                "Unidad ${unidad.numero}: ${unidad.titulo}",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(unidad.resumen, style = MaterialTheme.typography.bodyLarge)

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "Mi progreso en esta unidad",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "${avance.progresoGeneral}%",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    LinearProgressIndicator(
                        progress = { avance.progresoGeneral / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                    )
                    Text(
                        "Actividad: ${if (avance.actividadCompletada) "completada" else "pendiente"} · " +
                                "Desafíos: ${avance.desafiosCompletados}/2 · " +
                                "Prueba: ${if (avance.pruebaCompletada) "completada" else "pendiente"}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (cargando) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                }
            }

            Text(
                "¿Qué quieres hacer?",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            OpcionUnidadCard(
                icono = "📘",
                titulo = "Contenido educativo",
                descripcion = "Revisa los objetivos, explicaciones, ejemplos y apoyo visual de esta unidad.",
                estado = "Disponible"
            ) {
                seccionSeleccionada = SeccionUnidad.CONTENIDO
            }

            OpcionUnidadCard(
                icono = "✏️",
                titulo = "Actividad práctica",
                descripcion = "Responde el ejercicio para aplicar lo que aprendiste.",
                estado = if (avance.actividadCompletada) "Completada" else "Pendiente"
            ) {
                seccionSeleccionada = SeccionUnidad.ACTIVIDAD
            }

            OpcionUnidadCard(
                icono = "🏆",
                titulo = "Mis desafíos",
                descripcion = "Resuelve los dos desafíos de aprendizaje.",
                estado = "Completados: ${avance.desafiosCompletados}/2"
            ) {
                seccionSeleccionada = SeccionUnidad.DESAFIOS
            }

            OpcionUnidadCard(
                icono = "📝",
                titulo = "Prueba final",
                descripcion = if (avance.desafiosCompletados == 2 || avance.pruebaCompletada) {
                    "Responde las ${unidad.pruebaFinal.size} preguntas para evaluar lo aprendido."
                } else {
                    "Completa primero los dos desafíos para desbloquear la prueba."
                },
                estado = if (avance.pruebaCompletada) {
                    "Completada · Mejor resultado: ${avance.mejorResultado ?: 0}%"
                } else if (avance.desafiosCompletados == 2) {
                    "Disponible"
                } else {
                    "Bloqueada"
                },
                habilitada = avance.desafiosCompletados == 2 || avance.pruebaCompletada
            ) {
                seccionSeleccionada = SeccionUnidad.PRUEBA
            }
        } else {
            OutlinedButton(
                onClick = { seccionSeleccionada = SeccionUnidad.INICIO },
                enabled = !guardando,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("← Volver a la unidad")
            }

            Text(
                nombreAsignatura,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                "Unidad ${unidad.numero}: ${unidad.titulo}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            when (seccionSeleccionada) {
                SeccionUnidad.CONTENIDO -> {
                    Text(
                        "Contenido educativo",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "¿Qué aprenderemos?",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(unidad.objetivoGeneral)

                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(9.dp)
                        ) {
                            Text(
                                "Objetivos de esta unidad",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            unidad.objetivos.forEachIndexed { index, objetivo ->
                                Text("${index + 1}. ${objetivo.descripcion}")
                            }
                        }
                    }

                    Text(
                        "Explicación",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            unidad.contenido,
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }

                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                "Apoyo visual",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                unidad.apoyoVisual,
                                modifier = Modifier.fillMaxWidth(),
                                fontSize = 25.sp,
                                lineHeight = 34.sp,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Text(
                                unidad.descripcionVisual,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    Text(
                        "Ejemplo guiado",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            unidad.ejemplo,
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }

                    Button(
                        onClick = { seccionSeleccionada = SeccionUnidad.ACTIVIDAD },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Ir a la actividad práctica")
                    }
                }

                SeccionUnidad.ACTIVIDAD -> {
                    Text(
                        "Actividad práctica",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text("Lee la pregunta y selecciona una respuesta.")

                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                unidad.actividad.enunciado,
                                style = MaterialTheme.typography.titleMedium
                            )
                            unidad.actividad.alternativas.forEachIndexed { index, alternativa ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    RadioButton(
                                        selected = respuestaActividad == index,
                                        onClick = {
                                            respuestaActividad = index
                                            mensajeActividad = null
                                        },
                                        enabled = !guardando && !avance.actividadCompletada
                                    )
                                    Text(alternativa)
                                }
                            }

                            if (avance.actividadCompletada) {
                                Text(
                                    "✓ Actividad completada",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            mensajeActividad?.let { Text(it) }

                            Button(
                                onClick = {
                                    if (respuestaActividad == unidad.actividad.indiceCorrecto) {
                                        scope.launch {
                                            guardando = true
                                            try {
                                                repository.registrarActividad(asignaturaId, unidadNumero)
                                                refrescarAvance()
                                                mensajeActividad =
                                                    "¡Muy bien! ${unidad.actividad.explicacion}"
                                            } catch (e: Exception) {
                                                error = "No se pudo guardar la actividad."
                                            } finally {
                                                guardando = false
                                            }
                                        }
                                    } else {
                                        mensajeActividad =
                                            "Inténtalo nuevamente. Revisa el contenido y vuelve a responder."
                                    }
                                },
                                enabled = respuestaActividad >= 0 &&
                                        !guardando && !cargando && !avance.actividadCompletada,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(if (guardando) "Guardando..." else "Comprobar actividad")
                            }
                        }
                    }
                }

                SeccionUnidad.DESAFIOS -> {
                    Text(
                        "Mis desafíos",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text("Completa ambos desafíos para desbloquear la prueba final.")

                    unidad.desafios.forEachIndexed { index, desafio ->
                        val completado = if (index == 0) {
                            avance.desafio1Completado
                        } else {
                            avance.desafio2Completado
                        }

                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(9.dp)
                            ) {
                                Text(
                                    "Desafío ${index + 1}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(desafio.enunciado)

                                desafio.alternativas.forEachIndexed { opcion, alternativa ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        RadioButton(
                                            selected = respuestasDesafios[index] == opcion,
                                            onClick = {
                                                respuestasDesafios =
                                                    respuestasDesafios + (index to opcion)
                                                mensajesDesafios = mensajesDesafios - index
                                            },
                                            enabled = !guardando && !completado
                                        )
                                        Text(alternativa)
                                    }
                                }

                                if (completado) {
                                    Text(
                                        "✓ Desafío completado",
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                mensajesDesafios[index]?.let { Text(it) }

                                Button(
                                    onClick = {
                                        if (respuestasDesafios[index] == desafio.indiceCorrecto) {
                                            scope.launch {
                                                guardando = true
                                                try {
                                                    repository.registrarDesafio(
                                                        asignaturaId,
                                                        unidadNumero,
                                                        index + 1
                                                    )
                                                    refrescarAvance()
                                                    mensajesDesafios = mensajesDesafios +
                                                            (index to "¡Correcto! ${desafio.explicacion}")
                                                } catch (e: Exception) {
                                                    error = "No se pudo guardar el desafío."
                                                } finally {
                                                    guardando = false
                                                }
                                            }
                                        } else {
                                            mensajesDesafios = mensajesDesafios +
                                                    (index to "Respuesta incorrecta. Inténtalo otra vez.")
                                        }
                                    },
                                    enabled = respuestasDesafios.containsKey(index) &&
                                            !guardando && !cargando && !completado,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Comprobar desafío")
                                }
                            }
                        }
                    }
                }

                SeccionUnidad.PRUEBA -> {
                    Text(
                        "Prueba final",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Responde las ${unidad.pruebaFinal.size} preguntas para finalizar esta unidad."
                    )

                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            unidad.pruebaFinal.forEachIndexed { index, pregunta ->
                                Text(
                                    "${index + 1}. ${pregunta.enunciado}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                pregunta.alternativas.forEachIndexed { opcion, alternativa ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        RadioButton(
                                            selected = respuestasPrueba[index] == opcion,
                                            onClick = {
                                                respuestasPrueba =
                                                    respuestasPrueba + (index to opcion)
                                                mensajePrueba = null
                                            },
                                            enabled = !guardando && !avance.pruebaCompletada
                                        )
                                        Text(alternativa)
                                    }
                                }
                            }

                            if (avance.pruebaCompletada) {
                                Text(
                                    "✓ Prueba final completada. Mejor resultado: ${avance.mejorResultado ?: 0}%",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            mensajePrueba?.let { Text(it) }

                            if (avance.desafiosCompletados < 2 && !avance.pruebaCompletada) {
                                Text(
                                    "Completa los dos desafíos para habilitar la prueba final.",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }

                            Button(
                                onClick = {
                                    val correctas = unidad.pruebaFinal.indices.count { index ->
                                        respuestasPrueba[index] ==
                                                unidad.pruebaFinal[index].indiceCorrecto
                                    }
                                    scope.launch {
                                        guardando = true
                                        try {
                                            repository.registrarEvaluacion(
                                                asignaturaId,
                                                unidadNumero,
                                                correctas,
                                                unidad.pruebaFinal.size
                                            )
                                            refrescarAvance()
                                            val porcentaje =
                                                correctas * 100 / unidad.pruebaFinal.size
                                            mensajePrueba =
                                                "Resultado: $correctas de ${unidad.pruebaFinal.size} correctas ($porcentaje%)."
                                        } catch (e: Exception) {
                                            error = "No se pudo guardar el resultado de la prueba."
                                        } finally {
                                            guardando = false
                                        }
                                    }
                                },
                                enabled = respuestasPrueba.size == unidad.pruebaFinal.size &&
                                        avance.desafiosCompletados == 2 &&
                                        !avance.pruebaCompletada &&
                                        !guardando && !cargando,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(if (guardando) "Guardando..." else "Finalizar prueba")
                            }
                        }
                    }
                }

                SeccionUnidad.INICIO -> Unit
            }
        }

        error?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        Text(
            "Contenido ficticio de demostración creado para esta aplicación.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun OpcionUnidadCard(
    icono: String,
    titulo: String,
    descripcion: String,
    estado: String,
    habilitada: Boolean = true,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                enabled = habilitada,
                onClick = onClick
            ),
        colors = CardDefaults.cardColors(
            containerColor = if (habilitada) {
                MaterialTheme.colorScheme.surfaceVariant
            } else {
                MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(icono, fontSize = 27.sp)

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    titulo,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    descripcion,
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    estado,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (habilitada) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    fontWeight = FontWeight.SemiBold
                )
            }

            Text(
                if (habilitada) "›" else "🔒",
                fontSize = 23.sp,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
