package pe.edu.senati.citas_recepcion_api.cobro.service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.senati.citas_recepcion_api.cobro.dto.CobroPendienteResponse;
import pe.edu.senati.citas_recepcion_api.comun.entity.Cita;
import pe.edu.senati.citas_recepcion_api.comun.entity.Cliente;
import pe.edu.senati.citas_recepcion_api.comun.entity.Servicio;
import pe.edu.senati.citas_recepcion_api.comun.repository.CitaRepository;
import pe.edu.senati.citas_recepcion_api.comun.repository.ClienteRepository;
import pe.edu.senati.citas_recepcion_api.comun.repository.ServicioRepository;

/** Servicio para consultar citas atendidas pendientes de emisión de comprobante. */
@Service
public class CobroService {

    private final CitaRepository citaRepository;
    private final ClienteRepository clienteRepository;
    private final ServicioRepository servicioRepository;

    public CobroService(
            CitaRepository citaRepository,
            ClienteRepository clienteRepository,
            ServicioRepository servicioRepository) {
        this.citaRepository = citaRepository;
        this.clienteRepository = clienteRepository;
        this.servicioRepository = servicioRepository;
    }

    /** Lista las citas en estado ATENDIDA que no tienen un comprobante EMITIDO. */
    @Transactional(readOnly = true)
    public List<CobroPendienteResponse> listarPendientes() {
        List<Cita> pendientes = citaRepository.findPendientesCobro();
        if (pendientes.isEmpty()) {
            return List.of();
        }

        Set<Long> clienteIds = pendientes.stream()
                .map(Cita::getClienteId)
                .collect(Collectors.toSet());
        Set<Long> servicioIds = pendientes.stream()
                .map(Cita::getServicioId)
                .collect(Collectors.toSet());

        Map<Long, Cliente> clientesPorId = clienteRepository.findAllById(clienteIds).stream()
                .collect(Collectors.toMap(Cliente::getId, Function.identity()));
        Map<Long, Servicio> serviciosPorId = servicioRepository.findAllById(servicioIds).stream()
                .collect(Collectors.toMap(Servicio::getId, Function.identity()));

        return pendientes.stream()
                .map(cita -> construirRespuesta(cita, clientesPorId, serviciosPorId))
                .toList();
    }

    private CobroPendienteResponse construirRespuesta(
            Cita cita,
            Map<Long, Cliente> clientesPorId,
            Map<Long, Servicio> serviciosPorId) {
        Cliente cliente = clientesPorId.get(cita.getClienteId());
        if (cliente == null) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "No se encontró el cliente de la cita " + cita.getId());
        }
        Servicio servicio = serviciosPorId.get(cita.getServicioId());
        if (servicio == null) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "No se encontró el servicio de la cita " + cita.getId());
        }
        return new CobroPendienteResponse(
                cita.getId(),
                cliente.getId(),
                cliente.getNombres() + " " + cliente.getApellidos(),
                cliente.getDni(),
                servicio.getTitulo(),
                servicio.getCosto(),
                cita.getHoraFin());
    }
}
