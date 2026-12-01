package pe.edu.senati.citas_recepcion_api.pagos.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PagoResponse(Long id, Long comprobanteId, String metodo, BigDecimal monto,
        LocalDateTime fecha, String nroOperacion) {
}
