package cl.mpaz.backend.repository;

import cl.mpaz.backend.entity.Recurso;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RecursoRepository
        extends JpaRepository<Recurso, Long> {

    // Materiales por estado.
    List<Recurso> findByEstadoOrderByFechaCreacionDesc(
            String estado
    );

    // Materiales cargados por un docente o UTP.
    List<Recurso> findByAutor_IdOrderByFechaCreacionDesc(
            Long autorId
    );

    // Materiales de una asignatura.
    List<Recurso> findByAsignaturaIdAndEstadoOrderByFechaCreacionDesc(
            Integer asignaturaId,
            String estado
    );
}