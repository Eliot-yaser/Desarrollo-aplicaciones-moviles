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

private data class AsignaturaDemo(
    val id: Int,
    val nombre: String,
    val unidades: List<String>
)

private data class UnidadAvanceDemo(
    val numero: Int,
    val titulo: String,
    val progreso: Int,
    val objetivosCompletados: Int,
    val objetivosTotales: Int,
    val actividadCompletada: Boolean,
    val desafiosCompletados: Int,
    val notaPrueba: Int?
)

private data class AvanceAsignaturaDemo(
    val asignaturaId: Int,
    val unidades: List<UnidadAvanceDemo>
) {
    val progresoGeneral: Int
        get() = if (unidades.isEmpty()) 0
        else unidades.map { it.progreso }.average().roundToInt()
}

private data class EstudianteDemo(
    val id: Int,
    val nombre: String,
    val avances: Map<Int, AvanceAsignaturaDemo>
)

private data class CursoDemo(
    val id: Int,
    val nombre: String,
    val estudiantes: List<EstudianteDemo>
)

private val asignaturasDemo = listOf(
    AsignaturaDemo(
        1,
        "Lenguaje y Comunicación",
        listOf(
            "Sonidos, letras y palabras",
            "Comprensión de textos",
            "Escritura y comunicación"
        )
    ),
    AsignaturaDemo(
        2,
        "Matemática",
        listOf(
            "Números y conteo",
            "Adición y sustracción",
            "Figuras y patrones"
        )
    ),
    AsignaturaDemo(
        3,
        "Ciencias Naturales",
        listOf(
            "Mi cuerpo y sus cuidados",
            "Los seres vivos",
            "Materiales y entorno"
        )
    ),
    AsignaturaDemo(
        4,
        "Historia, Geografía y Cs. Sociales",
        listOf(
            "Mi identidad y familia",
            "Vida en comunidad",
            "Espacios y patrimonio"
        )
    )
)

private fun crearAvanceDemo(
    asignatura: AsignaturaDemo,
    progresos: List<Int>
): AvanceAsignaturaDemo {
    val unidades = asignatura.unidades.mapIndexed { index, titulo ->
        val progreso = progresos[index].coerceIn(0, 100)
        UnidadAvanceDemo(
            numero = index + 1,
            titulo = titulo,
            progreso = progreso,
            objetivosCompletados = (progreso * 6 / 100.0).roundToInt(),
            objetivosTotales = 6,
            actividadCompletada = progreso >= 50,
            desafiosCompletados = when {
                progreso >= 80 -> 2
                progreso >= 60 -> 1
                else -> 0
            },
            notaPrueba = if (progreso >= 60) (progreso + 8).coerceAtMost(100) else null
        )
    }
    return AvanceAsignaturaDemo(asignatura.id, unidades)
}

private fun crearEstudianteDemo(
    id: Int,
    nombre: String,
    progresosPorAsignatura: Map<Int, List<Int>>
): EstudianteDemo {
    val avances = progresosPorAsignatura.mapNotNull { (asignaturaId, progresos) ->
        val asignatura = asignaturasDemo.firstOrNull { it.id == asignaturaId }
            ?: return@mapNotNull null
        asignaturaId to crearAvanceDemo(asignatura, progresos)
    }.toMap()

    return EstudianteDemo(id, nombre, avances)
}

