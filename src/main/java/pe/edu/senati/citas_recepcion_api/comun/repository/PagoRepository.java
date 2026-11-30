package pe.edu.senati.citas_recepcion_api.comun.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.senati.citas_recepcion_api.comun.entity.Pago;

public interface PagoRepository extends JpaRepository<Pago, Long> {
}
