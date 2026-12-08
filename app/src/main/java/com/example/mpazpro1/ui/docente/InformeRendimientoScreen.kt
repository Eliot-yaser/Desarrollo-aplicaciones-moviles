package com.example.mpazpro1.ui.docente

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

private data class AsignaturaInformeDemo(
    val id: Int,
    val nombre: String,
    val unidades: List<String>
)

private data class EstudianteInformeDemo(
    val id: Int,
    val nombre: String,
    // Cada lista contiene el progreso de las unidades 1, 2 y 3.
    val progresosPorAsignatura: Map<Int, List<Int>>
)

private data class CursoInformeDemo(
    val id: Int,
    val nombre: String,
    val estudiantes: List<EstudianteInformeDemo>
)

private val asignaturasInformeDemo = listOf(
    AsignaturaInformeDemo(
        1,
        "Lenguaje y Comunicación",
        listOf(
            "Sonidos, letras y palabras",
            "Comprensión de textos",
            "Escritura y comunicación"
        )
    ),
    AsignaturaInformeDemo(
        2,
        "Matemática",
        listOf(
            "Números y conteo",
            "Adición y sustracción",
            "Figuras y patrones"
        )
    ),
    AsignaturaInformeDemo(
        3,
        "Ciencias Naturales",
        listOf(
            "Mi cuerpo y sus cuidados",
            "Los seres vivos",
            "Materiales y entorno"
        )
    ),
    AsignaturaInformeDemo(
        4,
        "Historia, Geografía y Cs. Sociales",
        listOf(
            "Mi identidad y familia",
            "Vida en comunidad",
            "Espacios y patrimonio"
        )
    )
)

/*
 * Datos ficticios sincronizados con los utilizados en MisCursosScreen.kt.
 * El promedio de las tres unidades determina el avance de cada asignatura.
 */
private val cursosInformeDemo = listOf(
    CursoInformeDemo(
        id = 1,
        nombre = "1° Básico A",
        estudiantes = listOf(
            EstudianteInformeDemo(
                1,
                "Estudiante 01",
                mapOf(
                    1 to listOf(90, 70, 70),
                    2 to listOf(70, 60, 65),
                    3 to listOf(90, 85, 80),
                    4 to listOf(75, 70, 65)
                )
            ),
            EstudianteInformeDemo(
                2,
                "Estudiante 02",
                mapOf(
                    1 to listOf(65, 50, 50),
                    2 to listOf(90, 80, 70),
                    3 to listOf(65, 60, 55),
                    4 to listOf(80, 75, 70)
                )
            ),
            EstudianteInformeDemo(
                3,
                "Estudiante 03",
                mapOf(
                    1 to listOf(100, 90, 85),
                    2 to listOf(80, 70, 65),
                    3 to listOf(75, 65, 65),
                    4 to listOf(95, 85, 85)
                )
            )
        )
    ),
    CursoInformeDemo(
        id = 2,
        nombre = "1° Básico B",
        estudiantes = listOf(
            EstudianteInformeDemo(
                4,
                "Estudiante 01B",
                mapOf(
                    1 to listOf(80, 75, 70),
                    2 to listOf(85, 80, 75),
                    3 to listOf(70, 65, 60),
                    4 to listOf(80, 85, 75)
                )
            ),
            EstudianteInformeDemo(
                5,
                "Estudiante 02B",
                mapOf(
                    1 to listOf(60, 55, 50),
                    2 to listOf(65, 60, 55),
                    3 to listOf(90, 85, 80),
                    4 to listOf(70, 65, 60)
                )
            ),
            EstudianteInformeDemo(
                6,
                "Estudiante 03B",
                mapOf(
                    1 to listOf(95, 90, 85),
                    2 to listOf(75, 80, 85),
                    3 to listOf(85, 80, 75),
                    4 to listOf(90, 90, 85)
                )
            )
        )
    )
)

private const val UMBRAL_APOYO_INFORME = 60

