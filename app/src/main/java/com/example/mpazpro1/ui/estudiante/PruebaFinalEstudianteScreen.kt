package com.example.mpazpro1.ui.estudiante

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.mpazpro1.data.repository.AvanceAsignatura
import com.example.mpazpro1.data.repository.ProgresoEstudianteRepository
import com.example.mpazpro1.ui.componentes.asignaturasUi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.util.UUID

@Composable
fun PruebaFinalEstudianteScreen(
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

    val contenido = remember(asignaturaId) {
        aprendizajeDemo(asignaturaId)
    }

    val asignatura = asignaturasUi.firstOrNull {
        it.id == asignaturaId
    } ?: return

    val maxIntentos =
        ProgresoEstudianteRepository.MAX_INTENTOS

    // ==========================================
    // ESTADOS DE LA EVALUACION
    // ==========================================

    var avance by remember(estudianteId, asignaturaId) {
        mutableStateOf<AvanceAsignatura?>(null)
    }

    var etapa by rememberSaveable(estudianteId, asignaturaId) {
        mutableStateOf(0)
    }

    var respuestas by rememberSaveable(estudianteId, asignaturaId) {
        mutableStateOf(
            IntArray(contenido.preguntas.size) { -1 }
        )
    }

    var identificador by rememberSaveable(estudianteId, asignaturaId) {
        mutableStateOf("")
    }

    var cargando by remember {
        mutableStateOf(true)
    }

    var guardando by remember {
        mutableStateOf(false)
    }

    var error by remember {
        mutableStateOf<String?>(null)
    }

    var confirmarSalida by remember {
        mutableStateOf(false)
    }

    var recargar by remember {
        mutableStateOf(0)
    }

    val scroll = rememberScrollState()

    // ==========================================
    // RECUPERAR PROGRESO E INTENTOS GUARDADOS
    // ==========================================

    LaunchedEffect(estudianteId, asignaturaId, recargar) {

        cargando = true
        error = null

        try {

            val datos = repository.consultar(asignaturaId)

            avance = datos

            if (
                identificador.isNotBlank() &&
                datos.evaluaciones.any {
                    it.identificador == identificador
                }
            ) {
                etapa = 2
            } else if (etapa == 2) {
                etapa = 0
            }

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            error = "No se pudo consultar el progreso."

        } finally {

            cargando = false
        }
    }

    LaunchedEffect(etapa) {
        scroll.scrollTo(0)
    }

    val intentos = avance?.intentos ?: 0

    val desafiosCompletados =
        avance?.desafiosCompletados ?: 0

    val pruebaHabilitada =
        avance != null &&
                desafiosCompletados == 2 &&
                intentos < maxIntentos &&
                contenido.preguntas.isNotEmpty()

    // ==========================================
    // COMENZAR UNA EVALUACION
    // ==========================================

    fun comenzarPrueba() {

        if (!pruebaHabilitada || guardando || cargando) {
            return
        }

        respuestas = IntArray(
            contenido.preguntas.size
        ) { -1 }

        identificador = UUID.randomUUID().toString()

        error = null
        etapa = 1
    }

    // ==========================================
    // GUARDAR RESULTADO REAL
    // ==========================================

    fun terminarPrueba() {

        if (guardando || cargando || etapa != 1) {
            return
        }

        if (
            respuestas.isEmpty() ||
            respuestas.any { it < 0 }
        ) {
            return
        }

        val aciertos = contenido.preguntas.indices.count {
            respuestas[it] ==
                    contenido.preguntas[it].correcta
        }

        guardando = true
        error = null

        scope.launch {

            try {

                avance = repository.registrarEvaluacion(
                    asignaturaId = asignaturaId,
                    identificador = identificador,
                    correctas = aciertos,
                    total = respuestas.size
                )

                etapa = 2

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                error = e.message
                    ?: "No se pudo guardar el resultado."

            } finally {

                guardando = false
            }
        }
    }

    // ==========================================
    // CONTROL DE NAVEGACION
    // ==========================================

    fun salir() {

        if (guardando) return

        if (etapa == 1) {
            confirmarSalida = true
        } else {
            onVolver()
        }
    }

    BackHandler(
        enabled = etapa == 1 || guardando
    ) {
        salir()
    }

    // ==========================================
    // INTERFAZ PRINCIPAL
    // ==========================================

    Scaffold { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(scroll)
                .padding(20.dp),

            verticalArrangement =
                Arrangement.spacedBy(16.dp)
        ) {

            OutlinedButton(
                onClick = { salir() },
                enabled = !guardando
            ) {
                Text("← Volver a la asignatura")
            }

            Text(
                "Prueba final",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                asignatura.nombre,
                style = MaterialTheme.typography.titleLarge
            )

            Text(contenido.unidad)

            if (cargando || guardando) {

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

            if (!cargando && avance == null) {

                OutlinedButton(
                    onClick = { recargar++ },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Volver a consultar")
                }
            }

            if (!cargando && avance != null) {

                when (etapa) {

                    // ==========================
                    // ETAPA 0: PRESENTACION
                    // ==========================

                    0 -> {

                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement =
                                    Arrangement.spacedBy(10.dp)
                            ) {

                                Text(
                                    text = if (pruebaHabilitada) {
                                        "✓ Prueba disponible"
                                    } else {
                                        "Prueba bloqueada"
                                    },

                                    style = MaterialTheme.typography
                                        .titleMedium,

                                    color = if (pruebaHabilitada) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.error
                                    }
                                )

                                Text(
                                    "Desafíos completados: " +
                                            "$desafiosCompletados de 2"
                                )

                                Text(
                                    "Intentos terminados: " +
                                            "$intentos de $maxIntentos"
                                )

                                Text(
                                    "Objetivo: ${contenido.objetivo}"
                                )

                                if (desafiosCompletados < 2) {

                                    Text(
                                        "Debes completar los dos desafíos " +
                                                "para habilitar la prueba final."
                                    )
                                }

                                if (intentos >= maxIntentos) {

                                    Text(
                                        "Alcanzaste el límite de intentos."
                                    )
                                }

                                avance?.mejorResultado?.let {

                                    Text(
                                        "Mejor resultado: $it%",
                                        color =
                                            MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        Text(
                            "Lee cada pregunta y selecciona una respuesta. " +
                                    "Son ${contenido.preguntas.size} preguntas."
                        )

                        Button(
                            onClick = { comenzarPrueba() },
                            enabled = pruebaHabilitada,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Comenzar prueba")
                        }

                        avance?.evaluaciones?.forEach { resultado ->

                            Card(
                                modifier = Modifier.fillMaxWidth()
                            ) {

                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement =
                                        Arrangement.spacedBy(8.dp)
                                ) {

                                    Text(
                                        "Resultado del intento ${resultado.intento}",
                                        style = MaterialTheme.typography
                                            .titleMedium
                                    )

                                    Text(
                                        "Correctas: ${resultado.correctas} " +
                                                "de ${resultado.total}"
                                    )

                                    Text(
                                        "Resultado: ${resultado.porcentaje}%"
                                    )
                                }
                            }
                        }
                    }

                    // ==========================
                    // ETAPA 1: RESPONDER PRUEBA
                    // ==========================

                    1 -> {

                        Text(
                            "Intento ${intentos + 1} de $maxIntentos"
                        )

                        Text(
                            "${respuestas.count { it >= 0 }} " +
                                    "de ${respuestas.size} respondidas"
                        )

                        LinearProgressIndicator(
                            progress = {

                                if (respuestas.isNotEmpty()) {

                                    respuestas.count { it >= 0 }
                                        .toFloat() / respuestas.size

                                } else {
                                    0f
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )

                        contenido.preguntas.forEachIndexed {
                                indice, pregunta ->

                            Card(
                                modifier = Modifier.fillMaxWidth()
                            ) {

                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement =
                                        Arrangement.spacedBy(8.dp)
                                ) {

                                    Text(
                                        "${indice + 1}. ${pregunta.texto}",
                                        style = MaterialTheme.typography
                                            .titleMedium
                                    )

                                    pregunta.alternativas.forEachIndexed {
                                            opcion, texto ->

                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .selectable(
                                                    selected =
                                                        respuestas[indice] == opcion,

                                                    enabled = !guardando,

                                                    role = Role.RadioButton,

                                                    onClick = {

                                                        respuestas =
                                                            respuestas.copyOf()
                                                                .also {
                                                                    it[indice] = opcion
                                                                }
                                                    }
                                                )
                                                .padding(vertical = 8.dp),

                                            verticalAlignment =
                                                Alignment.CenterVertically
                                        ) {

                                            RadioButton(
                                                selected =
                                                    respuestas[indice] == opcion,

                                                onClick = null,

                                                enabled = !guardando
                                            )

                                            Spacer(Modifier.width(12.dp))

                                            Text(
                                                texto,
                                                style =
                                                    MaterialTheme.typography
                                                        .bodyLarge
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = { terminarPrueba() },

                            enabled =
                                !guardando &&
                                        respuestas.isNotEmpty() &&
                                        respuestas.all { it >= 0 },

                            modifier = Modifier.fillMaxWidth()
                        ) {

                            Text(
                                if (guardando) {

                                    "Guardando resultado..."

                                } else {

                                    "Terminar y guardar resultado"
                                }
                            )
                        }

                        if (respuestas.any { it < 0 }) {

                            Text(
                                "Responde todas las preguntas " +
                                        "para ver tus resultados."
                            )
                        }
                    }

                    // ==========================
                    // ETAPA 2: RESULTADOS
                    // ==========================

                    2 -> {

                        val resultadoGuardado =
                            avance?.evaluaciones?.firstOrNull {
                                it.identificador == identificador
                            }

                        if (resultadoGuardado != null) {

                            val aciertos =
                                resultadoGuardado.correctas

                            val total =
                                resultadoGuardado.total

                            val porcentaje =
                                resultadoGuardado.porcentaje

                            Text(
                                "¡Terminaste!",
                                style = MaterialTheme.typography
                                    .headlineSmall
                            )

                            Card(
                                modifier = Modifier.fillMaxWidth(),

                                colors = CardDefaults.cardColors(
                                    containerColor =
                                        MaterialTheme.colorScheme
                                            .secondaryContainer
                                )
                            ) {

                                Column(
                                    modifier = Modifier.padding(20.dp),

                                    verticalArrangement =
                                        Arrangement.spacedBy(12.dp)
                                ) {

                                    Text(
                                        "$porcentaje%",
                                        style =
                                            MaterialTheme.typography
                                                .headlineLarge,

                                        color =
                                            MaterialTheme.colorScheme.primary
                                    )

                                    LinearProgressIndicator(
                                        progress = {
                                            porcentaje / 100f
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    Text("Correctas: $aciertos")

                                    Text(
                                        "Incorrectas: ${total - aciertos}"
                                    )

                                    Text("Total de preguntas: $total")

                                    Text(
                                        "✓ Resultado guardado correctamente"
                                    )

                                    Text(
                                        "Mejor resultado: " +
                                                "${avance?.mejorResultado ?: 0}%"
                                    )
                                }
                            }

                            Text(
                                if (aciertos == total) {

                                    "¡Muy bien! Sigue aprendiendo."

                                } else {

                                    "¡Buen esfuerzo! Revisa las respuestas " +
                                            "y continúa practicando."
                                }
                            )

                            contenido.preguntas.forEachIndexed {
                                    indice, pregunta ->

                                val elegida =
                                    respuestas.getOrNull(indice)

                                val correcta =
                                    elegida == pregunta.correcta

                                Card(
                                    modifier = Modifier.fillMaxWidth()
                                ) {

                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement =
                                            Arrangement.spacedBy(8.dp)
                                    ) {

                                        Text(
                                            "${indice + 1}. ${pregunta.texto}",

                                            style = MaterialTheme.typography
                                                .titleMedium
                                        )

                                        if (
                                            elegida != null &&
                                            elegida in pregunta.alternativas.indices
                                        ) {

                                            Text(
                                                if (correcta) {

                                                    "✓ Respuesta correcta"

                                                } else {

                                                    "Respuesta incorrecta"
                                                },

                                                color = if (correcta) {

                                                    MaterialTheme.colorScheme
                                                        .primary

                                                } else {

                                                    MaterialTheme.colorScheme
                                                        .error
                                                }
                                            )

                                            Text(
                                                "Elegiste: " +
                                                        pregunta.alternativas[elegida]
                                            )
                                        }

                                        Text(
                                            "Respuesta correcta: " +
                                                    pregunta.alternativas[
                                                        pregunta.correcta
                                                    ]
                                        )

                                        Text(pregunta.explicacion)
                                    }
                                }
                            }

                            Text(
                                "Intentos terminados: " +
                                        "$intentos de $maxIntentos"
                            )

                            Button(
                                onClick = { comenzarPrueba() },
                                enabled = pruebaHabilitada,
                                modifier = Modifier.fillMaxWidth()
                            ) {

                                Text("Repetir prueba")
                            }

                            if (intentos >= maxIntentos) {

                                Text(
                                    "Prueba bloqueada: alcanzaste " +
                                            "el límite de intentos."
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = onVolver,
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            Text("Volver a mis objetivos")
                        }
                    }
                }
            }

            HorizontalDivider()

            Text(
                "Los resultados y los intentos terminados " +
                        "se guardan en este dispositivo.",

                style = MaterialTheme.typography.bodySmall,

                color =
                    MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    // ==========================================
    // CONFIRMACION DE SALIDA
    // ==========================================

    if (confirmarSalida) {

        AlertDialog(
            onDismissRequest = {
                confirmarSalida = false
            },

            title = {
                Text("¿Salir de la prueba?")
            },

            text = {
                Text(
                    "Este intento incompleto no se guardará. " +
                            "Puedes quedarte y terminar tus respuestas."
                )
            },

            confirmButton = {

                TextButton(
                    onClick = {
                        confirmarSalida = false
                        onVolver()
                    }
                ) {
                    Text("Salir")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        confirmarSalida = false
                    }
                ) {
                    Text("Seguir respondiendo")
                }
            }
        )
    }
}