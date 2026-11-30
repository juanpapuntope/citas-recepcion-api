package pe.edu.senati.citas_recepcion_api.cobro.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Respuesta con los datos de una cita atendida pendiente de comprobante emitido. */
public record CobroPendienteResponse(
        Long citaId,
        Long clienteId,
        String cliente,
        String dni,
        String servicio,
        BigDecimal costo,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime horaFin) {
}
