package pe.edu.senati.citas_recepcion_api.comun.repository;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.senati.citas_recepcion_api.comun.entity.Pago;

/** Repositorio JPA para la entidad Pago. */
public interface PagoRepository extends JpaRepository<Pago, Long> {

    List<Pago> findByFechaGreaterThanEqualAndFechaLessThan(LocalDateTime inicio, LocalDateTime fin);
}
