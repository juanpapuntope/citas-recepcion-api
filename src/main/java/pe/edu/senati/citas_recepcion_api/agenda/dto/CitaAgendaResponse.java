package pe.edu.senati.citas_recepcion_api.agenda.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;

public record CitaAgendaResponse(
        Long citaId,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime horaProgramada,
        String estado,
        Long clienteId,
        String cliente,
        Long terapistaId,
        String terapista,
        Long servicioId,
        String servicio,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime horaInicio,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime horaFin) {
}
