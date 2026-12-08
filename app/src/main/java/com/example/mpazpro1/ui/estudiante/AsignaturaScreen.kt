
package com.example.mpazpro1.ui.estudiante

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mpazpro1.data.repository.AvanceUnidad
import com.example.mpazpro1.data.repository.ProgresoUnidadRepository
import com.example.mpazpro1.ui.componentes.AsignaturaUi
import kotlinx.coroutines.CancellationException

@Composable
fun AsignaturaScreen(
    asignatura: AsignaturaUi,
    estudianteId: Int,
    onVolver: () -> Unit,
    onVerAvance: () -> Unit,
    onSeleccionarUnidad: (Int) -> Unit
) {

    val context = LocalContext.current

    val repository = remember(context, estudianteId) {
        ProgresoUnidadRepository(context, estudianteId)
    }

    val unidades = remember(asignatura.id) {
        CatalogoUnidades.porAsignatura(asignatura.id)
    }

    var avances by remember(estudianteId, asignatura.id) {
        mutableStateOf<Map<Int, AvanceUnidad>>(emptyMap())
    }

    var cargando by remember(estudianteId, asignatura.id) {
        mutableStateOf(true)
    }

    var error by remember(estudianteId, asignatura.id) {
        mutableStateOf<String?>(null)
    }

    // Unidad seleccionada: inicialmente se muestra la primera.
    var unidadSeleccionadaNumero by remember(asignatura.id) {
        mutableStateOf(unidades.firstOrNull()?.numero ?: 1)
    }

    // Consultar el progreso de todas las unidades.
    LaunchedEffect(estudianteId, asignatura.id) {

        cargando = true
        error = null

        try {

            avances = unidades.associate { unidad ->
                unidad.numero to repository.consultar(
                    asignatura.id,
                    unidad.numero
                )
            }

        } catch (e: CancellationException) {
            throw e

        } catch (e: Exception) {
            error = "No se pudo consultar el progreso de las unidades."

        } finally {
            cargando = false
        }
    }

    val unidadSeleccionada = unidades.firstOrNull {
        it.numero == unidadSeleccionadaNumero
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {

            // ======================================
            // ENCABEZADO
            // ======================================

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(asignatura.color)
                    .padding(8.dp),

                verticalAlignment = Alignment.CenterVertically
            ) {

                IconButton(onClick = onVolver) {

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver",
                        tint = Color.White
                    )
                }

                Text(
                    text = asignatura.nombre,
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(16.dp))

            // ======================================
            // AVANCE DE LA ASIGNATURA
            // ======================================

            OutlinedButton(
                onClick = onVerAvance,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Text("Mi avance en esta asignatura")
            }

            Spacer(Modifier.height(22.dp))

            // ======================================
            // UNIDADES DE APRENDIZAJE
            // ======================================

            Text(
                text = "Unidades de aprendizaje",
                modifier = Modifier.padding(horizontal = 16.dp),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Selecciona una unidad para revisar sus contenidos y actividades.",
                modifier = Modifier.padding(
                    horizontal = 16.dp,
                    vertical = 6.dp
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(12.dp))

            if (cargando) {

                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                )
            }

            error?.let {

                Text(
                    text = it,
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.error
                )
            }

            // ======================================
            // SELECTOR DE UNIDADES
            // ======================================

            if (unidadSeleccionada != null) {

                val indiceSeleccionado = unidades.indexOfFirst {
                    it.numero == unidadSeleccionadaNumero
                }.coerceAtLeast(0)

                TabRow(
                    selectedTabIndex = indiceSeleccionado,
                    containerColor = MaterialTheme.colorScheme.background,
                    contentColor = asignatura.color
                ) {

                    unidades.forEach { unidad ->

                        Tab(
                            selected = unidad.numero == unidadSeleccionadaNumero,

                            onClick = {
                                unidadSeleccionadaNumero = unidad.numero
                            },

                            text = {
                                Text("Unidad ${unidad.numero}")
                            }
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                // ======================================
                // CONTENIDO DE LA UNIDAD SELECCIONADA
                // ======================================

                val avance = avances[unidadSeleccionada.numero]
                    ?: AvanceUnidad()

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),

                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {

                        Text(
                            text = "UNIDAD ${unidadSeleccionada.numero}",
                            color = asignatura.color,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = unidadSeleccionada.titulo,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = unidadSeleccionada.resumen,
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Spacer(Modifier.height(4.dp))

                        // PROGRESO

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Text(
                                "Mi progreso",
                                style = MaterialTheme.typography.bodyMedium
                            )

                            Text(
                                "${avance.progresoGeneral}%",
                                color = asignatura.color,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        LinearProgressIndicator(
                            progress = {
                                (avance.progresoGeneral.coerceIn(0, 100)) / 100f
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp),
                            color = asignatura.color
                        )

                        Spacer(Modifier.height(4.dp))

                        // RESUMEN DE CONTENIDOS

                        Text(
                            text = "${unidadSeleccionada.objetivos.size} objetivos  ·  " +
                                    "Desafíos: ${unidadSeleccionada.desafios.size}  ·  " +
                                    "Prueba final: ${unidadSeleccionada.pruebaFinal.size} preguntas",

                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(Modifier.height(4.dp))

                        // INGRESAR A LA UNIDAD

                        Button(
                            onClick = {
                                onSeleccionarUnidad(unidadSeleccionada.numero)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = asignatura.color
                            )
                        ) {

                            Text("Ingresar a la unidad")
                        }
                    }
                }

            } else {

                Text(
                    text = "No hay unidades disponibles para esta asignatura.",
                    modifier = Modifier.padding(16.dp)
                )
            }

            Spacer(Modifier.height(24.dp))

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(Modifier.height(16.dp))

            // ======================================
            // MATERIALES EDUCATIVOS
            // ======================================

            Text(
                text = "Material educativo disponible",
                modifier = Modifier.padding(horizontal = 16.dp),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(Modifier.height(12.dp))

            MaterialesEstudiante(
                asignaturaId = asignatura.id,
                estudianteId = estudianteId
            )

            Spacer(Modifier.height(24.dp))
        }
    }
}