private fun estadoRendimientoInforme(porcentaje: Int): String = when {
    porcentaje >= 80 -> "Buen desempeño"
    porcentaje >= UMBRAL_APOYO_INFORME -> "En seguimiento"
    else -> "Requiere refuerzo"
}

private fun progresoEstudianteInforme(
    estudiante: EstudianteInformeDemo,
    asignaturaId: Int
): Int {
    val progresos = estudiante.progresosPorAsignatura[asignaturaId].orEmpty()
    return if (progresos.isEmpty()) 0 else progresos.average().roundToInt()
}

private fun progresoCursoInforme(
    curso: CursoInformeDemo,
    asignaturaId: Int
): Int {
    if (curso.estudiantes.isEmpty()) return 0
    return curso.estudiantes
        .map { progresoEstudianteInforme(it, asignaturaId) }
        .average()
        .roundToInt()
}

private fun cantidadPorReforzarInforme(
    curso: CursoInformeDemo,
    asignaturaId: Int
): Int = curso.estudiantes.count {
    progresoEstudianteInforme(it, asignaturaId) < UMBRAL_APOYO_INFORME
}

@Composable
fun InformeRendimientoScreen(
    onVolver: () -> Unit
) {
    var cursoSeleccionado by remember { mutableStateOf<CursoInformeDemo?>(null) }
    var asignaturaSeleccionadaId by remember { mutableIntStateOf(1) }
    var estudianteSeleccionado by remember { mutableStateOf<EstudianteInformeDemo?>(null) }

    val curso = cursoSeleccionado
    val asignatura = asignaturasInformeDemo.first { it.id == asignaturaSeleccionadaId }

    val estudiantesOrdenados = curso?.estudiantes.orEmpty().sortedByDescending {
        progresoEstudianteInforme(it, asignaturaSeleccionadaId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        OutlinedButton(
            onClick = {
                when {
                    estudianteSeleccionado != null -> estudianteSeleccionado = null
                    cursoSeleccionado != null -> {
                        cursoSeleccionado = null
                        asignaturaSeleccionadaId = 1
                    }
                    else -> onVolver()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                when {
                    estudianteSeleccionado != null -> "← Volver al rendimiento del curso"
                    cursoSeleccionado != null -> "← Volver a seleccionar curso"
                    else -> "← Volver al panel docente"
                }
            )
        }

        Text(
            text = when {
                estudianteSeleccionado != null -> "Informe individual"
                curso != null -> "Rendimiento · ${curso.nombre}"
                else -> "Informes de rendimiento"
            },
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Escuela Escritora Marcela Paz · Datos ficticios de demostración",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        when {
            curso == null -> {
                Text(
                    "Selecciona un curso",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "Elige el curso para consultar sus indicadores y el rendimiento de sus estudiantes.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                cursosInformeDemo.forEach { cursoDisponible ->
                    Card(
                        onClick = {
                            cursoSeleccionado = cursoDisponible
                            asignaturaSeleccionadaId = 1
                            estudianteSeleccionado = null
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                cursoDisponible.nombre,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text("Docente: docente1")
                            Text(
                                "${cursoDisponible.estudiantes.size} estudiantes registrados",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                "Consultar informe →",
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            estudianteSeleccionado == null -> {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            curso.nombre,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text("Docente: docente1")
                        Text("${curso.estudiantes.size} estudiantes registrados")
                    }
                }

                Text(
                    "Filtrar por asignatura",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    asignaturasInformeDemo.forEach { item ->
                        FilterChip(
                            selected = asignaturaSeleccionadaId == item.id,
                            onClick = { asignaturaSeleccionadaId = item.id },
                            label = { Text(item.nombre) }
                        )
                    }
                }

                val promedioCurso = progresoCursoInforme(curso, asignaturaSeleccionadaId)
                val porReforzar = cantidadPorReforzarInforme(curso, asignaturaSeleccionadaId)

                Text(
                    "Resumen de ${asignatura.nombre}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IndicadorInformeNuevo(
                        valor = "$promedioCurso%",
                        titulo = "Avance promedio",
                        modifier = Modifier.weight(1f)
                    )
                    IndicadorInformeNuevo(
                        valor = "${curso.estudiantes.size}",
                        titulo = "Estudiantes",
                        modifier = Modifier.weight(1f)
                    )
                    IndicadorInformeNuevo(
                        valor = "$porReforzar",
                        titulo = "Por reforzar",
                        modifier = Modifier.weight(1f)
                    )
                }
                Text(
                    "Rendimiento por estudiante",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "Selecciona un estudiante para revisar sus resultados por unidad.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                estudiantesOrdenados.forEach { estudiante ->
                    val porcentaje = progresoEstudianteInforme(estudiante, asignaturaSeleccionadaId)
                    Card(
                        onClick = { estudianteSeleccionado = estudiante },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    estudiante.nombre,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    "$porcentaje%",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            LinearProgressIndicator(
                                progress = { porcentaje / 100f },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                estadoRendimientoInforme(porcentaje),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                "Ver informe individual →",
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            else -> {
                val estudiante = estudianteSeleccionado!!
                val progresos = estudiante.progresosPorAsignatura[asignaturaSeleccionadaId].orEmpty()
                val promedio = progresoEstudianteInforme(estudiante, asignaturaSeleccionadaId)

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(curso.nombre, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("Estudiante: ${estudiante.nombre}")
                        Text("Asignatura: ${asignatura.nombre}")
                        Text("Docente: docente1")
                    }
                }

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Avance de la asignatura", fontWeight = FontWeight.SemiBold)
                            Text(
                                "$promedio%",
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        LinearProgressIndicator(
                            progress = { promedio / 100f },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            "Estado: ${estadoRendimientoInforme(promedio)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "Promedio de progreso de las tres unidades.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Text(
                    "Resultados por unidad",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                asignatura.unidades.forEachIndexed { index, titulo ->
                    val progreso = progresos.getOrNull(index) ?: 0
                    val objetivosCompletados = (progreso * 6 / 100.0).roundToInt()
                    val desafiosCompletados = when {
                        progreso >= 80 -> 2
                        progreso >= 60 -> 1
                        else -> 0
                    }
                    val notaPrueba = if (progreso >= 60) (progreso + 8).coerceAtMost(100) else null

                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                "Unidad ${index + 1}",
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Progreso")
                                Text("$progreso%", fontWeight = FontWeight.Bold)
                            }
                            LinearProgressIndicator(
                                progress = { progreso / 100f },
                                modifier = Modifier.fillMaxWidth()
                            )
                            HorizontalDivider()
                            Text("Objetivos completados: $objetivosCompletados de 6")
                            Text("Actividad: ${if (progreso >= 50) "Completada" else "Pendiente"}")
                            Text("Desafíos completados: $desafiosCompletados de 2")
                            Text("Prueba final: ${notaPrueba?.let { "$it%" } ?: "Pendiente"}")
                        }
                    }
                }

                val unidadMayor = progresos.indices.maxByOrNull { progresos[it] }
                val unidadMenor = progresos.indices.minByOrNull { progresos[it] }

                Text(
                    "Resumen pedagógico",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (unidadMayor != null) {
                            Text("Mayor avance: Unidad ${unidadMayor + 1} · ${asignatura.unidades[unidadMayor]}")
                        }
                        if (unidadMenor != null) {
                            Text("Prioridad de refuerzo: Unidad ${unidadMenor + 1} · ${asignatura.unidades[unidadMenor]}")
                        }
                        Text(
                            "Este informe utiliza datos ficticios de demostración y no representa resultados reales.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun IndicadorInformeNuevo(
    valor: String,
    titulo: String,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                valor,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Text(titulo, style = MaterialTheme.typography.labelSmall)
        }
    }
}
