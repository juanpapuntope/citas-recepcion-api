
package pe.edu.senati.citas_recepcion_api.comun.repository;

import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.senati.citas_recepcion_api.comun.entity.Pago;

/** Repositorio JPA para la entidad Pago. */
public interface PagoRepository extends JpaRepository<Pago, Long> {

    List<Pago> findByComprobanteIdOrderByIdAsc(Long comprobanteId);

    List<Pago> findByFechaGreaterThanEqualAndFechaLessThan(
            LocalDateTime inicio, LocalDateTime fin);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Pago p where p.id = :id")
    Optional<Pago> findByIdForUpdate(@Param("id") Long id);
}
