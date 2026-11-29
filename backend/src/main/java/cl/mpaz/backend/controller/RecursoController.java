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

    @PersistenceContext
    private EntityManager entityManager;

    public RecursoController(
            RecursoRepository recursoRepository,
            UsuarioRepository usuarioRepository) {

        this.recursoRepository = recursoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    // DTO: informacion sin contrasenas ni contenido binario
    public record RecursoDto(
            Long id,
            String titulo,
            String descripcion,
            Integer asignaturaId,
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
                r.getAutor().getId(),
                r.getAutor().getNombre(),
                r.getEstado(),
                r.getObservacionUtp(),
                r.getFechaCreacion(),
                r.getNombreArchivo()
        );
    }

    private Usuario obtenerUsuario(Principal principal) {
        return usuarioRepository
                .findByUsername(principal.getName())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED));
    }

    // DOCENTE: cargar material para revision
    @PostMapping("/docente/recursos")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public RecursoDto cargarDocente(
            @RequestParam("titulo") String titulo,
            @RequestParam("descripcion") String descripcion,
            @RequestParam("asignaturaId") Integer asignaturaId,
            @RequestParam("archivo") MultipartFile archivo,
            Principal principal) throws IOException {

        return guardarRecurso(
                titulo, descripcion, asignaturaId,
                archivo, principal, "PENDIENTE");
    }

    // UTP: publicar material directamente
    @PostMapping("/utp/recursos")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public RecursoDto cargarUtp(
            @RequestParam("titulo") String titulo,
            @RequestParam("descripcion") String descripcion,
            @RequestParam("asignaturaId") Integer asignaturaId,
            @RequestParam("archivo") MultipartFile archivo,
            Principal principal) throws IOException {

        return guardarRecurso(
                titulo, descripcion, asignaturaId,
                archivo, principal, "APROBADO");
    }

    private RecursoDto guardarRecurso(
            String titulo,
            String descripcion,
            Integer asignaturaId,
            MultipartFile archivo,
            Principal principal,
            String estado) throws IOException {

        if (titulo.isBlank() || titulo.length() > 200
                || descripcion.isBlank()
                || descripcion.length() > 5000) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Titulo o descripcion invalidos");
        }

        if (asignaturaId < 1 || asignaturaId > 4) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Asignatura invalida");
        }

        if (archivo.isEmpty()
                || archivo.getSize() > 5 * 1024 * 1024) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Archivo vacio o superior a 5 MB");
        }

        byte[] contenido = archivo.getBytes();

        // Comprobar la cabecera PDF
        if (contenido.length < 5
                || contenido[0] != '%'
                || contenido[1] != 'P'
                || contenido[2] != 'D'
                || contenido[3] != 'F'
                || contenido[4] != '-') {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Solo se permiten archivos PDF");
        }

        String nombreArchivo = archivo.getOriginalFilename();

        if (nombreArchivo == null || nombreArchivo.isBlank()) {
            nombreArchivo = "material.pdf";
        }

        nombreArchivo = nombreArchivo
                .replaceAll("[^a-zA-Z0-9._-]", "_");

        if (nombreArchivo.length() > 255) {
            nombreArchivo = "material.pdf";
        }

        Recurso recurso = new Recurso(
                titulo.trim(),
                descripcion.trim(),
                asignaturaId,
                obtenerUsuario(principal),
                estado,
                nombreArchivo,
                "application/pdf",
                contenido
        );

        return convertir(recursoRepository.save(recurso));
    }

    // DOCENTE Y UTP: consultar sus propios materiales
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

    // DOCENTE Y UTP: consultar materiales publicados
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

    // UTP: consultar materiales pendientes
    @GetMapping("/utp/recursos/pendientes")
    @Transactional(readOnly = true)
    public List<RecursoDto> pendientes() {

        return recursoRepository
                .findByEstadoOrderByFechaCreacionDesc("PENDIENTE")
                .stream()
                .map(this::convertir)
                .toList();
    }

    public record RevisionDto(
            boolean aprobar,
            String observacion
    ) {}

    // UTP: aprobar o rechazar material
    @PutMapping("/utp/recursos/{id}/revision")
    @Transactional
    public RecursoDto revisar(
            @PathVariable Long id,
            @RequestBody RevisionDto revision) {

        Recurso recurso = entityManager.find(
                Recurso.class,
                id,
                LockModeType.PESSIMISTIC_WRITE
        );

        if (recurso == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Recurso no encontrado");
        }

        if (!"PENDIENTE".equals(recurso.getEstado())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El recurso ya fue revisado");
        }

        String observacion = revision.observacion() == null
                ? "" : revision.observacion().trim();

        if (!revision.aprobar() && observacion.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Indica el motivo del rechazo");
        }

        recurso.setEstado(
                revision.aprobar() ? "APROBADO" : "RECHAZADO");

        recurso.setObservacionUtp(observacion);

        return convertir(recursoRepository.save(recurso));
    }

    // UTP: visualizar PDF antes de aprobarlo
    @GetMapping("/utp/recursos/{id}/archivo")
    @Transactional(readOnly = true)
    public ResponseEntity<byte[]> visualizarUtp(
            @PathVariable Long id) {

        Recurso recurso = recursoRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Recurso no encontrado"));

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.inline()
                                .filename(recurso.getNombreArchivo())
                                .build()
                                .toString())
                .body(recurso.getArchivo());
    }

    // ESTUDIANTE: consultar material aprobado
    @GetMapping("/estudiante/recursos/{asignaturaId}")
    @Transactional(readOnly = true)
    public List<RecursoDto> publicados(
            @PathVariable Integer asignaturaId) {

        return recursoRepository
                .findByAsignaturaIdAndEstadoOrderByFechaCreacionDesc(
                        asignaturaId, "APROBADO")
                .stream()
                .map(this::convertir)
                .toList();
    }

    // ESTUDIANTE: descargar archivo aprobado
    @GetMapping("/estudiante/recursos/{id}/descargar")
    @Transactional(readOnly = true)
    public ResponseEntity<byte[]> descargar(
            @PathVariable Long id) {

        Recurso recurso = recursoRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND));

        if (!"APROBADO".equals(recurso.getEstado())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN);
        }

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment()
                                .filename(recurso.getNombreArchivo())
                                .build()
                                .toString())
                .body(recurso.getArchivo());
    }
}