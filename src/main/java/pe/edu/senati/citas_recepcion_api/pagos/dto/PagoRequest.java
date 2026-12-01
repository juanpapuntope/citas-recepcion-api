package pe.edu.senati.citas_recepcion_api.pagos.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record PagoRequest(
        @NotNull Long comprobanteId,
        @NotBlank @Size(max = 10) String metodo,
        @NotNull @DecimalMin(value = "0.00", inclusive = false) BigDecimal monto,
        @Size(max = 30) String nroOperacion) {
}
