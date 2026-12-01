package pe.edu.senati.citas_recepcion_api.atencion.service;

import java.time.LocalDateTime;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.senati.citas_recepcion_api.atencion.dto.AtencionResponse;
import pe.edu.senati.citas_recepcion_api.atencion.dto.InicioAtencionRequest;
import pe.edu.senati.citas_recepcion_api.comun.entity.Cita;
import pe.edu.senati.citas_recepcion_api.comun.entity.Recepcionista;
import pe.edu.senati.citas_recepcion_api.comun.repository.CitaRepository;
import pe.edu.senati.citas_recepcion_api.comun.repository.RecepcionistaRepository;

@Service
public class AtencionService {
    private final CitaRepository citaRepository;
    private final RecepcionistaRepository recepcionistaRepository;

    public AtencionService(CitaRepository citaRepository, RecepcionistaRepository recepcionistaRepository) {
        this.citaRepository = citaRepository;
        this.recepcionistaRepository = recepcionistaRepository;
    }

    @Transactional
    public AtencionResponse iniciar(Long citaId, InicioAtencionRequest request) {
        Cita cita = buscarCita(citaId);
        if (!"RESERVADA".equals(cita.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La cita no está RESERVADA");
        }
        Long recepcionistaId = request == null ? null : request.recepcionistaId();
        if (recepcionistaId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El recepcionistaId es obligatorio");
        }
        Recepcionista recepcionista = recepcionistaRepository.findById(recepcionistaId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "El recepcionistaId no existe"));

        cita.setHoraInicio(LocalDateTime.now());
        cita.setRecepcionistaId(recepcionista.getId());
        cita.setEstado("EN_ATENCION");
        return convertir(citaRepository.save(cita));
    }

    @Transactional
    public AtencionResponse finalizar(Long citaId) {
        Cita cita = buscarCita(citaId);
        if (!"EN_ATENCION".equals(cita.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La cita no está EN_ATENCION");
        }
        cita.setHoraFin(LocalDateTime.now());
        cita.setEstado("ATENDIDA");
        return convertir(citaRepository.save(cita));
    }

    private Cita buscarCita(Long citaId) {
        return citaRepository.findById(citaId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "La cita no existe"));
    }

    private AtencionResponse convertir(Cita cita) {
        return new AtencionResponse(cita.getId(), cita.getEstado(), cita.getHoraInicio(), cita.getHoraFin());
    }
}
