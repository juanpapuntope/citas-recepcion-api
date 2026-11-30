package pe.edu.senati.citas_recepcion_api.comprobante.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.senati.citas_recepcion_api.comprobante.entity.Cita;

public interface CitaRepository extends JpaRepository<Cita, Integer> {
}