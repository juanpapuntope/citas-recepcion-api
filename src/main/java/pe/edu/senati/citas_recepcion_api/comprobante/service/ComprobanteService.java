package pe.edu.senati.citas_recepcion_api.comprobante.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.senati.citas_recepcion_api.comprobante.dto.ComprobanteRequest;
import pe.edu.senati.citas_recepcion_api.comprobante.dto.ComprobanteResponse;
import pe.edu.senati.citas_recepcion_api.comprobante.entity.Cita;
import pe.edu.senati.citas_recepcion_api.comprobante.entity.Comprobante;
import pe.edu.senati.citas_recepcion_api.comprobante.entity.Servicio;
import pe.edu.senati.citas_recepcion_api.comprobante.repository.CitaRepository;
import pe.edu.senati.citas_recepcion_api.comprobante.repository.ComprobanteRepository;
import pe.edu.senati.citas_recepcion_api.comprobante.repository.ServicioRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class ComprobanteService {

    private final ComprobanteRepository comprobanteRepo;
    private final CitaRepository citaRepo;
    private final ServicioRepository servicioRepo;

    public ComprobanteService(ComprobanteRepository comprobanteRepo,
                              CitaRepository citaRepo,
                              ServicioRepository servicioRepo) {
        this.comprobanteRepo = comprobanteRepo;
        this.citaRepo = citaRepo;
        this.servicioRepo = servicioRepo;
    }

    @Transactional
    public ComprobanteResponse emitir(ComprobanteRequest req) {
        String tipo = req.tipo().trim().toUpperCase();
        if (!tipo.equals("BOLETA") && !tipo.equals("FACTURA")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El tipo debe ser BOLETA o FACTURA");
        }

        Cita cita = citaRepo.findById(req.citaId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "La cita no existe"));

        if (!"ATENDIDA".equalsIgnoreCase(cita.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Solo se emite comprobante para citas ATENDIDAS");
        }

        if (comprobanteRepo.existsByCitaIdAndEstado(cita.getId(), "EMITIDO")) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La cita ya tiene un comprobante EMITIDO");
        }

        Servicio servicio = servicioRepo.findById(cita.getServicioId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Servicio no encontrado"));

        String serie = tipo.equals("BOLETA") ? "B001" : "F001";
        int siguienteNumero = comprobanteRepo.findTopBySerieOrderByNumeroDesc(serie)
                .map(c -> c.getNumero() + 1)
                .orElse(1);

        BigDecimal total = servicio.getCosto().setScale(2, RoundingMode.HALF_UP);
        BigDecimal subtotal = total.divide(new BigDecimal("1.18"), 2, RoundingMode.HALF_UP);
        BigDecimal igv = total.subtract(subtotal).setScale(2, RoundingMode.HALF_UP);

        Comprobante nuevo = new Comprobante();
        nuevo.setCitaId(cita.getId());
        nuevo.setClienteId(cita.getClienteId());
        nuevo.setTipo(tipo);
        nuevo.setSerie(serie);
        nuevo.setNumero(siguienteNumero);
        nuevo.setFecha(LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS));
        nuevo.setSubtotal(subtotal);
        nuevo.setIgv(igv);
        nuevo.setTotal(total);
        nuevo.setEstado("EMITIDO");

        return toResponse(comprobanteRepo.save(nuevo));
    }

    public List<ComprobanteResponse> listar(String estado) {
        List<Comprobante> lista;
        if (estado != null && !estado.isBlank()) {
            lista = comprobanteRepo.findByEstadoOrderByIdDesc(estado.trim().toUpperCase());
        } else {
            lista = comprobanteRepo.findAllByOrderByIdDesc();
        }
        return lista.stream().map(this::toResponse).toList();
    }

    public ComprobanteResponse obtener(Integer id) {
        Comprobante comp = comprobanteRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Comprobante no encontrado"));
        return toResponse(comp);
    }

    @Transactional
    public ComprobanteResponse anular(Integer id) {
        Comprobante comp = comprobanteRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Comprobante no encontrado"));

        if ("ANULADO".equalsIgnoreCase(comp.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El comprobante ya está ANULADO");
        }

        comp.setEstado("ANULADO");
        return toResponse(comprobanteRepo.save(comp));
    }

    private ComprobanteResponse toResponse(Comprobante c) {
        return new ComprobanteResponse(
                c.getId(),
                c.getCitaId(),
                c.getClienteId(),
                c.getTipo(),
                c.getSerie(),
                c.getNumero(),
                c.getFecha(),
                c.getSubtotal(),
                c.getIgv(),
                c.getTotal(),
                c.getEstado()
        );
    }
}