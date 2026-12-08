package com.example.mpazpro1.ui.recursos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mpazpro1.data.local.Usuario
import com.example.mpazpro1.data.remote.RecursoRemoto
import com.example.mpazpro1.data.repository.RecursoRepository
import com.example.mpazpro1.data.repository.RecursoRemotoRepository
import com.example.mpazpro1.domain.Roles
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException

class RecursosViewModel(
    @Suppress("UNUSED_PARAMETER")
    repository: RecursoRepository,
    val usuario: Usuario
) : ViewModel() {

    private val remoto = RecursoRemotoRepository()

    val esUtp: Boolean
        get() = usuario.rol == Roles.UTP

    // ==========================================
    // ESTADOS DE LA PANTALLA
    // ==========================================

    private val _publicados =
        MutableStateFlow<List<RecursoRemoto>>(emptyList())

    val publicados = _publicados.asStateFlow()

    private val _misRecursos =
        MutableStateFlow<List<RecursoRemoto>>(emptyList())

    val misRecursos = _misRecursos.asStateFlow()

    private val _pendientes =
        MutableStateFlow<List<RecursoRemoto>>(emptyList())

    val pendientes = _pendientes.asStateFlow()

    private val _procesando = MutableStateFlow(false)
    val procesando = _procesando.asStateFlow()

    private val _mensaje =
        MutableStateFlow<String?>(null)

    val mensaje = _mensaje.asStateFlow()

    // ==========================================
    // CARGA INICIAL
    // ==========================================

    init {
        cargarRecursos()
    }

    fun limpiarMensaje() {
        _mensaje.value = null
    }

    // ==========================================
    // CONSULTAR RECURSOS DESDE SPRING BOOT
    // ==========================================

    fun cargarRecursos() {

        ejecutar {

            val listaPublicados =
                remoto.todosPublicados(usuario.rol)

            val listaPropios =
                remoto.misRecursos(usuario.rol)

            val listaPendientes = if (esUtp) {
                remoto.pendientes()
            } else {
                emptyList()
            }

            _publicados.value = listaPublicados
            _misRecursos.value = listaPropios
            _pendientes.value = listaPendientes
        }
    }

    // ==========================================
    // DOCENTE Y UTP: CARGAR MATERIAL PDF
    // ==========================================

    fun crearRecurso(
        titulo: String,
        descripcion: String,
        asignaturaId: Int,
        nombreArchivo: String,
        contenido: ByteArray,
        unidad: String,
        onCreado: () -> Unit
    ) {

        ejecutar {

            val recurso = remoto.crear(
                rol = usuario.rol,
                titulo = titulo,
                descripcion = descripcion,
                asignaturaId = asignaturaId,
                nombreArchivo = nombreArchivo,
                contenido = contenido,
                unidad = unidad
            )

            actualizarRecurso(recurso)

            _mensaje.value = if (esUtp) {
                "Recurso publicado correctamente"
            } else {
                "Recurso enviado a revision de UTP"
            }

            onCreado()
        }
    }

    // ==========================================
    // UTP: APROBAR O RECHAZAR MATERIAL
    // ==========================================

    fun revisarRecurso(
        recursoId: Long,
        aprobar: Boolean,
        observacion: String,
        onRevisado: () -> Unit
    ) {

        ejecutar {

            require(esUtp) {
                "No tienes permisos para revisar recursos"
            }

            val recurso = remoto.revisar(
                recursoId = recursoId,
                aprobar = aprobar,
                observacion = observacion
            )

            actualizarRecurso(recurso)

            _mensaje.value = if (aprobar) {
                "Recurso aprobado y publicado"
            } else {
                "Recurso rechazado"
            }

            onRevisado()
        }
    }

    // ==========================================
    // UTP: OBTENER PDF PARA REVISION
    // ==========================================

    fun obtenerPdfUtp(
        recursoId: Long,
        onPdf: (ByteArray) -> Unit
    ) {

        ejecutar {

            require(esUtp) {
                "No tienes permisos para abrir este recurso"
            }

            val contenido = withContext(Dispatchers.IO) {

                remoto.visualizarUtp(recursoId).use {
                    it.bytes()
                }
            }

            require(contenido.isNotEmpty()) {
                "El archivo PDF esta vacio"
            }

            onPdf(contenido)
        }
    }

    // ==========================================
    // ACTUALIZAR LISTAS DESPUES DE UNA OPERACION
    // ==========================================

    private fun actualizarRecurso(
        recurso: RecursoRemoto
    ) {

        if (recurso.autorId == usuario.id.toLong()) {

            _misRecursos.value = reemplazar(
                _misRecursos.value,
                recurso
            )
        }

        _publicados.value =
            if (recurso.estado == "APROBADO") {

                reemplazar(
                    _publicados.value,
                    recurso
                )

            } else {

                _publicados.value.filterNot {
                    it.id == recurso.id
                }
            }

        if (esUtp) {

            _pendientes.value =
                if (recurso.estado == "PENDIENTE") {

                    reemplazar(
                        _pendientes.value,
                        recurso
                    )

                } else {

                    _pendientes.value.filterNot {
                        it.id == recurso.id
                    }
                }
        }
    }

    private fun reemplazar(
        lista: List<RecursoRemoto>,
        recurso: RecursoRemoto
    ): List<RecursoRemoto> {

        return (
                lista.filterNot { it.id == recurso.id }
                        + recurso
                ).sortedByDescending {
                it.fechaCreacion
            }
    }

    // ==========================================
    // CONTROL DE OPERACIONES Y ERRORES
    // ==========================================

    private fun ejecutar(
        operacion: suspend () -> Unit
    ) {

        if (_procesando.value) return

        _procesando.value = true
        _mensaje.value = null

        viewModelScope.launch {

            try {

                operacion()

            } catch (e: CancellationException) {

                throw e

            } catch (e: HttpException) {

                _mensaje.value = when (e.code()) {

                    400 -> "Revisa los datos ingresados"

                    401 -> "Sesion expirada. Inicia sesion nuevamente."

                    403 -> "No tienes permisos para esta operacion"

                    404 -> "El recurso no fue encontrado"

                    409 -> "El recurso ya fue revisado. Actualiza la lista."

                    413 -> "El archivo supera el tamaño permitido"

                    else -> "Error del servidor: ${e.code()}"
                }

            } catch (e: IOException) {

                _mensaje.value =
                    "No se pudo conectar con el servidor"

            } catch (e: IllegalArgumentException) {

                _mensaje.value =
                    e.message ?: "Revisa los datos ingresados"

            } catch (e: IllegalStateException) {

                _mensaje.value =
                    e.message ?: "No se pudo completar la operacion"

            } catch (e: Exception) {

                _mensaje.value =
                    "No se pudo completar la operacion. Intentalo nuevamente."

            } finally {

                _procesando.value = false
            }
        }
    }
}