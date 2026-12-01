package pe.edu.senati.citas_recepcion_api.comprobante.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.senati.citas_recepcion_api.comprobante.entity.Comprobante;
import java.util.List;
import java.util.Optional;

@Repository("comprobanteComprobanteRepository")
public interface ComprobanteRepository extends JpaRepository<Comprobante, Integer> {
    Optional<Comprobante> findTopBySerieOrderByNumeroDesc(String serie);
    boolean existsByCitaIdAndEstado(Integer citaId, String estado);
    List<Comprobante> findAllByOrderByIdDesc();
    List<Comprobante> findByEstadoOrderByIdDesc(String estado);
}