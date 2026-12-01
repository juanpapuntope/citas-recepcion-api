
package pe.edu.senati.citas_recepcion_api.comun.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.senati.citas_recepcion_api.comun.entity.Comprobante;

/** Repositorio JPA para la entidad Comprobante. */
public interface ComprobanteRepository extends JpaRepository<Comprobante, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Comprobante c where c.id = :id")
    java.util.Optional<Comprobante> findByIdForUpdate(@Param("id") Long id);
}
