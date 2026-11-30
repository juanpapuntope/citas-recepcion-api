package pe.edu.senati.citas_recepcion_api.cobro.service;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.senati.citas_recepcion_api.cobro.dto.NombresResponse;
import pe.edu.senati.citas_recepcion_api.comun.entity.Cliente;
import pe.edu.senati.citas_recepcion_api.comun.entity.Servicio;
import pe.edu.senati.citas_recepcion_api.comun.entity.Terapista;
import pe.edu.senati.citas_recepcion_api.comun.repository.ClienteRepository;
import pe.edu.senati.citas_recepcion_api.comun.repository.ServicioRepository;
import pe.edu.senati.citas_recepcion_api.comun.repository.TerapistaRepository;

/** Servicio para obtener catálogos simples de id a nombre legible. */
@Service
public class NombresService {

    private static final Sort ORDEN_POR_ID = Sort.by(Sort.Direction.ASC, "id");

    private final ClienteRepository clienteRepository;
    private final TerapistaRepository terapistaRepository;
    private final ServicioRepository servicioRepository;

    public NombresService(
            ClienteRepository clienteRepository,
            TerapistaRepository terapistaRepository,
            ServicioRepository servicioRepository) {
        this.clienteRepository = clienteRepository;
        this.terapistaRepository = terapistaRepository;
        this.servicioRepository = servicioRepository;
    }

    /** Devuelve los mapas de id a nombre legible para clientes, terapistas y servicios. */
    @Transactional(readOnly = true)
    public NombresResponse obtenerNombres() {
        Map<Long, String> clientes = new LinkedHashMap<>();
        for (Cliente cliente : clienteRepository.findAll(ORDEN_POR_ID)) {
            clientes.put(cliente.getId(), nombreCompleto(cliente.getNombres(), cliente.getApellidos()));
        }

        Map<Long, String> terapistas = new LinkedHashMap<>();
        for (Terapista terapista : terapistaRepository.findAll(ORDEN_POR_ID)) {
            terapistas.put(terapista.getId(), nombreCompleto(terapista.getNombres(), terapista.getApellidos()));
        }

        Map<Long, String> servicios = new LinkedHashMap<>();
        for (Servicio servicio : servicioRepository.findAll(ORDEN_POR_ID)) {
            servicios.put(servicio.getId(), servicio.getTitulo());
        }

        return new NombresResponse(clientes, terapistas, servicios);
    }

    private static String nombreCompleto(String nombres, String apellidos) {
        return nombres + " " + apellidos;
    }
}
