
package pe.edu.senati.citas_recepcion_api.comun.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.senati.citas_recepcion_api.comun.entity.Servicio;

/** Repositorio JPA para la entidad Servicio. */
public interface ServicioRepository extends JpaRepository<Servicio, Long> {
}
