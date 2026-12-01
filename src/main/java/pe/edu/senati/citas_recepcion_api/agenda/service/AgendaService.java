package pe.edu.senati.citas_recepcion_api.agenda.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.senati.citas_recepcion_api.agenda.dto.CitaAgendaResponse;
import pe.edu.senati.citas_recepcion_api.comun.entity.Cita;
import pe.edu.senati.citas_recepcion_api.comun.repository.CitaRepository;

@Service
public class AgendaService {
    private final CitaRepository citaRepository;

    public AgendaService(CitaRepository citaRepository) {
        this.citaRepository = citaRepository;
    }

    @Transactional(readOnly = true)
    public List<CitaAgendaResponse> listar(String fecha) {
        LocalDate dia = parsearFecha(fecha);
        LocalDateTime desde = dia.atStartOfDay();
        LocalDateTime hasta = dia.plusDays(1).atStartOfDay();
        return citaRepository
                .findByHoraProgramadaGreaterThanEqualAndHoraProgramadaLessThanOrderByHoraProgramadaAsc(desde, hasta)
                .stream()
                .map(this::convertir)
                .toList();
    }

    private LocalDate parsearFecha(String fecha) {
        if (fecha == null || fecha.isBlank()) {
            return LocalDate.now();
        }
        try {
            LocalDate dia = LocalDate.parse(fecha);
            if (!dia.toString().equals(fecha)) {
                throw new DateTimeParseException("Formato inválido", fecha, 0);
            }
            return dia;
        } catch (DateTimeParseException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Fecha no válida");
        }
    }

    private CitaAgendaResponse convertir(Cita cita) {
        return new CitaAgendaResponse(
                cita.getId(),
                cita.getHoraProgramada(),
                cita.getEstado(),
                cita.getCliente().getId(),
                cita.getCliente().getNombres() + " " + cita.getCliente().getApellidos(),
                cita.getTerapista().getId(),
                cita.getTerapista().getNombres() + " " + cita.getTerapista().getApellidos(),
                cita.getServicio().getId(),
                cita.getServicio().getTitulo(),
                cita.getHoraInicio(),
                cita.getHoraFin());
    }
}
