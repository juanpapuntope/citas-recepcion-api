package pe.edu.senati.citas_recepcion_api.comprobante.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ComprobanteResponse(
        Integer id,
        Integer citaId,
        Integer clienteId,
        String tipo,
        String serie,
        Integer numero,
        LocalDateTime fecha,
        BigDecimal subtotal,
        BigDecimal igv,
        BigDecimal total,
        String estado
) {}