package pe.edu.senati.citas_recepcion_api;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
@WithMockUser(roles = "RECEPCIONISTA")
@Transactional
class RamaUnoIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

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

        mockMvc.perform(get("/api/agenda"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(6)))
                .andExpect(jsonPath("$[0].horaProgramada").exists())
                .andExpect(jsonPath("$[0].horaProgramada")
                        .value(matchesPattern("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}")))
                .andExpect(jsonPath("$[0].cliente").exists())
                .andExpect(jsonPath("$[0].terapista").exists())
                .andExpect(jsonPath("$[0].servicio").exists());

        mockMvc.perform(get("/api/agenda").param("fecha", "2026-13-01"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void iniciaYFinalizaAtencionesConEstadosCorrectos() throws Exception {
        mockMvc.perform(patch("/api/atencion/25/inicio")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"recepcionistaId\":999}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(patch("/api/atencion/24/inicio")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"recepcionistaId\":1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("EN_ATENCION"));

        mockMvc.perform(patch("/api/atencion/24/inicio")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"recepcionistaId\":1}"))
                .andExpect(status().isConflict());

        mockMvc.perform(patch("/api/atencion/24/fin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ATENDIDA"));

        mockMvc.perform(patch("/api/atencion/10/fin"))
                .andExpect(status().isConflict());
        mockMvc.perform(patch("/api/atencion/999/fin"))
                .andExpect(status().isNotFound());
        mockMvc.perform(patch("/api/atencion/23/fin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ATENDIDA"));
    }
}
