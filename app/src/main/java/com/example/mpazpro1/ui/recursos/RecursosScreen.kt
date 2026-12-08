package com.example.mpazpro1.ui.recursos

import android.content.Context
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.mpazpro1.data.local.EstadoRecurso
import com.example.mpazpro1.data.remote.RecursoRemoto
import com.example.mpazpro1.ui.componentes.asignaturasUi
import com.example.mpazpro1.ui.estudiante.CatalogoUnidades
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File

private const val MAX_PDF = 5 * 1024 * 1024

private data class ArchivoPdf(
    val nombre: String,
    val contenido: ByteArray
)

@Composable
fun RecursosScreen(
    viewModel: RecursosViewModel,
    onVolver: () -> Unit
) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val publicados by viewModel.publicados.collectAsState()
    val misRecursos by viewModel.misRecursos.collectAsState()
    val pendientes by viewModel.pendientes.collectAsState()
    val procesando by viewModel.procesando.collectAsState()
    val mensaje by viewModel.mensaje.collectAsState()

    var seccion by rememberSaveable {
        mutableStateOf("")
    }

    var creando by rememberSaveable {
        mutableStateOf(false)
    }

    var recursoRevision by remember {
        mutableStateOf<RecursoRemoto?>(null)
    }

    var titulo by rememberSaveable {
        mutableStateOf("")
    }

    var descripcion by rememberSaveable {
        mutableStateOf("")
    }

    var asignaturaId by rememberSaveable { mutableStateOf(0) }
    var unidadNumero by rememberSaveable { mutableStateOf(0) }

    val unidades = remember(asignaturaId) {
        CatalogoUnidades.porAsignatura(asignaturaId)
    }
    val scrollState = rememberScrollState()
    LaunchedEffect(creando, seccion, recursoRevision?.id) {
        scrollState.scrollTo(0)
    }

    var observacion by rememberSaveable {
        mutableStateOf("")
    }

    var archivo by remember {
        mutableStateOf<ArchivoPdf?>(null)
    }

    var leyendoArchivo by remember {
        mutableStateOf(false)
    }

    var errorArchivo by remember {
        mutableStateOf<String?>(null)
    }

    var pdfRevision by remember {
        mutableStateOf<ByteArray?>(null)
    }

    val ocupado = procesando || leyendoArchivo

    val snackbar = remember {
        SnackbarHostState()
    }

    // ==========================================
    // SELECTOR DE ARCHIVOS PDF
    // ==========================================

    val selectorPdf = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->

        if (uri != null) {

            leyendoArchivo = true
            archivo = null
            errorArchivo = null

            scope.launch {

                try {

                    archivo = withContext(Dispatchers.IO) {
                        leerArchivoPdf(context, uri)
                    }

                } catch (e: CancellationException) {

                    throw e

                } catch (e: Exception) {

                    errorArchivo = e.message
                        ?: "No se pudo leer el archivo PDF"

                } finally {

                    leyendoArchivo = false
                }
            }
        }
    }

    LaunchedEffect(mensaje) {

        mensaje?.let {

            snackbar.showSnackbar(it)
            viewModel.limpiarMensaje()
        }
    }

    fun volver() {

        if (ocupado) return

        when {

            pdfRevision != null -> {
                pdfRevision = null
            }

            creando -> {
                creando = false
                archivo = null
                errorArchivo = null
            }

            recursoRevision != null -> {
                recursoRevision = null
            }

            seccion.isNotEmpty() -> {
                seccion = ""
            }

            else -> onVolver()
        }
    }

    BackHandler(
        enabled = creando ||
                recursoRevision != null ||
                seccion.isNotEmpty() ||
                ocupado
    ) {
        volver()
    }

    // ==========================================
    // PANTALLA PRINCIPAL
    // ==========================================

    Scaffold(
        snackbarHost = {
            SnackbarHost(snackbar)
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(scrollState)
                .padding(20.dp),
            verticalArrangement =
                Arrangement.spacedBy(14.dp)
        ) {

            OutlinedButton(
                onClick = { volver() },
                enabled = !ocupado
            ) {
                Text("← Volver")
            }

            Text(
                text = when {

                    creando -> "Agregar recurso"

                    recursoRevision != null ->
                        "Revisar recurso"

                    seccion.isNotEmpty() -> seccion

                    else -> "Recursos educativos"
                },
                style =
                    MaterialTheme.typography.headlineSmall,
                color =
                    MaterialTheme.colorScheme.primary
            )

            Text(
                text = "Cuenta: ${viewModel.usuario.nombre}",
                style =
                    MaterialTheme.typography.bodyMedium
            )

            HorizontalDivider()

            if (ocupado) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // ======================================
            // FORMULARIO PARA CARGAR MATERIAL
            // ======================================

            if (creando) {

                OutlinedTextField(
                    value = titulo,
                    onValueChange = {

                        if (it.length <= 200) {
                            titulo = it
                        }
                    },
                    label = {
                        Text("Título del recurso")
                    },
                    enabled = !ocupado,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = descripcion,
                    onValueChange = {

                        if (it.length <= 5000) {
                            descripcion = it
                        }
                    },
                    label = {
                        Text("Descripción o contenido")
                    },
                    enabled = !ocupado,
                    minLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )

                SelectorRecurso(
                    etiqueta = "Asignatura",
                    opciones = asignaturasUi.map { it.id to it.nombre },
                    seleccionado = asignaturaId,
                    habilitado = !ocupado,
                    textoVacio = "Seleccionar asignatura",
                    onSeleccionar = { id ->
                        if (asignaturaId != id) {
                            asignaturaId = id
                            unidadNumero = 0
                        }
                    }
                )

                SelectorRecurso(
                    etiqueta = "Unidad de aprendizaje",
                    opciones = unidades.map { it.numero to "Unidad ${it.numero} · ${it.titulo}" },
                    seleccionado = unidadNumero,
                    habilitado = !ocupado && asignaturaId != 0 && unidades.isNotEmpty(),
                    textoVacio = if (asignaturaId == 0) "Selecciona primero una asignatura" else "Seleccionar unidad",
                    onSeleccionar = { unidadNumero = it }
                )

                HorizontalDivider()

                Text(
                    "Material educativo PDF",
                    style =
                        MaterialTheme.typography.titleMedium
                )

                Text(
                    "Selecciona un archivo PDF de hasta 5 MB.",
                    style =
                        MaterialTheme.typography.bodySmall
                )

                OutlinedButton(
                    onClick = {

                        selectorPdf.launch(
                            arrayOf("application/pdf")
                        )
                    },
                    enabled = !ocupado,
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text(
                        if (archivo == null) {
                            "Seleccionar PDF"
                        } else {
                            "Cambiar archivo PDF"
                        }
                    )
                }

                archivo?.let { seleccionado ->

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor =
                                MaterialTheme.colorScheme
                                    .secondaryContainer
                        )
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement =
                                Arrangement.spacedBy(6.dp)
                        ) {

                            Text("Archivo seleccionado")

                            Text(
                                seleccionado.nombre,
                                style =
                                    MaterialTheme.typography
                                        .titleMedium
                            )

                            Text(
                                "Tamaño: ${
                                    seleccionado.contenido.size / 1024
                                } KB"
                            )

                            TextButton(
                                onClick = {
                                    archivo = null
                                },
                                enabled = !ocupado
                            ) {
                                Text("Quitar archivo")
                            }
                        }
                    }
                }

                errorArchivo?.let {

                    Text(
                        text = it,
                        color =
                            MaterialTheme.colorScheme.error
                    )
                }

                Text(
                    if (viewModel.esUtp) {

                        "El recurso quedará publicado directamente."

                    } else {

                        "UTP debe revisar el recurso antes de publicarlo."
                    }
                )

                Button(
                    onClick = {

                        val seleccionado = archivo

                        if (seleccionado != null) {

                            viewModel.crearRecurso(
                                titulo = titulo,
                                descripcion = descripcion,
                                asignaturaId = asignaturaId,
                                unidad = "Unidad $unidadNumero",
                                nombreArchivo =
                                    seleccionado.nombre,
                                contenido =
                                    seleccionado.contenido,

                                onCreado = {

                                    creando = false
                                    titulo = ""
                                    descripcion = ""
                                    archivo = null
                                    errorArchivo = null

                                    seccion = ""
                                    asignaturaId = 0
                                    unidadNumero = 0
                                }
                            )
                        }
                    },

                    enabled = !ocupado &&
                            titulo.isNotBlank() &&
                            descripcion.isNotBlank() &&
                            asignaturaId != 0 &&
                            unidades.any { it.numero == unidadNumero } &&
                            archivo != null,

                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text(
                        when {

                            procesando -> "Guardando..."

                            viewModel.esUtp ->
                                "Publicar recurso"

                            else -> "Enviar a revisión"
                        }
                    )
                }

                // ======================================
                // UTP: REVISAR MATERIAL EDUCATIVO
                // ======================================

            } else if (recursoRevision != null) {

                val recurso = recursoRevision!!

                Text(
                    recurso.titulo,
                    style =
                        MaterialTheme.typography.titleLarge
                )

                Text(recurso.descripcion)

                Text(
                    "Asignatura: " + (
                            asignaturasUi
                                .firstOrNull {
                                    it.id == recurso.asignaturaId
                                }
                                ?.nombre ?: "Sin asignatura"
                            )
                )

                Text("Unidad: ${recurso.unidad ?: "Sin unidad asignada"}")

                Text(
                    "Enviado por: ${recurso.autorNombre}"
                )

                Text(
                    "Archivo: ${recurso.nombreArchivo}"
                )

                OutlinedButton(
                    onClick = {

                        viewModel.obtenerPdfUtp(
                            recursoId = recurso.id,

                            onPdf = { contenido ->
                                pdfRevision = contenido
                            }
                        )
                    },
                    enabled = !ocupado,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Visualizar material PDF")
                }

                HorizontalDivider()

                OutlinedTextField(
                    value = observacion,
                    onValueChange = {
                        observacion = it
                    },
                    enabled = !ocupado,
                    label = {
                        Text("Observación de UTP")
                    },
                    supportingText = {
                        Text("Obligatoria si rechazas el recurso.")
                    },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {

                        viewModel.revisarRecurso(
                            recursoId = recurso.id,
                            aprobar = true,
                            observacion = observacion,

                            onRevisado = {
                                recursoRevision = null
                            }
                        )
                    },
                    enabled = !ocupado,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Aprobar y publicar")
                }

                OutlinedButton(
                    onClick = {

                        viewModel.revisarRecurso(
                            recursoId = recurso.id,
                            aprobar = false,
                            observacion = observacion,

                            onRevisado = {
                                recursoRevision = null
                            }
                        )
                    },

                    enabled = !ocupado &&
                            observacion.isNotBlank(),

                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Rechazar")
                }

                // ======================================
                // LISTADO DE RECURSOS
                // ======================================

            } else if (seccion.isEmpty()) {

                Button(
                    onClick = {
                        titulo = ""
                        descripcion = ""
                        asignaturaId = 0
                        unidadNumero = 0
                        archivo = null
                        errorArchivo = null
                        creando = true
                    },
                    enabled = !ocupado,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Agregar recurso")
                }

                Text("¿Qué quieres hacer?", style = MaterialTheme.typography.titleMedium)

                OpcionRecursos("Publicados", "Consultar materiales autorizados", publicados.size, !ocupado) {
                    seccion = "Publicados"
                    viewModel.cargarRecursos()
                }
                OpcionRecursos("Mis recursos", "Consultar tus materiales y su estado", misRecursos.size, !ocupado) {
                    seccion = "Mis recursos"
                    viewModel.cargarRecursos()
                }
                if (viewModel.esUtp) {
                    OpcionRecursos("Revisar", "Materiales pendientes de aprobación", pendientes.size, !ocupado) {
                        seccion = "Revisar"
                        viewModel.cargarRecursos()
                    }
                }
                OutlinedButton(
                    onClick = { viewModel.cargarRecursos() },
                    enabled = !ocupado,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Actualizar recursos") }

            } else {
                OutlinedButton(
                    onClick = { viewModel.cargarRecursos() },
                    enabled = !ocupado,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Actualizar recursos") }

                val recursos = when (seccion) {
                    "Mis recursos" -> misRecursos
                    "Revisar" -> pendientes
                    "Publicados" -> publicados
                    else -> emptyList()
                }

                if (recursos.isEmpty() && !ocupado) {

                    Text(
                        when (seccion) {

                            "Mis recursos" ->
                                "Todavía no has creado recursos."

                            "Revisar" ->
                                "No hay recursos pendientes de revisión."

                            else ->
                                "Todavía no hay recursos publicados."
                        }
                    )
                }

                recursos.forEach { recurso ->

                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement =
                                Arrangement.spacedBy(10.dp)
                        ) {

                            Text(
                                recurso.titulo,
                                style =
                                    MaterialTheme.typography
                                        .titleMedium
                            )

                            Text(recurso.descripcion)

                            Text(
                                asignaturasUi
                                    .firstOrNull {
                                        it.id == recurso.asignaturaId
                                    }
                                    ?.nombre ?: "Sin asignatura"
                            )

                            Text("Unidad: ${recurso.unidad ?: "Sin unidad asignada"}")

                            Text(
                                "Creado por: ${recurso.autorNombre}"
                            )

                            Text(
                                "PDF: ${recurso.nombreArchivo}"
                            )

                            val estadoVisible =
                                when (recurso.estado) {

                                    EstadoRecurso.PENDIENTE ->
                                        "Pendiente"

                                    EstadoRecurso.RECHAZADO ->
                                        "Rechazado"

                                    EstadoRecurso.APROBADO -> {

                                        if (
                                            seccion == "Mis recursos" &&
                                            !viewModel.esUtp
                                        ) {
                                            "Aprobado"
                                        } else {
                                            "Publicado"
                                        }
                                    }

                                    else -> recurso.estado
                                }

                            val colorEstado =
                                when (recurso.estado) {

                                    EstadoRecurso.RECHAZADO ->
                                        MaterialTheme.colorScheme.error

                                    EstadoRecurso.PENDIENTE ->
                                        MaterialTheme.colorScheme.tertiary

                                    else ->
                                        MaterialTheme.colorScheme.primary
                                }

                            Text(
                                text = "Estado: $estadoVisible",
                                color = colorEstado
                            )

                            if (
                                recurso.observacionUtp.isNotBlank()
                            ) {

                                Text(
                                    "Observación de UTP: " +
                                            recurso.observacionUtp
                                )
                            }

                            if (
                                viewModel.esUtp &&
                                recurso.estado ==
                                EstadoRecurso.PENDIENTE
                            ) {

                                Button(
                                    onClick = {

                                        observacion = ""
                                        recursoRevision = recurso
                                    },
                                    enabled = !ocupado
                                ) {
                                    Text("Revisar recurso")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // ==========================================
    // VISOR PDF PARA UTP
    // ==========================================

    pdfRevision?.let { contenido ->

        VisorPdfUtp(
            contenido = contenido,
            titulo = recursoRevision?.titulo
                ?: "Material educativo",

            onCerrar = {
                pdfRevision = null
            }
        )
    }
}

// Selector desplegable reutilizable, sin mostrar todas las opciones en el formulario.
@Composable
private fun SelectorRecurso(
    etiqueta: String,
    opciones: List<Pair<Int, String>>,
    seleccionado: Int,
    habilitado: Boolean,
    textoVacio: String,
    onSeleccionar: (Int) -> Unit
) {
    var abierto by remember { mutableStateOf(false) }
    LaunchedEffect(habilitado, opciones) {
        if (!habilitado) abierto = false
    }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(etiqueta, style = MaterialTheme.typography.titleMedium)
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = { abierto = true },
                enabled = habilitado,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    opciones.firstOrNull { it.first == seleccionado }?.second ?: textoVacio,
                    modifier = Modifier.weight(1f)
                )
                Icon(Icons.Filled.ArrowDropDown, contentDescription = "Abrir $etiqueta")
            }
            DropdownMenu(
                expanded = abierto && habilitado,
                onDismissRequest = { abierto = false },
                modifier = Modifier.widthIn(max = 320.dp)
            ) {
                opciones.forEach { (id, nombre) ->
                    DropdownMenuItem(
                        text = { Text(nombre) },
                        onClick = {
                            abierto = false
                            onSeleccionar(id)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun OpcionRecursos(
    titulo: String,
    descripcion: String,
    cantidad: Int,
    habilitado: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        enabled = habilitado,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(titulo, style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary)
                Text(descripcion, style = MaterialTheme.typography.bodySmall)
            }
            Text("$cantidad  ›", color = MaterialTheme.colorScheme.primary)
        }
    }
}

// ==============================================
// LEER Y VALIDAR ARCHIVO SELECCIONADO
// ==============================================

private fun leerArchivoPdf(
    context: Context,
    uri: Uri
): ArchivoPdf {

    val resolver = context.contentResolver

    val nombreOriginal = resolver.query(
        uri,
        arrayOf(OpenableColumns.DISPLAY_NAME),
        null,
        null,
        null
    )?.use { cursor ->

        if (cursor.moveToFirst()) {
            cursor.getString(0)
        } else {
            null
        }

    } ?: "material.pdf"

    val nombre = if (
        nombreOriginal.endsWith(".pdf", true)
    ) {
        nombreOriginal
    } else {
        "$nombreOriginal.pdf"
    }

    val contenido = resolver.openInputStream(uri)
        ?.use { entrada ->

            ByteArrayOutputStream().use { salida ->

                val buffer = ByteArray(8192)

                var total = 0

                while (true) {

                    val leidos = entrada.read(buffer)

                    if (leidos == -1) break

                    total += leidos

                    require(total <= MAX_PDF) {
                        "El archivo no puede superar los 5 MB"
                    }

                    salida.write(buffer, 0, leidos)
                }

                salida.toByteArray()
            }

        } ?: throw IllegalArgumentException(
        "No se pudo abrir el archivo"
    )

    require(contenido.isNotEmpty()) {
        "El archivo está vacío"
    }

    require(
        contenido.size >= 5 &&
                contenido.copyOfRange(0, 5)
                    .contentEquals(
                        "%PDF-".toByteArray(Charsets.US_ASCII)
                    )
    ) {
        "El archivo seleccionado no es un PDF válido"
    }

    return ArchivoPdf(
        nombre = nombre,
        contenido = contenido
    )
}

// ==============================================
// VISUALIZACION NATIVA DE PDF
// ==============================================

private data class PaginaPdf(
    val bitmap: Bitmap,
    val totalPaginas: Int
)

@Composable
fun VisorPdfUtp(
    contenido: ByteArray,
    titulo: String,
    onVisualizado: () -> Unit = {},
    onCerrar: () -> Unit
) {

    val context = LocalContext.current

    var pagina by remember {
        mutableStateOf(0)
    }

    var visualizacionNotificada by remember(contenido) {
        mutableStateOf(false)
    }

    val notificarVisualizacion by rememberUpdatedState(
        onVisualizado
    )

    val resultado by produceState<Result<PaginaPdf>?>(
        null,
        contenido,
        pagina
    ) {

        value = null

        try {

            val renderizada = withContext(Dispatchers.IO) {

                renderizarPagina(
                    context,
                    contenido,
                    pagina
                )
            }

            value = Result.success(renderizada)

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            value = Result.failure(e)
        }
    }

    // Registrar únicamente cuando el PDF se renderiza correctamente.
    LaunchedEffect(contenido, resultado) {

        if (
            resultado?.isSuccess == true &&
            !visualizacionNotificada
        ) {

            visualizacionNotificada = true

            notificarVisualizacion()
        }
    }

    AlertDialog(
        onDismissRequest = onCerrar,

        title = {
            Text(titulo)
        },

        text = {

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                val actual = resultado

                when {

                    actual == null -> {

                        CircularProgressIndicator()

                        Text("Cargando PDF...")
                    }

                    actual.isFailure -> {

                        Text(
                            "No se pudo visualizar el PDF.",
                            color =
                                MaterialTheme.colorScheme.error
                        )
                    }

                    else -> {

                        val datos = actual.getOrThrow()

                        Image(
                            bitmap =
                                datos.bitmap.asImageBitmap(),

                            contentDescription =
                                "Página ${pagina + 1} del PDF",

                            modifier = Modifier
                                .fillMaxWidth()
                                .height(300.dp)
                        )

                        Text(
                            "Página ${pagina + 1} de " +
                                    datos.totalPaginas
                        )

                        Row(
                            modifier =
                                Modifier.fillMaxWidth(),

                            horizontalArrangement =
                                Arrangement.SpaceBetween
                        ) {

                            TextButton(
                                onClick = {
                                    pagina--
                                },
                                enabled = pagina > 0
                            ) {
                                Text("Anterior")
                            }

                            TextButton(
                                onClick = {
                                    pagina++
                                },
                                enabled =
                                    pagina < datos.totalPaginas - 1
                            ) {
                                Text("Siguiente")
                            }
                        }
                    }
                }
            }
        },

        confirmButton = {

            TextButton(
                onClick = onCerrar
            ) {
                Text("Cerrar")
            }
        }
    )
}

// ==============================================
// RENDERIZAR PAGINA DEL PDF
// ==============================================

private fun renderizarPagina(
    context: Context,
    contenido: ByteArray,
    numeroPagina: Int
): PaginaPdf {

    val temporal = File.createTempFile(
        "revision_",
        ".pdf",
        context.cacheDir
    )

    try {

        temporal.writeBytes(contenido)

        val descriptor = ParcelFileDescriptor.open(
            temporal,
            ParcelFileDescriptor.MODE_READ_ONLY
        )

        val renderer = try {

            PdfRenderer(descriptor)

        } catch (e: Exception) {

            descriptor.close()
            throw e
        }

        renderer.use { pdf ->

            require(
                numeroPagina in 0 until pdf.pageCount
            ) {
                "Página no disponible"
            }

            pdf.openPage(numeroPagina).use { pagina ->

                val escala = 1200f /
                        maxOf(pagina.width, pagina.height)

                val ancho = (
                        pagina.width * escala
                        ).toInt().coerceAtLeast(1)

                val alto = (
                        pagina.height * escala
                        ).toInt().coerceAtLeast(1)

                val bitmap = Bitmap.createBitmap(
                    ancho,
                    alto,
                    Bitmap.Config.ARGB_8888
                )

                bitmap.eraseColor(
                    android.graphics.Color.WHITE
                )

                pagina.render(
                    bitmap,
                    null,
                    null,
                    PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY
                )

                return PaginaPdf(
                    bitmap = bitmap,
                    totalPaginas = pdf.pageCount
                )
            }
        }

    } finally {

        temporal.delete()
    }
}