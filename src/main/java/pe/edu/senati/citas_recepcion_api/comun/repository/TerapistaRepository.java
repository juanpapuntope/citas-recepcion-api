package pe.edu.senati.citas_recepcion_api.comun.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.senati.citas_recepcion_api.comun.entity.Terapista;

public interface TerapistaRepository extends JpaRepository<Terapista, Long> {
}
