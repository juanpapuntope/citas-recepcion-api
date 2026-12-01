package pe.edu.senati.citas_recepcion_api;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.senati.citas_recepcion_api.comun.repository.UsuarioRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
class SeguridadIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UsuarioRepository usuarios;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void contrasenasSeMigranAHashBcryptYLoginLasValida() throws Exception {
        String hash = usuarios.findByEmail("rosa.medina@terapias.pe").orElseThrow().getPassword();
        assertNotEquals("Clave123", hash);
        assertTrue(hash.startsWith("$2"));
        assertTrue(passwordEncoder.matches("Clave123", hash));

        mockMvc.perform(get("/api/agenda")
                        .with(httpBasic("rosa.medina@terapias.pe", "Clave123")))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/agenda")
                        .with(httpBasic("rosa.medina@terapias.pe", "incorrecta")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rutasApiRequierenAutenticacionYElRolRecepcionista() throws Exception {
        mockMvc.perform(get("/api/agenda"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/agenda")
                        .with(httpBasic("gerente@terapias.pe", "Clave123")))
                .andExpect(status().isForbidden());
    }
}
