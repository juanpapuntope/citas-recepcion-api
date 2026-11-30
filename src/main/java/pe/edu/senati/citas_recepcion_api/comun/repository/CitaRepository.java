package pe.edu.senati.citas_recepcion_api.comun.repository;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.senati.citas_recepcion_api.comun.entity.Cita;

public interface CitaRepository extends JpaRepository<Cita, Long> {
    @EntityGraph(attributePaths = {"cliente", "terapista", "servicio"})
    List<Cita> findByHoraProgramadaGreaterThanEqualAndHoraProgramadaLessThanOrderByHoraProgramadaAsc(
            LocalDateTime desde, LocalDateTime hasta);
}
