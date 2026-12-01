package pe.edu.senati.citas_recepcion_api.comprobante.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.senati.citas_recepcion_api.comprobante.entity.Cita;

@Repository("comprobanteCitaRepository")
public interface CitaRepository extends JpaRepository<Cita, Integer> {
}