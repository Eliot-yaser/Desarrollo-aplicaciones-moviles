package com.example.mpazpro1.ui.estudiante

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.mpazpro1.data.remote.RecursoRemoto
import com.example.mpazpro1.data.repository.RecursoRemotoRepository
import com.example.mpazpro1.data.repository.MaterialOfflineRepository
import com.example.mpazpro1.ui.recursos.VisorPdfUtp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException
import com.example.mpazpro1.data.repository.ProgresoEstudianteRepository

@Composable
fun MaterialesEstudiante(
    asignaturaId: Int,
    estudianteId: Int
) {
    key(estudianteId, asignaturaId) {

        MaterialesEstudianteContenido(
            asignaturaId = asignaturaId,
            estudianteId = estudianteId
        )
    }
}

@Composable
private fun MaterialesEstudianteContenido(
    asignaturaId: Int,
    estudianteId: Int
) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val repository = remember {
        RecursoRemotoRepository()
    }

    val offline = remember(context) {
        MaterialOfflineRepository(context)
    }
    val progresoRepository = remember(context, estudianteId) {
        ProgresoEstudianteRepository(
            context,
            estudianteId
        )
    }

    // ==========================================
    // ESTADOS DE LA PANTALLA
    // ==========================================

    var recursos by remember {
        mutableStateOf<List<RecursoRemoto>>(emptyList())
    }

    var descargados by remember {
        mutableStateOf<Set<Long>>(emptySet())
    }

    var cargando by remember {
        mutableStateOf(true)
    }

    var sinConexion by remember {
        mutableStateOf(false)
    }

    var error by remember {
        mutableStateOf<String?>(null)
    }

    var mensaje by remember {
        mutableStateOf<String?>(null)
    }

    var actualizar by remember {
        mutableStateOf(0)
    }

    var procesandoId by remember {
        mutableStateOf<Long?>(null)
    }

    var pdfAbierto by remember {
        mutableStateOf<ByteArray?>(null)
    }

    var tituloPdf by remember {
        mutableStateOf("")
    }
    var recursoPdfId by remember {
        mutableStateOf<Long?>(null)
    }

    val ocupado = cargando || procesandoId != null

    // ==========================================
    // CARGAR MATERIALES ONLINE Y OFFLINE
    // ==========================================

    LaunchedEffect(actualizar) {

        cargando = true
        error = null
        mensaje = null
        sinConexion = false

        var locales = emptyList<RecursoRemoto>()

        try {

            locales = withContext(Dispatchers.IO) {

                offline.listar(
                    estudianteId,
                    asignaturaId
                )
            }

            descargados = locales.map {
                it.id
            }.toSet()

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            descargados = emptySet()

            mensaje =
                "No se pudieron consultar las descargas locales."
        }

        try {

            recursos = repository.publicados(asignaturaId)

        } catch (e: CancellationException) {

            throw e

        } catch (e: HttpException) {

            recursos = emptyList()

            error = when (e.code()) {

                401 ->
                    "Sesión expirada. Inicia sesión nuevamente."

                403 ->
                    "No tienes permisos para consultar el material."

                else ->
                    "Error del servidor: ${e.code()}"
            }

        } catch (e: IOException) {

            sinConexion = true
            recursos = locales

        } catch (e: Exception) {

            recursos = emptyList()

            error =
                "No se pudieron cargar los materiales."

        } finally {

            cargando = false
        }
    }

    // ==========================================
    // DESCARGAR PDF DESDE SPRING BOOT
    // ==========================================

    suspend fun descargarPdf(
        recursoId: Long
    ): ByteArray {

        return withContext(Dispatchers.IO) {

            repository.descargar(recursoId).use {

                val contenido = it.bytes()

                require(
                    contenido.size in 5..(5 * 1024 * 1024)
                ) {
                    "Archivo vacío o superior a 5 MB."
                }

                require(
                    contenido.copyOfRange(0, 5)
                        .contentEquals(
                            "%PDF-".toByteArray(Charsets.US_ASCII)
                        )
                ) {
                    "El archivo no es un PDF válido."
                }

                contenido
            }
        }
    }

    // ==========================================
    // CONTROL DE OPERACIONES
    // ==========================================

    fun ejecutar(
        recursoId: Long,
        operacion: suspend () -> Unit
    ) {

        if (ocupado) return

        procesandoId = recursoId
        mensaje = null
        error = null

        scope.launch {

            try {

                operacion()

            } catch (e: CancellationException) {

                throw e

            } catch (e: HttpException) {

                error = when (e.code()) {

                    401 -> "Sesión expirada."

                    403 ->
                        "No tienes permiso para abrir este material."

                    404 ->
                        "Archivo no encontrado."

                    else ->
                        "Error del servidor: ${e.code()}"
                }

                if (e.code() == 401 || e.code() == 403) {
                    recursos = emptyList()
                }

            } catch (e: IOException) {

                error =
                    "No se pudo completar la operación. Revisa la conexión o el almacenamiento."

            } catch (e: Exception) {

                error = e.message
                    ?: "No se pudo completar la operación."

            } finally {

                procesandoId = null
            }
        }
    }

    // ==========================================
    // PANTALLA DE MATERIALES
    // ==========================================

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),

        verticalArrangement =
            Arrangement.spacedBy(12.dp)
    ) {

        HorizontalDivider()

        Text(
            text = "Material educativo disponible",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = "Material autorizado por UTP para esta asignatura.",
            style = MaterialTheme.typography.bodyMedium
        )

        // ======================================
        // INDICADOR DE CONEXION
        // ======================================

        if (sinConexion) {

            Card(
                modifier = Modifier.fillMaxWidth(),

                colors = CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme.colorScheme.tertiaryContainer
                )
            ) {

                Column(
                    modifier = Modifier.padding(16.dp),

                    verticalArrangement =
                        Arrangement.spacedBy(6.dp)
                ) {

                    Text(
                        "Modo sin conexión",
                        style =
                            MaterialTheme.typography.titleMedium
                    )

                    Text(
                        "Puedes abrir los materiales descargados anteriormente."
                    )
                }
            }
        }

        OutlinedButton(
            onClick = {
                cargando = true
                actualizar++
            },

            enabled = !ocupado,

            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Actualizar materiales")
        }

        Text(
            "Materiales descargados: ${descargados.size}",
            style = MaterialTheme.typography.bodyMedium
        )

        if (cargando) {

            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth()
            )
        }

        mensaje?.let {

            Text(
                text = it,
                color = MaterialTheme.colorScheme.primary
            )
        }

        error?.let {

            Text(
                text = it,
                color = MaterialTheme.colorScheme.error
            )
        }

        if (
            recursos.isEmpty() &&
            !cargando &&
            error == null
        ) {

            Text(
                if (sinConexion) {

                    "No tienes materiales descargados para esta asignatura."

                } else {

                    "Todavía no hay materiales publicados para esta asignatura."
                }
            )
        }

        // ======================================
        // LISTADO DE MATERIALES
        // ======================================

        recursos.forEach { recurso ->

            val estaDescargado =
                recurso.id in descargados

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
                        Arrangement.spacedBy(8.dp)
                ) {

                    Text(
                        text = recurso.titulo,
                        style =
                            MaterialTheme.typography.titleMedium
                    )

                    Text(recurso.descripcion)

                    Text(
                        "Publicado por: ${recurso.autorNombre}"
                    )

                    Text(
                        "Archivo: ${recurso.nombreArchivo}"
                    )

                    Text(
                        text = "Material autorizado",
                        color = MaterialTheme.colorScheme.primary
                    )

                    // ==================================
                    // MATERIAL DESCARGADO
                    // ==================================

                    if (estaDescargado) {

                        Text(
                            text = "✓ Disponible sin conexión",
                            color =
                                MaterialTheme.colorScheme.primary
                        )

                        Button(
                            onClick = {

                                ejecutar(recurso.id) {

                                    val contenido =
                                        withContext(Dispatchers.IO) {

                                            offline.leer(
                                                estudianteId,
                                                asignaturaId,
                                                recurso.id
                                            )
                                        }

                                    recursoPdfId = recurso.id
                                    tituloPdf = recurso.titulo
                                    pdfAbierto = contenido
                                }
                            },

                            enabled = !ocupado,

                            modifier =
                                Modifier.fillMaxWidth()
                        ) {

                            Text("Abrir sin conexión")
                        }

                        OutlinedButton(
                            onClick = {

                                ejecutar(recurso.id) {

                                    withContext(Dispatchers.IO) {

                                        offline.eliminar(
                                            estudianteId,
                                            asignaturaId,
                                            recurso.id
                                        )
                                    }

                                    descargados =
                                        descargados - recurso.id

                                    if (sinConexion) {

                                        recursos =
                                            recursos.filterNot {
                                                it.id == recurso.id
                                            }
                                    }

                                    mensaje =
                                        "Descarga eliminada correctamente."
                                }
                            },

                            enabled = !ocupado,

                            modifier =
                                Modifier.fillMaxWidth()
                        ) {

                            Text("Eliminar descarga")
                        }

                        // ==================================
                        // MATERIAL NO DESCARGADO
                        // ==================================

                    } else {

                        if (!sinConexion) {

                            Button(
                                onClick = {

                                    ejecutar(recurso.id) {

                                        val contenido =
                                            descargarPdf(recurso.id)

                                        recursoPdfId = recurso.id
                                        tituloPdf = recurso.titulo
                                        pdfAbierto = contenido
                                    }
                                },

                                enabled = !ocupado,

                                modifier =
                                    Modifier.fillMaxWidth()
                            ) {

                                Text("Abrir PDF")
                            }

                            OutlinedButton(
                                onClick = {

                                    ejecutar(recurso.id) {

                                        val contenido =
                                            descargarPdf(recurso.id)

                                        withContext(Dispatchers.IO) {

                                            offline.guardar(
                                                estudianteId,
                                                recurso,
                                                contenido
                                            )
                                        }

                                        descargados =
                                            descargados + recurso.id

                                        mensaje =
                                            "PDF descargado correctamente. Disponible sin conexión."
                                    }
                                },

                                enabled = !ocupado,

                                modifier =
                                    Modifier.fillMaxWidth()
                            ) {

                                Text("Descargar PDF")
                            }
                        }
                    }

                    if (procesandoId == recurso.id) {

                        LinearProgressIndicator(
                            modifier =
                                Modifier.fillMaxWidth()
                        )

                        Text("Procesando material...")
                    }
                }
            }
        }
    }

    // ==========================================
    // VISOR PDF COMPARTIDO
    // ==========================================

    pdfAbierto?.let { contenido ->

        val recursoId = recursoPdfId

        VisorPdfUtp(
            contenido = contenido,
            titulo = tituloPdf,

            onVisualizado = {

                if (recursoId != null) {

                    scope.launch {

                        try {

                            progresoRepository.registrarMaterialAbierto(
                                asignaturaId = asignaturaId,
                                recursoId = recursoId
                            )

                        } catch (e: CancellationException) {

                            throw e

                        } catch (e: Exception) {

                            error = "No se pudo registrar la visualización del material."
                        }
                    }
                }
            },

            onCerrar = {
                pdfAbierto = null
                recursoPdfId = null
            }
        )
    }
}