package pe.edu.senati.citas_recepcion_api.cobro;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.senati.citas_recepcion_api.comun.entity.Comprobante;
import pe.edu.senati.citas_recepcion_api.comun.repository.ComprobanteRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
@WithMockUser(roles = "RECEPCIONISTA")
@Transactional
class CobrosCajaIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ComprobanteRepository comprobanteRepository;

    @Test
    void nombresDevuelveTodosLosClientesTerapistasYServicios() throws Exception {
        mockMvc.perform(get("/api/nombres"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clientes.length()").value(12))
                .andExpect(jsonPath("$.terapistas.length()").value(6))
                .andExpect(jsonPath("$.servicios.length()").value(8))
                .andExpect(jsonPath("$.clientes['1']").value("Ana María Quispe Huamán"))
                .andExpect(jsonPath("$.terapistas['1']").value("María Gutiérrez León"))
                .andExpect(jsonPath("$.servicios['1']").value("Fisioterapia"));
    }

    @Test
    void pendientesDevuelveCitas3Y21YSaleAlEmitirComprobante() throws Exception {
        mockMvc.perform(get("/api/cobros/pendientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].citaId", containsInAnyOrder(3, 21)))
                .andExpect(jsonPath("$[0].clienteId").isNumber())
                .andExpect(jsonPath("$[0].cliente").isString())
                .andExpect(jsonPath("$[0].dni").isString())
                .andExpect(jsonPath("$[0].servicio").isString())
                .andExpect(jsonPath("$[0].costo").isNumber())
                .andExpect(jsonPath("$[0].horaFin", matchesPattern("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}")));

        Comprobante emitido = new Comprobante();
        emitido.setCitaId(21L);
        emitido.setClienteId(2L);
        emitido.setTipo("BOLETA");
        emitido.setSerie("B001");
        emitido.setNumero(99);
        emitido.setFecha(LocalDateTime.now(ZoneId.of("America/Lima")));
        emitido.setSubtotal(new BigDecimal("110.17"));
        emitido.setIgv(new BigDecimal("19.83"));
        emitido.setTotal(new BigDecimal("130.00"));
        emitido.setEstado("EMITIDO");
        comprobanteRepository.saveAndFlush(emitido);

        mockMvc.perform(get("/api/cobros/pendientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].citaId").value(3))
                .andExpect(jsonPath("$[*].citaId", not(containsInAnyOrder(21))));
    }

    @Test
    void cajaHoyYDiaSinPagosYFechaInvalida() throws Exception {
        String hoy = LocalDate.now(ZoneId.of("America/Lima")).toString();

        mockMvc.perform(get("/api/caja"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fecha").value(hoy))
                .andExpect(jsonPath("$.cantidadPagos", greaterThanOrEqualTo(0)))
                .andExpect(jsonPath("$.porMetodo.EFECTIVO").isNumber())
                .andExpect(jsonPath("$.porMetodo.TARJETA").isNumber())
                .andExpect(jsonPath("$.porMetodo.YAPE").isNumber())
                .andExpect(jsonPath("$.porMetodo.PLIN").isNumber())
                .andExpect(jsonPath("$.total").isNumber());

        mockMvc.perform(get("/api/caja").param("fecha", "2020-01-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fecha").value("2020-01-01"))
                .andExpect(jsonPath("$.cantidadPagos").value(0))
                .andExpect(jsonPath("$.porMetodo.EFECTIVO").value(0))
                .andExpect(jsonPath("$.porMetodo.TARJETA").value(0))
                .andExpect(jsonPath("$.porMetodo.YAPE").value(0))
                .andExpect(jsonPath("$.porMetodo.PLIN").value(0))
                .andExpect(jsonPath("$.total", is(0)));

        mockMvc.perform(get("/api/caja").param("fecha", "2026-13-01"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/caja").param("fecha", "2026-02-29"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/caja").param("fecha", "fecha-mala"))
                .andExpect(status().isBadRequest());
    }
}
