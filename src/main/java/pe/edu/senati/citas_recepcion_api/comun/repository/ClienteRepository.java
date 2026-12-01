
package pe.edu.senati.citas_recepcion_api.comun.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.senati.citas_recepcion_api.comun.entity.Cliente;

/** Repositorio JPA para la entidad Cliente. */
public interface ClienteRepository extends JpaRepository<Cliente, Long> {
}
