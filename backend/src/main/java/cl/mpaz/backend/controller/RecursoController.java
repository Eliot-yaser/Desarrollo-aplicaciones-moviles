package cl.mpaz.backend.controller;

import cl.mpaz.backend.entity.Recurso;
import cl.mpaz.backend.entity.Usuario;
import cl.mpaz.backend.repository.RecursoRepository;
import cl.mpaz.backend.repository.UsuarioRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.LockModeType;

import org.springframework.http.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api")
public class RecursoController {

    private final RecursoRepository recursoRepository;
    private final UsuarioRepository usuarioRepository;

    private static final long MAX_ARCHIVO = 5 * 1024 * 1024;

    @PersistenceContext
    private EntityManager entityManager;

    public RecursoController(
            RecursoRepository recursoRepository,
            UsuarioRepository usuarioRepository) {

        this.recursoRepository = recursoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    // DTO: informacion sin contrasenas ni contenido binario.
    public record RecursoDto(
            Long id,
            String titulo,
            String descripcion,
            Integer asignaturaId,
            String unidad,
            Long autorId,
            String autorNombre,
            String estado,
            String observacionUtp,
            Long fechaCreacion,
            String nombreArchivo
    ) {}

    private RecursoDto convertir(Recurso r) {

        return new RecursoDto(
                r.getId(),
                r.getTitulo(),
                r.getDescripcion(),
                r.getAsignaturaId(),
                r.getUnidad(),
                r.getAutor().getId(),
                r.getAutor().getNombre(),
                r.getEstado(),
                r.getObservacionUtp(),
                r.getFechaCreacion(),
                r.getNombreArchivo()
        );
    }

    private Usuario obtenerUsuario(Principal principal) {

        if (principal == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Usuario no autenticado"
            );
        }

        return usuarioRepository
                .findByUsername(principal.getName())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "Usuario no encontrado"
                        )
                );
    }

    private void validarAsignatura(Integer asignaturaId) {

        if (asignaturaId == null
                || asignaturaId < 1
                || asignaturaId > 4) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Asignatura invalida"
            );
        }
    }

    // =====================================================
    // DOCENTE: CARGAR MATERIAL PARA REVISION UTP
    // =====================================================

    @PostMapping("/docente/recursos")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public RecursoDto cargarDocente(
            @RequestParam("titulo") String titulo,
            @RequestParam("descripcion") String descripcion,
            @RequestParam("asignaturaId") Integer asignaturaId,
            @RequestParam(value = "unidad", required = false)
            String unidad,
            @RequestParam("archivo") MultipartFile archivo,
            Principal principal) throws IOException {

        return guardarRecurso(
                titulo,
                descripcion,
                asignaturaId,
                unidad,
                archivo,
                principal,
                "PENDIENTE"
        );
    }

    // =====================================================
    // UTP: CARGAR MATERIAL PUBLICADO DIRECTAMENTE
    // =====================================================

    @PostMapping("/utp/recursos")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public RecursoDto cargarUtp(
            @RequestParam("titulo") String titulo,
            @RequestParam("descripcion") String descripcion,
            @RequestParam("asignaturaId") Integer asignaturaId,
            @RequestParam(value = "unidad", required = false)
            String unidad,
            @RequestParam("archivo") MultipartFile archivo,
            Principal principal) throws IOException {

        return guardarRecurso(
                titulo,
                descripcion,
                asignaturaId,
                unidad,
                archivo,
                principal,
                "APROBADO"
        );
    }

    // =====================================================
    // VALIDAR Y GUARDAR RECURSO
    // =====================================================

    private RecursoDto guardarRecurso(
            String titulo,
            String descripcion,
            Integer asignaturaId,
            String unidad,
            MultipartFile archivo,
            Principal principal,
            String estado) throws IOException {

        if (titulo == null
                || titulo.isBlank()
                || titulo.trim().length() > 200
                || descripcion == null
                || descripcion.isBlank()
                || descripcion.trim().length() > 5000) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Titulo o descripcion invalidos"
            );
        }

        validarAsignatura(asignaturaId);

        String unidadNormalizada =
                unidad == null || unidad.isBlank()
                        ? null
                        : unidad.trim();

        if (unidadNormalizada != null
                && unidadNormalizada.length() > 100) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Nombre de unidad demasiado largo"
            );
        }

        if (archivo == null
                || archivo.isEmpty()
                || archivo.getSize() > MAX_ARCHIVO) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Archivo vacio o superior a 5 MB"
            );
        }

        byte[] contenido = archivo.getBytes();

        // Verificar que realmente sea un PDF.
        if (contenido.length < 5
                || contenido[0] != 0x25
                || contenido[1] != 0x50
                || contenido[2] != 0x44
                || contenido[3] != 0x46
                || contenido[4] != 0x2D) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Solo se permiten archivos PDF"
            );
        }

        String nombreArchivo = archivo.getOriginalFilename();

        if (nombreArchivo == null || nombreArchivo.isBlank()) {
            nombreArchivo = "material.pdf";
        }

        // Evitar rutas de archivos externas.
        nombreArchivo = nombreArchivo.replace('\\', '/');

        int ultimaBarra = nombreArchivo.lastIndexOf('/');

        if (ultimaBarra >= 0) {
            nombreArchivo = nombreArchivo.substring(ultimaBarra + 1);
        }

        nombreArchivo = nombreArchivo.replaceAll(
                "[^a-zA-Z0-9._-]",
                "_"
        );

        if (nombreArchivo.isBlank()
                || nombreArchivo.length() > 255) {

            nombreArchivo = "material.pdf";
        }

        Recurso recurso = new Recurso(
                titulo.trim(),
                descripcion.trim(),
                asignaturaId,
                unidadNormalizada,
                obtenerUsuario(principal),
                estado,
                nombreArchivo,
                "application/pdf",
                contenido
        );

        return convertir(recursoRepository.save(recurso));
    }

    // =====================================================
    // DOCENTE Y UTP: CONSULTAR SUS PROPIOS MATERIALES
    // =====================================================

    @GetMapping({
            "/docente/recursos",
            "/utp/recursos"
    })
    @Transactional(readOnly = true)
    public List<RecursoDto> misRecursos(Principal principal) {

        Long autorId = obtenerUsuario(principal).getId();

        return recursoRepository
                .findByAutor_IdOrderByFechaCreacionDesc(autorId)
                .stream()
                .map(this::convertir)
                .toList();
    }

    // =====================================================
    // DOCENTE Y UTP: CONSULTAR MATERIALES PUBLICADOS
    // =====================================================

    @GetMapping({
            "/docente/recursos/publicados",
            "/utp/recursos/publicados"
    })
    @Transactional(readOnly = true)
    public List<RecursoDto> todosPublicados() {

        return recursoRepository
                .findByEstadoOrderByFechaCreacionDesc("APROBADO")
                .stream()
                .map(this::convertir)
                .toList();
    }

    // =====================================================
    // UTP: CONSULTAR MATERIALES PENDIENTES
    // =====================================================

    @GetMapping("/utp/recursos/pendientes")
    @Transactional(readOnly = true)
    public List<RecursoDto> pendientes() {

        return recursoRepository
                .findByEstadoOrderByFechaCreacionDesc("PENDIENTE")
                .stream()
                .map(this::convertir)
                .toList();
    }

    // =====================================================
    // UTP: APROBAR O RECHAZAR MATERIAL
    // =====================================================

    public record RevisionDto(
            boolean aprobar,
            String observacion
    ) {}

    @PutMapping("/utp/recursos/{id}/revision")
    @Transactional
    public RecursoDto revisar(
            @PathVariable Long id,
            @RequestBody RevisionDto revision) {

        if (revision == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Revision no informada"
            );
        }

        Recurso recurso = entityManager.find(
                Recurso.class,
                id,
                LockModeType.PESSIMISTIC_WRITE
        );

        if (recurso == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Recurso no encontrado"
            );
        }

        if (!"PENDIENTE".equals(recurso.getEstado())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El recurso ya fue revisado"
            );
        }

        String observacion = revision.observacion() == null
                ? ""
                : revision.observacion().trim();

        if (observacion.length() > 5000) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Observacion demasiado larga"
            );
        }

        if (!revision.aprobar() && observacion.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Indica el motivo del rechazo"
            );
        }

        recurso.setEstado(
                revision.aprobar()
                        ? "APROBADO"
                        : "RECHAZADO"
        );

        recurso.setObservacionUtp(observacion);

        return convertir(recursoRepository.save(recurso));
    }

    // =====================================================
    // UTP: VISUALIZAR PDF ANTES DE APROBAR
    // =====================================================

    @GetMapping("/utp/recursos/{id}/archivo")
    @Transactional(readOnly = true)
    public ResponseEntity<byte[]> visualizarUtp(
            @PathVariable Long id) {

        Recurso recurso = recursoRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Recurso no encontrado"
                        )
                );

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.inline()
                                .filename(recurso.getNombreArchivo())
                                .build()
                                .toString()
                )
                .body(recurso.getArchivo());
    }

    // =====================================================
    // ESTUDIANTE: CONSULTAR MATERIAL POR ASIGNATURA Y UNIDAD
    // =====================================================

    @GetMapping("/estudiante/recursos/{asignaturaId}")
    @Transactional(readOnly = true)
    public List<RecursoDto> publicados(
            @PathVariable Integer asignaturaId,
            @RequestParam(value = "unidad", required = false)
            String unidad) {

        validarAsignatura(asignaturaId);

        return recursoRepository
                .findByAsignaturaIdAndEstadoOrderByFechaCreacionDesc(
                        asignaturaId,
                        "APROBADO"
                )
                .stream()
                .filter(r -> unidad == null
                        || unidad.isBlank()
                        || unidad.trim().equals(r.getUnidad()))
                .map(this::convertir)
                .toList();
    }

    // =====================================================
    // ESTUDIANTE: DESCARGAR MATERIAL APROBADO
    // =====================================================

    @GetMapping("/estudiante/recursos/{id}/descargar")
    @Transactional(readOnly = true)
    public ResponseEntity<byte[]> descargar(
            @PathVariable Long id) {

        Recurso recurso = recursoRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Recurso no encontrado"
                        )
                );

        if (!"APROBADO".equals(recurso.getEstado())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Este material todavia no esta publicado"
            );
        }

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment()
                                .filename(recurso.getNombreArchivo())
                                .build()
                                .toString()
                )
                .body(recurso.getArchivo());
    }
}