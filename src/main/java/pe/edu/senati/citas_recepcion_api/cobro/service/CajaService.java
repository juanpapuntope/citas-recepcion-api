package pe.edu.senati.citas_recepcion_api.cobro.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.senati.citas_recepcion_api.cobro.dto.CajaResponse;
import pe.edu.senati.citas_recepcion_api.comun.entity.Pago;
import pe.edu.senati.citas_recepcion_api.comun.repository.PagoRepository;

/** Servicio para calcular el cierre de caja diario por método de pago. */
@Service
public class CajaService {

    private static final ZoneId ZONA_LIMA = ZoneId.of("America/Lima");
    private static final List<String> METODOS_PAGO = List.of("EFECTIVO", "TARJETA", "YAPE", "PLIN");

    private final PagoRepository pagoRepository;

    public CajaService(PagoRepository pagoRepository) {
        this.pagoRepository = pagoRepository;
    }

    /** Calcula la cantidad y montos de pagos del día indicado (o de hoy si fecha es null/vacío). */
    @Transactional(readOnly = true)
    public CajaResponse obtenerCaja(String fechaTexto) {
        LocalDate fecha = parsearFecha(fechaTexto);
        LocalDateTime inicio = fecha.atStartOfDay();
        LocalDateTime fin = fecha.plusDays(1).atStartOfDay();

        List<Pago> pagos = pagoRepository.findByFechaGreaterThanEqualAndFechaLessThan(inicio, fin);

        Map<String, BigDecimal> porMetodo = new LinkedHashMap<>();
        for (String metodo : METODOS_PAGO) {
            porMetodo.put(metodo, BigDecimal.ZERO);
        }

        BigDecimal total = BigDecimal.ZERO;
        for (Pago pago : pagos) {
            porMetodo.merge(pago.getMetodo(), pago.getMonto(), BigDecimal::add);
            total = total.add(pago.getMonto());
        }

        return new CajaResponse(fecha, pagos.size(), porMetodo, total);
    }

    private LocalDate parsearFecha(String fechaTexto) {
        if (fechaTexto == null || fechaTexto.isBlank()) {
            return LocalDate.now(ZONA_LIMA);
        }
        try {
            return LocalDate.parse(fechaTexto.trim(), DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (DateTimeParseException ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La fecha debe tener formato AAAA-MM-DD y ser una fecha válida");
        }
    }
}
