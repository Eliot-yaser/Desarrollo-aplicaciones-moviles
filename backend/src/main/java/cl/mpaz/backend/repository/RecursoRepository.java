package cl.mpaz.backend.repository;

import cl.mpaz.backend.entity.Recurso;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RecursoRepository
        extends JpaRepository<Recurso, Long> {

    List<Recurso> findByEstadoOrderByFechaCreacionDesc(
            String estado);

    List<Recurso> findByAutor_IdOrderByFechaCreacionDesc(
            Long autorId);

    List<Recurso> findByAsignaturaIdAndEstadoOrderByFechaCreacionDesc(
            Integer asignaturaId, String estado);
}