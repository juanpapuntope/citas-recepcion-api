package pe.edu.senati.citas_recepcion_api;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.matchesPattern;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.senati.citas_recepcion_api.comun.repository.CitaRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
@Transactional
class RamaUnoIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CitaRepository citaRepository;

    @Test
    void loginRecepcionistaDevuelveSesionSinContrasena() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"rosa.medina@terapias.pe\",\"password\":\"Clave123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usuarioId").value(10))
                .andExpect(jsonPath("$.email").value("rosa.medina@terapias.pe"))
                .andExpect(jsonPath("$.rol").value("RECEPCIONISTA"))
                .andExpect(jsonPath("$.recepcionistaId").value(1))
                .andExpect(jsonPath("$.nombre").value("Rosa Medina Torres"))
                .andExpect(jsonPath("$.turno").value("MANANA"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void validaRolYAgenda() throws Exception {
        String tokenRosa = loginToken("rosa.medina@terapias.pe");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"gerente@terapias.pe\",\"password\":\"Clave123\"}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"nueva.recepcionista@terapias.pe\",\"password\":\"Clave123\"}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"no-es-correo\",\"password\":\"Clave123\"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/agenda").header("Authorization", "Bearer " + tokenRosa))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(6)))
                .andExpect(jsonPath("$[0].horaProgramada").exists())
                .andExpect(jsonPath("$[0].horaProgramada")
                        .value(matchesPattern("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}")))
                .andExpect(jsonPath("$[0].cliente").exists())
                .andExpect(jsonPath("$[0].terapista").exists())
                .andExpect(jsonPath("$[0].servicio").exists());

        mockMvc.perform(get("/api/agenda").param("fecha", "2026-13-01")
                        .header("Authorization", "Bearer " + tokenRosa))
                .andExpect(status().isBadRequest());
    }

    @Test
    void iniciaYFinalizaAtencionesConEstadosYRecepcionistaDelToken() throws Exception {
        String tokenRosa = loginToken("rosa.medina@terapias.pe");
        String tokenJorge = loginToken("jorge.castro@terapias.pe");

        mockMvc.perform(patch("/api/atencion/24/inicio"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(patch("/api/atencion/24/inicio")
                        .header("Authorization", "Bearer " + tokenRosa))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("EN_ATENCION"));
        assertEquals(1L, citaRepository.findById(24L).orElseThrow().getRecepcionistaId());

        mockMvc.perform(patch("/api/atencion/24/inicio")
                        .header("Authorization", "Bearer " + tokenRosa))
                .andExpect(status().isConflict());

        mockMvc.perform(patch("/api/atencion/25/inicio")
                        .header("Authorization", "Bearer " + tokenJorge))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("EN_ATENCION"));
        assertEquals(2L, citaRepository.findById(25L).orElseThrow().getRecepcionistaId());

        mockMvc.perform(patch("/api/atencion/24/fin")
                        .header("Authorization", "Bearer " + tokenRosa))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ATENDIDA"));

        mockMvc.perform(patch("/api/atencion/10/fin")
                        .header("Authorization", "Bearer " + tokenRosa))
                .andExpect(status().isConflict());
        mockMvc.perform(patch("/api/atencion/999/fin")
                        .header("Authorization", "Bearer " + tokenRosa))
                .andExpect(status().isNotFound());
        mockMvc.perform(patch("/api/atencion/23/fin")
                        .header("Authorization", "Bearer " + tokenRosa))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ATENDIDA"));
    }

    private String loginToken(String email) throws Exception {
        String respuesta = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"Clave123\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(respuesta).get("token").asText();
    }
}
