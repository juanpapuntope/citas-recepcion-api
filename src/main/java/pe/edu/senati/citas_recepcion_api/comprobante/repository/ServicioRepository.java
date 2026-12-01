package pe.edu.senati.citas_recepcion_api.comprobante.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.senati.citas_recepcion_api.comprobante.entity.Servicio;

@Repository("comprobanteServicioRepository")
public interface ServicioRepository extends JpaRepository<Servicio, Integer> {
}