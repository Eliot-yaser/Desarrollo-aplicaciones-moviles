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
import com.example.mpazpro1.ui.componentes.asignaturasUi
import kotlinx.coroutines.CancellationException

@Composable
fun MiAvanceScreen(
    estudianteId: Int,
    onVolver: () -> Unit
) {

    val context = LocalContext.current

    val repository = remember(context, estudianteId) {
        ProgresoEstudianteRepository(
            context,
            estudianteId
        )
    }

    // ==========================================
    // ESTADOS DE LA PANTALLA
    // ==========================================

    var avances by remember(estudianteId) {
        mutableStateOf<List<AvanceAsignatura>>(emptyList())
    }

    var cargando by remember(estudianteId) {
        mutableStateOf(true)
    }

    var error by remember(estudianteId) {
        mutableStateOf<String?>(null)
    }

    var actualizar by remember(estudianteId) {
        mutableStateOf(0)
    }

    // ==========================================
    // RECUPERAR PROGRESO REAL DEL ESTUDIANTE
    // ==========================================

    LaunchedEffect(estudianteId, actualizar) {

        cargando = true
        error = null

        try {

            avances = repository.consultarTodos()

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            error = "No se pudo consultar tu progreso."

        } finally {

            cargando = false
        }
    }

    // ==========================================
    // CALCULAR INDICADORES GENERALES
    // ==========================================

    val progresoTotal = if (avances.isNotEmpty()) {

        avances.sumOf {
            it.progresoGeneral
        } / avances.size

    } else {
        0
    }

    val actividadesCompletadas = avances.count {
        it.actividadCompletada
    }

    val desafiosCompletados = avances.sumOf {
        it.desafiosCompletados
    }

    val totalDesafios = avances.sumOf {
        it.totalDesafios
    }

    val pruebasCompletadas = avances.count {
        it.pruebaCompletada
    }

    val materialesAbiertos = avances.sumOf {
        it.materialesAbiertos
    }

    // ==========================================
    // PANTALLA PRINCIPAL
    // ==========================================

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),

        verticalArrangement =
            Arrangement.spacedBy(16.dp)
    ) {

        OutlinedButton(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth()
        ) {

            Text("← Volver al panel Estudiante")
        }

        Text(
            text = "Mi avance",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = "¡Descubre cuánto has aprendido!",
            style = MaterialTheme.typography.bodyLarge
        )

        Text(
            text = "Consulta el progreso registrado en tus " +
                    "actividades, desafíos y evaluaciones.",

            style = MaterialTheme.typography.bodyMedium
        )

        OutlinedButton(
            onClick = {

                cargando = true
                actualizar++
            },

            enabled = !cargando,

            modifier = Modifier.fillMaxWidth()
        ) {

            Text("Actualizar progreso")
        }

        if (cargando) {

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

        if (!cargando && error == null && avances.isNotEmpty()) {

            HorizontalDivider()

            // ======================================
            // PROGRESO GENERAL DEL ESTUDIANTE
            // ======================================

            Text(
                text = "Mi progreso general",
                style = MaterialTheme.typography.titleMedium
            )

            Card(
                modifier = Modifier.fillMaxWidth(),

                colors = CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme.colorScheme.secondaryContainer
                )
            ) {

                Column(
                    modifier = Modifier.padding(16.dp),

                    verticalArrangement =
                        Arrangement.spacedBy(14.dp)
                ) {

                    Text(
                        text = "$progresoTotal%",

                        style =
                            MaterialTheme.typography.headlineLarge,

                        color =
                            MaterialTheme.colorScheme.primary
                    )

                    LinearProgressIndicator(
                        progress = {
                            progresoTotal / 100f
                        },

                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                    )

                    Text(
                        "Asignaturas: ${avances.size}"
                    )

                    Text(
                        "Actividades completadas: " +
                                "$actividadesCompletadas de ${avances.size}"
                    )

                    Text(
                        "Desafíos completados: " +
                                "$desafiosCompletados de $totalDesafios"
                    )

                    Text(
                        "Pruebas finales realizadas: " +
                                "$pruebasCompletadas de ${avances.size}"
                    )

                    Text(
                        "Materiales educativos abiertos: " +
                                "$materialesAbiertos"
                    )

                    Text(
                        "¡Sigue practicando y aprendiendo!"
                    )
                }
            }

            HorizontalDivider()

            // ======================================
            // PROGRESO POR ASIGNATURA
            // ======================================

            Text(
                text = "Avance por asignatura",
                style = MaterialTheme.typography.titleMedium
            )

            avances.forEach { avance ->

                val asignatura = asignaturasUi.firstOrNull {
                    it.id == avance.asignaturaId
                }

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp),

                        verticalArrangement =
                            Arrangement.spacedBy(14.dp)
                    ) {

                        Text(
                            text = asignatura?.nombre
                                ?: "Asignatura ${avance.asignaturaId}",

                            style =
                                MaterialTheme.typography.titleMedium,

                            color =
                                MaterialTheme.colorScheme.primary
                        )

                        Text(
                            text = "Avance: ${avance.progresoGeneral}%",

                            style =
                                MaterialTheme.typography.titleLarge
                        )

                        LinearProgressIndicator(
                            progress = {
                                avance.progresoGeneral / 100f
                            },

                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp),

                            color = asignatura?.color
                                ?: MaterialTheme.colorScheme.primary
                        )

                        HorizontalDivider()

                        Text(
                            text = "Mis actividades de aprendizaje",

                            style =
                                MaterialTheme.typography.titleMedium
                        )

                        EstadoAvance(
                            titulo = "Actividad educativa",
                            completado =
                                avance.actividadCompletada
                        )

                        EstadoAvance(
                            titulo = "Desafío 1",
                            completado =
                                avance.desafio1Completado
                        )

                        EstadoAvance(
                            titulo = "Desafío 2",
                            completado =
                                avance.desafio2Completado
                        )

                        EstadoAvance(
                            titulo = "Prueba final",
                            completado =
                                avance.pruebaCompletada
                        )

                        HorizontalDivider()

                        Text(
                            text = "Resultados de evaluación",

                            style =
                                MaterialTheme.typography.titleMedium
                        )

                        Text(
                            "Desafíos completados: " +
                                    "${avance.desafiosCompletados} de 2"
                        )

                        Text(
                            "Intentos terminados: " +
                                    "${avance.intentos} de " +
                                    ProgresoEstudianteRepository.MAX_INTENTOS
                        )

                        Text(
                            "Materiales abiertos: " +
                                    "${avance.materialesAbiertos}"
                        )

                        if (avance.evaluaciones.isEmpty()) {

                            Text(
                                "Todavía no has realizado la prueba final."
                            )

                        } else {

                            avance.mejorResultado?.let { mejor ->

                                Text(
                                    text = "Mejor resultado: $mejor%",

                                    style =
                                        MaterialTheme.typography.titleMedium,

                                    color =
                                        MaterialTheme.colorScheme.primary
                                )

                                LinearProgressIndicator(
                                    progress = {
                                        mejor / 100f
                                    },

                                    modifier =
                                        Modifier.fillMaxWidth()
                                )
                            }

                            avance.evaluaciones.forEach { resultado ->

                                Text(
                                    "Intento ${resultado.intento}: " +
                                            "${resultado.porcentaje}% " +
                                            "(${resultado.correctas} " +
                                            "de ${resultado.total} correctas)"
                                )
                            }
                        }

                        if (avance.progresoGeneral == 100) {

                            Text(
                                text = "✓ ¡Completaste todos los hitos!",

                                color =
                                    MaterialTheme.colorScheme.primary,

                                style =
                                    MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }
            }

            HorizontalDivider()

            // ======================================
            // MENSAJE FINAL
            // ======================================

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {

                Column(
                    modifier = Modifier.padding(16.dp),

                    verticalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {

                    Text(
                        text = "¡Tú puedes!",

                        style =
                            MaterialTheme.typography.titleLarge,

                        color =
                            MaterialTheme.colorScheme.primary
                    )

                    Text(
                        "Cada actividad es una oportunidad " +
                                "para aprender algo nuevo."
                    )

                    Text(
                        "Continúa explorando tus asignaturas " +
                                "y practicando con los desafíos."
                    )
                }
            }

            Text(
                text = "El avance se calcula según los cuatro " +
                        "hitos de cada asignatura. Cada hito " +
                        "completado equivale al 25%.",

                style = MaterialTheme.typography.bodySmall
            )

            Text(
                text = "Tu progreso se guarda en este dispositivo " +
                        "y está disponible sin conexión.",

                style = MaterialTheme.typography.bodySmall,

                color =
                    MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(Modifier.height(12.dp))
    }
}

// ==============================================
// ESTADO INDIVIDUAL DE CADA HITO DE APRENDIZAJE
// ==============================================

@Composable
private fun EstadoAvance(
    titulo: String,
    completado: Boolean
) {

    Column(
        verticalArrangement =
            Arrangement.spacedBy(6.dp)
    ) {

        Text(
            text = titulo,

            style =
                MaterialTheme.typography.bodyMedium
        )

        Text(
            text = if (completado) {

                "✓ Completado"

            } else {

                "◷ Pendiente"
            },

            color = if (completado) {

                MaterialTheme.colorScheme.primary

            } else {

                MaterialTheme.colorScheme.onSurfaceVariant
            },

            style =
                MaterialTheme.typography.bodySmall
        )

        LinearProgressIndicator(
            progress = {

                if (completado) {
                    1f
                } else {
                    0f
                }
            },

            modifier = Modifier.fillMaxWidth()
        )
    }
}