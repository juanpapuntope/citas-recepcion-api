package pe.edu.senati.citas_recepcion_api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
@WithMockUser(roles = "RECEPCIONISTA")
class PagoIntegrationTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private JdbcTemplate jdbcTemplate;
    @Autowired private ObjectMapper objectMapper;

    private long comprobanteId;

    @BeforeEach
    void crearComprobanteDePrueba() {
        jdbcTemplate.update("INSERT INTO comprobantes (cita_id, cliente_id, tipo, serie, numero, fecha, subtotal, igv, total, estado) " +
                "VALUES (30, 1, 'BOLETA', 'B009', 9999, CURRENT_TIMESTAMP, 84.75, 15.25, 100.00, 'EMITIDO')");
        comprobanteId = jdbcTemplate.queryForObject("SELECT MAX(id) FROM comprobantes", Long.class);
    }

    @Test
    void administraPagosYValidaReglasDeNegocio() throws Exception {
        // Comprobante inexistente, anulado y payloads inválidos.
        postPago(999999, "EFECTIVO", "1.00", null).andExpect(status().isBadRequest());
        postPago(3, "EFECTIVO", "1.00", null).andExpect(status().isConflict());
        postPago(comprobanteId, "OTRO", "1.00", null).andExpect(status().isBadRequest());
        postPago(comprobanteId, "EFECTIVO", "0", null).andExpect(status().isBadRequest());
        postPago(comprobanteId, "EFECTIVO", "-1.00", null).andExpect(status().isBadRequest());
        postPago(comprobanteId, "YAPE", "1.00", null).andExpect(status().isBadRequest());
        postPago(comprobanteId, "PLIN", "1.00", "   ").andExpect(status().isBadRequest());
        postPago(comprobanteId, "TARJETA", "1.00", null).andExpect(status().isBadRequest());

        // Los cuatro medios y los pagos parciales están permitidos.
        long efectivo = crear("EFECTIVO", "10.00", null);
        long yape = crear("YAPE", "10.00", "YP-1");
        crear("PLIN", "10.00", "PL-1");
        long tarjeta = crear("TARJETA", "10.00", "TJ-1");

        mockMvc.perform(get("/api/pagos/comprobante/{id}", comprobanteId))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].comprobanteId").value(comprobanteId))
                .andExpect(jsonPath("$").isArray());
        mockMvc.perform(get("/api/pagos/{id}", efectivo)).andExpect(status().isOk())
                .andExpect(jsonPath("$.metodo").value("EFECTIVO"))
                .andExpect(jsonPath("$.fecha").exists());
        mockMvc.perform(get("/api/pagos/{id}", 999999)).andExpect(status().isNotFound());
        mockMvc.perform(get("/api/pagos")).andExpect(status().isOk());

        // Se excluye el importe anterior al validar el cambio; 70 + 10 + 10 + 10 = 100.
        mockMvc.perform(put("/api/pagos/{id}", efectivo).contentType(MediaType.APPLICATION_JSON)
                        .content(json(comprobanteId, "EFECTIVO", "70.00", null)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.monto").value(70.0));
        mockMvc.perform(put("/api/pagos/{id}", efectivo).contentType(MediaType.APPLICATION_JSON)
                        .content(json(comprobanteId, "EFECTIVO", "70.01", null)))
                .andExpect(status().isConflict());

        mockMvc.perform(delete("/api/pagos/{id}", tarjeta)).andExpect(status().isNoContent());
        mockMvc.perform(get("/api/pagos/{id}", tarjeta)).andExpect(status().isNotFound());
        mockMvc.perform(get("/api/pagos/comprobante/{id}", comprobanteId))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[2].metodo").value("PLIN"));
    }

    private long crear(String metodo, String monto, String operacion) throws Exception {
        MvcResult result = postPago(comprobanteId, metodo, monto, operacion)
                .andExpect(status().isCreated()).andExpect(jsonPath("$.fecha").exists()).andReturn();
        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        return body.get("id").asLong();
    }

    private org.springframework.test.web.servlet.ResultActions postPago(long comprobante, String metodo,
            String monto, String operacion) throws Exception {
        return mockMvc.perform(post("/api/pagos").contentType(MediaType.APPLICATION_JSON)
                .content(json(comprobante, metodo, monto, operacion)));
    }

    private String json(long comprobante, String metodo, String monto, String operacion) {
        String operation = operacion == null ? "null" : "\"" + operacion + "\"";
        return "{\"comprobanteId\":" + comprobante + ",\"metodo\":\"" + metodo
                + "\",\"monto\":" + monto + ",\"nroOperacion\":" + operation + "}";
    }
}
