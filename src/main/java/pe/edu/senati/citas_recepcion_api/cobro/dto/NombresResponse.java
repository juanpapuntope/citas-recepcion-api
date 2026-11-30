package pe.edu.senati.citas_recepcion_api.cobro.dto;

import java.util.Map;

/** Respuesta con mapas de id a nombre legible para clientes, terapistas y servicios. */
public record NombresResponse(
        Map<Long, String> clientes,
        Map<Long, String> terapistas,
        Map<Long, String> servicios) {
}
