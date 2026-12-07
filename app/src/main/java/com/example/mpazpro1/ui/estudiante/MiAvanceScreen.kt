package com.example.mpazpro1.ui.estudiante

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.mpazpro1.data.repository.AvanceAsignatura
import com.example.mpazpro1.data.repository.ProgresoEstudianteRepository
import com.example.mpazpro1.ui.componentes.AsignaturaUi
import kotlinx.coroutines.CancellationException

// Lee únicamente el avance del estudiante en la asignatura seleccionada.
private data class EstadoConsultaAvance(
    val avance: AvanceAsignatura? = null,
    val error: Boolean = false
)

@Composable
private fun consultarAvance(
    estudianteId: Int,
    asignaturaId: Int,
    actualizar: Int
): EstadoConsultaAvance {
    val context = LocalContext.current
    val repository = remember(context, estudianteId) {
        ProgresoEstudianteRepository(context, estudianteId)
    }
    var estado by remember(estudianteId, asignaturaId, actualizar) {
        mutableStateOf(EstadoConsultaAvance())
    }

    LaunchedEffect(repository, asignaturaId, actualizar) {
        try {
            estado = EstadoConsultaAvance(avance = repository.consultar(asignaturaId))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            estado = EstadoConsultaAvance(error = true)
        }
    }
    return estado
}

// Resumen visible al entrar a cualquiera de las cuatro asignaturas.
@Composable
fun ResumenAvanceAsignatura(
    estudianteId: Int,
    asignatura: AsignaturaUi,
    onVerAvance: () -> Unit,
    modifier: Modifier = Modifier
) {
    var actualizar by remember(estudianteId, asignatura.id) { mutableStateOf(0) }
    val estado = consultarAvance(estudianteId, asignatura.id, actualizar)

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Mi avance en esta asignatura", style = MaterialTheme.typography.titleMedium)
            when {
                estado.error -> {
                    Text("No se pudo consultar tu progreso.", color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = { actualizar++ }) { Text("Reintentar") }
                }
                estado.avance == null -> LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                else -> {
                    val avance = estado.avance
                    Text("${avance.progresoGeneral}%", style = MaterialTheme.typography.headlineMedium)
                    LinearProgressIndicator(
                        progress = { avance.progresoGeneral / 100f },
                        modifier = Modifier.fillMaxWidth().height(8.dp),
                        color = asignatura.color
                    )
                    Text("Desafíos completados: ${avance.desafiosCompletados} de ${avance.totalDesafios}")
                    TextButton(onClick = { actualizar++ }) { Text("Actualizar progreso") }
                }
            }
            Button(onClick = onVerAvance, modifier = Modifier.fillMaxWidth()) {
                Text("Mi avance")
            }
        }
    }
}

// Detalle exclusivo de la asignatura seleccionada.
@Composable
fun MiAvanceScreen(
    estudianteId: Int,
    asignatura: AsignaturaUi,
    onVolver: () -> Unit
) {
    var actualizar by remember(estudianteId, asignatura.id) { mutableStateOf(0) }
    val estado = consultarAvance(estudianteId, asignatura.id, actualizar)

    Column(
        modifier = Modifier.fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        OutlinedButton(onClick = onVolver, modifier = Modifier.fillMaxWidth()) {
            Text("← Volver a la asignatura")
        }
        Text("Mi avance", style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary)
        Text(asignatura.nombre, style = MaterialTheme.typography.titleLarge)
        OutlinedButton(
            onClick = { actualizar++ },
            enabled = estado.avance != null || estado.error,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Actualizar progreso")
        }

        when {
            estado.error -> Text(
                "No se pudo consultar tu progreso. Intenta nuevamente.",
                color = MaterialTheme.colorScheme.error
            )
            estado.avance == null -> LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            else -> {
                val avance = estado.avance
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text("Avance: ${avance.progresoGeneral}%",
                            style = MaterialTheme.typography.headlineMedium)
                        LinearProgressIndicator(
                            progress = { avance.progresoGeneral / 100f },
                            modifier = Modifier.fillMaxWidth().height(8.dp),
                            color = asignatura.color
                        )
                        HorizontalDivider()
                        Text("Mis actividades de aprendizaje", style = MaterialTheme.typography.titleMedium)
                        EstadoAvance("Actividad educativa", avance.actividadCompletada)
                        EstadoAvance("Desafío 1", avance.desafio1Completado)
                        EstadoAvance("Desafío 2", avance.desafio2Completado)
                        EstadoAvance("Prueba final", avance.pruebaCompletada)
                        HorizontalDivider()
                        Text("Resultados de evaluación", style = MaterialTheme.typography.titleMedium)
                        Text("Desafíos completados: ${avance.desafiosCompletados} de ${avance.totalDesafios}")
                        Text("Intentos terminados: ${avance.intentos} de ${ProgresoEstudianteRepository.MAX_INTENTOS}")
                        Text("Materiales abiertos: ${avance.materialesAbiertos}")
                        if (avance.evaluaciones.isEmpty()) {
                            Text("Todavía no has realizado la prueba final.")
                        } else {
                            avance.mejorResultado?.let { mejor ->
                                Text("Mejor resultado: $mejor%",
                                    style = MaterialTheme.typography.titleMedium)
                                LinearProgressIndicator(
                                    progress = { mejor / 100f },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            avance.evaluaciones.forEach { resultado ->
                                Text("Intento ${resultado.intento}: ${resultado.porcentaje}% " +
                                    "(${resultado.correctas} de ${resultado.total} correctas)")
                            }
                        }
                        if (avance.progresoGeneral == 100) {
                            Text("✓ ¡Completaste todos los hitos!",
                                color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
                Text("Cada uno de los cuatro hitos completados equivale al 25% del avance.",
                    style = MaterialTheme.typography.bodySmall)
                Text("Tu progreso se guarda en este dispositivo y está disponible sin conexión.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun EstadoAvance(titulo: String, completado: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(titulo, style = MaterialTheme.typography.bodyMedium)
        Text(
            text = if (completado) "✓ Completado" else "◷ Pendiente",
            color = if (completado) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall
        )
        LinearProgressIndicator(
            progress = { if (completado) 1f else 0f },
            modifier = Modifier.fillMaxWidth()
        )
    }
}
