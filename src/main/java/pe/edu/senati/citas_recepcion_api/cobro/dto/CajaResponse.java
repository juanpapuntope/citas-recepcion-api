package pe.edu.senati.citas_recepcion_api.cobro.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

/** Respuesta con el resumen de pagos del día agrupados por método de pago. */
public record CajaResponse(
        LocalDate fecha,
        int cantidadPagos,
        Map<String, BigDecimal> porMetodo,
        BigDecimal total) {
}
