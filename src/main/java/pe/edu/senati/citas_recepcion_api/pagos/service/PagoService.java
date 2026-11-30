package pe.edu.senati.citas_recepcion_api.pagos.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.senati.citas_recepcion_api.comun.entity.Comprobante;
import pe.edu.senati.citas_recepcion_api.comun.entity.Pago;
import pe.edu.senati.citas_recepcion_api.comun.repository.ComprobanteRepository;
import pe.edu.senati.citas_recepcion_api.comun.repository.PagoRepository;
import pe.edu.senati.citas_recepcion_api.pagos.dto.PagoRequest;
import pe.edu.senati.citas_recepcion_api.pagos.dto.PagoResponse;

@Service
public class PagoService {
    private static final List<String> METODOS = List.of("EFECTIVO", "TARJETA", "YAPE", "PLIN");

    private final PagoRepository pagoRepository;
    private final ComprobanteRepository comprobanteRepository;

    public PagoService(PagoRepository pagoRepository, ComprobanteRepository comprobanteRepository) {
        this.pagoRepository = pagoRepository;
        this.comprobanteRepository = comprobanteRepository;
    }

    @Transactional(readOnly = true)
    public List<PagoResponse> listar() {
        return pagoRepository.findAll().stream().map(this::convertir).toList();
    }

    @Transactional(readOnly = true)
    public PagoResponse buscar(Long id) {
        return convertir(pagoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "El pago no existe")));
    }

    @Transactional(readOnly = true)
    public List<PagoResponse> listarPorComprobante(Long comprobanteId) {
        if (!comprobanteRepository.existsById(comprobanteId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "El comprobante no existe");
        }
        return pagoRepository.findByComprobanteIdOrderByIdAsc(comprobanteId).stream().map(this::convertir).toList();
    }

    @Transactional
    public PagoResponse crear(PagoRequest request) {
        String metodo = validarRequest(request);
        Comprobante comprobante = obtenerComprobanteBloqueado(request.comprobanteId());
        validarEstado(comprobante);
        validarSaldo(comprobante, request.monto(), BigDecimal.ZERO);

        Pago pago = new Pago();
        aplicar(pago, request, metodo);
        pago.setFecha(LocalDateTime.now());
        return convertir(pagoRepository.save(pago));
    }

    @Transactional
    public PagoResponse actualizar(Long id, PagoRequest request) {
        String metodo = validarRequest(request);
        Pago pago = pagoRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "El pago no existe"));

        // Bloquea ambos comprobantes en orden por ID para evitar sobrepagos y ciclos de bloqueo.
        Comprobante comprobante;
        if (pago.getComprobanteId().equals(request.comprobanteId())) {
            comprobante = obtenerComprobanteBloqueado(request.comprobanteId());
        } else {
            Long primero = Math.min(pago.getComprobanteId(), request.comprobanteId());
            Long segundo = Math.max(pago.getComprobanteId(), request.comprobanteId());
            Comprobante comprobantePrimero = obtenerComprobanteBloqueado(primero);
            Comprobante comprobanteSegundo = obtenerComprobanteBloqueado(segundo);
            comprobante = request.comprobanteId().equals(primero) ? comprobantePrimero : comprobanteSegundo;
        }
        validarEstado(comprobante);
        BigDecimal importeAnterior = pago.getComprobanteId().equals(request.comprobanteId())
                ? pago.getMonto() : BigDecimal.ZERO;
        validarSaldo(comprobante, request.monto(), importeAnterior);

        aplicar(pago, request, metodo);
        pago.setFecha(LocalDateTime.now());
        return convertir(pagoRepository.save(pago));
    }

    @Transactional
    public void eliminar(Long id) {
        Pago pago = pagoRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "El pago no existe"));
        obtenerComprobanteBloqueado(pago.getComprobanteId());
        pagoRepository.delete(pago);
    }

    private String validarRequest(PagoRequest request) {
        if (request == null || request.comprobanteId() == null || request.monto() == null
                || request.metodo() == null || request.metodo().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Todos los datos obligatorios deben enviarse");
        }
        String metodo = request.metodo().trim().toUpperCase(Locale.ROOT);
        if (!METODOS.contains(metodo)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Método de pago inválido");
        }
        if (request.monto().signum() <= 0 || request.monto().scale() > 2
                || request.monto().compareTo(new BigDecimal("999999.99")) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El monto debe ser mayor que cero, tener hasta dos decimales y no superar 999999.99");
        }
        String operacion = request.nroOperacion() == null ? null : request.nroOperacion().trim();
        if (!"EFECTIVO".equals(metodo) && (operacion == null || operacion.isEmpty())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El número de operación es obligatorio para este método");
        }
        if (operacion != null && operacion.length() > 30) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El número de operación no puede superar 30 caracteres");
        }
        return metodo;
    }

    private Comprobante obtenerComprobanteBloqueado(Long id) {
        return comprobanteRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "El comprobante no existe"));
    }

    private void validarEstado(Comprobante comprobante) {
        if (!"EMITIDO".equals(comprobante.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El comprobante no está EMITIDO");
        }
    }

    private void validarSaldo(Comprobante comprobante, BigDecimal nuevoMonto, BigDecimal importeAnterior) {
        BigDecimal pagado = pagoRepository.findByComprobanteIdOrderByIdAsc(comprobante.getId()).stream()
                .map(Pago::getMonto).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalResultante = pagado.subtract(importeAnterior).add(nuevoMonto);
        if (totalResultante.compareTo(comprobante.getTotal()) > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El pago supera el total del comprobante");
        }
    }

    private void aplicar(Pago pago, PagoRequest request, String metodo) {
        pago.setComprobanteId(request.comprobanteId());
        pago.setMetodo(metodo);
        pago.setMonto(request.monto());
        String operacion = request.nroOperacion() == null ? null : request.nroOperacion().trim();
        pago.setNroOperacion(operacion == null || operacion.isEmpty() ? null : operacion);
    }

    private PagoResponse convertir(Pago pago) {
        return new PagoResponse(pago.getId(), pago.getComprobanteId(), pago.getMetodo(), pago.getMonto(),
                pago.getFecha(), pago.getNroOperacion());
    }
}
