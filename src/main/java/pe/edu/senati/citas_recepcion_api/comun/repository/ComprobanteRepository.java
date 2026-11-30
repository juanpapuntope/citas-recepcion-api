package pe.edu.senati.citas_recepcion_api.comun.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.senati.citas_recepcion_api.comun.entity.Comprobante;

public interface ComprobanteRepository extends JpaRepository<Comprobante, Long> {
}
