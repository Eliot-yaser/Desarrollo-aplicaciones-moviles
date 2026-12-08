package com.example.mpazpro1.ui.estudiante

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.mpazpro1.data.repository.AvanceUnidad
import com.example.mpazpro1.data.repository.ProgresoUnidadRepository
import com.example.mpazpro1.ui.componentes.AsignaturaUi
import kotlinx.coroutines.CancellationException

@Composable
fun MiAvanceScreen(
    estudianteId: Int,
    asignatura: AsignaturaUi,
    onVolver: () -> Unit
) {
    val context = LocalContext.current
    val repository = remember(context, estudianteId) {
        ProgresoUnidadRepository(context, estudianteId)
    }

    var actualizar by remember(estudianteId, asignatura.id) {
        mutableIntStateOf(0)
    }
    var avances by remember(estudianteId, asignatura.id, actualizar) {
        mutableStateOf<Map<Int, AvanceUnidad>>(emptyMap())
    }
    var cargando by remember(estudianteId, asignatura.id, actualizar) {
        mutableStateOf(true)
    }
    var error by remember(estudianteId, asignatura.id, actualizar) {
        mutableStateOf(false)
    }

    LaunchedEffect(estudianteId, asignatura.id, actualizar) {
        cargando = true
        error = false
        try {
            avances = (1..3).associateWith { unidadNumero ->
                repository.consultar(asignatura.id, unidadNumero)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            error = true
        } finally {
            cargando = false
        }
    }

    val promedio = if (avances.size == 3) {
        avances.values.sumOf { it.progresoGeneral } / 3
    } else {
        0
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        OutlinedButton(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("← Volver a la asignatura")
        }

        Text(
            "Mi avance",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Text(asignatura.nombre, style = MaterialTheme.typography.titleLarge)

        OutlinedButton(
            onClick = { actualizar++ },
            enabled = !cargando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Actualizar progreso")
        }

        when {
            cargando -> LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            error -> Text(
                "No se pudo consultar el progreso. Intenta nuevamente.",
                color = MaterialTheme.colorScheme.error
            )
            else -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "Avance promedio de la asignatura",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            "$promedio%",
                            style = MaterialTheme.typography.headlineLarge
                        )
                        LinearProgressIndicator(
                            progress = { promedio / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp),
                            color = asignatura.color
                        )
                        Text("Promedio del progreso de las tres unidades.")
                    }
                }

                Text(
                    "Progreso por unidad",
                    style = MaterialTheme.typography.titleLarge
                )

                (1..3).forEach { numero ->
                    val avance = avances[numero] ?: AvanceUnidad()
                    val unidad = CatalogoUnidades.obtener(asignatura.id, numero)

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                "Unidad $numero",
                                color = asignatura.color,
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                unidad?.titulo ?: "Unidad $numero",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                "Avance: ${avance.progresoGeneral}%",
                                style = MaterialTheme.typography.titleMedium
                            )
                            LinearProgressIndicator(
                                progress = { avance.progresoGeneral / 100f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp),
                                color = asignatura.color
                            )
                            HorizontalDivider()
                            EstadoHito("Actividad práctica", avance.actividadCompletada)
                            EstadoHito("Desafío 1", avance.desafio1Completado)
                            EstadoHito("Desafío 2", avance.desafio2Completado)
                            EstadoHito("Prueba final", avance.pruebaCompletada)
                            avance.mejorResultado?.let {
                                Text("Mejor resultado de la prueba: $it%")
                            }
                        }
                    }
                }

                Text(
                    "Cada unidad considera cuatro hitos: una actividad, dos desafíos y una prueba final. Cada hito equivale al 25% del progreso de esa unidad.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun EstadoHito(
    titulo: String,
    completado: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(titulo, style = MaterialTheme.typography.bodyMedium)
        Text(
            if (completado) "✓ Completado" else "Pendiente",
            color = if (completado) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall
        )
    }
}
