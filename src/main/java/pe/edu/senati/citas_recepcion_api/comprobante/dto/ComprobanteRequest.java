package pe.edu.senati.citas_recepcion_api.comprobante.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ComprobanteRequest(
        @NotNull(message = "El citaId es obligatorio")
        Integer citaId,

        @NotBlank(message = "El tipo es obligatorio")
        String tipo
) {}