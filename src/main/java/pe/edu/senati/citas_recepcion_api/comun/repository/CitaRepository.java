
package pe.edu.senati.citas_recepcion_api.comun.repository;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import pe.edu.senati.citas_recepcion_api.comun.entity.Cita;

/** Repositorio JPA para la entidad Cita. */
public interface CitaRepository extends JpaRepository<Cita, Long> {

    List<Cita> findByHoraProgramadaGreaterThanEqualAndHoraProgramadaLessThanOrderByHoraProgramadaAsc(
            LocalDateTime desde, LocalDateTime hasta);

    @Query("""
            SELECT c FROM Cita c
            WHERE c.estado = 'ATENDIDA'
              AND NOT EXISTS (
                  SELECT comp.id FROM Comprobante comp
                  WHERE comp.citaId = c.id
                    AND comp.estado = 'EMITIDO'
              )
            ORDER BY c.horaFin ASC, c.id ASC
            """)
    List<Cita> findPendientesCobro();
}