private val cursosDemo = listOf(
    CursoDemo(
        id = 1,
        nombre = "1° Básico A",
        estudiantes = listOf(
            crearEstudianteDemo(
                1,
                "Estudiante 01",
                mapOf(
                    1 to listOf(90, 70, 70),
                    2 to listOf(70, 60, 65),
                    3 to listOf(90, 85, 80),
                    4 to listOf(75, 70, 65)
                )
            ),
            crearEstudianteDemo(
                2,
                "Estudiante 02",
                mapOf(
                    1 to listOf(65, 50, 50),
                    2 to listOf(90, 80, 70),
                    3 to listOf(65, 60, 55),
                    4 to listOf(80, 75, 70)
                )
            ),
            crearEstudianteDemo(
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
    CursoDemo(
        id = 2,
        nombre = "1° Básico B",
        estudiantes = listOf(
            crearEstudianteDemo(
                4,
                "Estudiante 01B",
                mapOf(
                    1 to listOf(80, 75, 70),
                    2 to listOf(85, 80, 75),
                    3 to listOf(70, 65, 60),
                    4 to listOf(80, 85, 75)
                )
            ),
            crearEstudianteDemo(
                5,
                "Estudiante 02B",
                mapOf(
                    1 to listOf(60, 55, 50),
                    2 to listOf(65, 60, 55),
                    3 to listOf(90, 85, 80),
                    4 to listOf(70, 65, 60)
                )
            ),
            crearEstudianteDemo(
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

@Composable
fun MisCursosScreen(
    onVolver: () -> Unit
) {
    var cursoSeleccionado by remember { mutableStateOf<CursoDemo?>(null) }
    var asignaturaSeleccionadaId by remember { mutableIntStateOf(1) }
    var estudianteSeleccionado by remember { mutableStateOf<EstudianteDemo?>(null) }

    val curso = cursoSeleccionado
    val asignaturaSeleccionada = asignaturasDemo.first {
        it.id == asignaturaSeleccionadaId
    }

    val estudiantesOrdenados = curso?.estudiantes.orEmpty().sortedByDescending { estudiante ->
        estudiante.avances[asignaturaSeleccionadaId]?.progresoGeneral ?: 0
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
                    estudianteSeleccionado != null -> "← Volver a estudiantes"
                    cursoSeleccionado != null -> "← Volver a mis cursos"
                    else -> "← Volver al panel docente"
                }
            )
        }

        Text(
            text = when {
                estudianteSeleccionado != null -> "Seguimiento del estudiante"
                curso != null -> curso.nombre
                else -> "Mis cursos"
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

        if (curso == null) {
            Text(
                "Selecciona un curso",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                "Elige el curso que deseas revisar para consultar sus asignaturas y estudiantes.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            cursosDemo.forEach { cursoDisponible ->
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
                            "Seleccionar curso →",
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        } else if (estudianteSeleccionado == null) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(curso.nombre, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Docente: docente1")
                    Text(
                        "${curso.estudiantes.size} estudiantes registrados en este curso",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Text(
                "Selecciona una asignatura",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                asignaturasDemo.forEach { asignatura ->
                    FilterChip(
                        selected = asignaturaSeleccionadaId == asignatura.id,
                        onClick = { asignaturaSeleccionadaId = asignatura.id },
                        label = { Text(asignatura.nombre) }
                    )
                }
            }

            Text(
                "Estudiantes · ${asignaturaSeleccionada.nombre}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                "Selecciona un estudiante para revisar su avance por unidad.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            estudiantesOrdenados.forEach { estudiante ->
                val avance = estudiante.avances[asignaturaSeleccionadaId]
                val porcentaje = avance?.progresoGeneral ?: 0

                Card(
                    onClick = { estudianteSeleccionado = estudiante },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(9.dp)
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
                            "Ver seguimiento de ${asignaturaSeleccionada.nombre} →",
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        } else {
            val estudiante = estudianteSeleccionado!!
            val avance = estudiante.avances[asignaturaSeleccionadaId]
            val porcentaje = avance?.progresoGeneral ?: 0

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(curso.nombre, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Docente: docente1")
                    Text(
                        "${curso.estudiantes.size} estudiantes registrados en este curso",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Text(estudiante.nombre, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("Curso: ${curso.nombre}")
            Text("Asignatura: ${asignaturaSeleccionada.nombre}")

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Avance general de la asignatura", fontWeight = FontWeight.SemiBold)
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
                    Text("Detalle de las tres unidades de aprendizaje", style = MaterialTheme.typography.bodySmall)
                }
            }

            Text(
                "Progreso por unidad",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            avance?.unidades?.forEach { unidad ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "Unidad ${unidad.numero}",
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            unidad.titulo,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Progreso")
                            Text("${unidad.progreso}%", fontWeight = FontWeight.Bold)
                        }
                        LinearProgressIndicator(
                            progress = { unidad.progreso / 100f },
                            modifier = Modifier.fillMaxWidth()
                        )
                        HorizontalDivider()
                        Text("Objetivos: ${unidad.objetivosCompletados}/${unidad.objetivosTotales}")
                        Text("Actividad: ${if (unidad.actividadCompletada) "Completada" else "Pendiente"}")
                        Text("Desafíos: ${unidad.desafiosCompletados}/2 completados")
                        Text("Prueba final: ${unidad.notaPrueba?.let { "$it%" } ?: "Pendiente"}")
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
    }
}
