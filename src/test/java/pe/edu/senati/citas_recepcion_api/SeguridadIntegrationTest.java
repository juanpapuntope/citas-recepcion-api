package pe.edu.senati.citas_recepcion_api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.senati.citas_recepcion_api.comun.repository.UsuarioRepository;
import pe.edu.senati.citas_recepcion_api.seguridad.JwtService;
import pe.edu.senati.citas_recepcion_api.seguridad.SesionActual;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
class SeguridadIntegrationTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private UsuarioRepository usuarios;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private JwtService jwtService;

    @Value("${app.jwt.secreto}") private String secretoJwt;

    @Test
    void loginDevuelveTokenDe60MinutosYConservaBcrypt() throws Exception {
        String hash = usuarios.findByEmail("rosa.medina@terapias.pe").orElseThrow().getPassword();
        assertNotEquals("Clave123", hash);
        assertTrue(hash.startsWith("$2"));
        assertTrue(passwordEncoder.matches("Clave123", hash));

        String respuesta = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"rosa.medina@terapias.pe\",\"password\":\"Clave123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.expiraEnMinutos").value(60))
                .andExpect(jsonPath("$.usuarioId").value(10))
                .andReturn().getResponse().getContentAsString();

        String token = objectMapper.readTree(respuesta).get("token").asText();
        mockMvc.perform(get("/api/agenda").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void rutasProtegidasRechazanAusenciaTokenBasicYTokenAlteradoOVencido() throws Exception {
        mockMvc.perform(get("/api/agenda")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/agenda").with(httpBasic("rosa.medina@terapias.pe", "Clave123")))
                .andExpect(status().isUnauthorized());

        String valido = tokenValido();
        String alterado = valido.substring(0, valido.length() - 2) + "xx";
        mockMvc.perform(get("/api/agenda").header("Authorization", "Bearer " + alterado))
                .andExpect(status().isUnauthorized());

        Date ahora = new Date();
        String vencido = Jwts.builder()
                .subject("rosa.medina@terapias.pe")
                .claim("rol", "RECEPCIONISTA")
                .issuedAt(new Date(ahora.getTime() - 120_000))
                .expiration(new Date(ahora.getTime() - 60_000))
                .signWith(Keys.hmacShaKeyFor(secretoJwt.getBytes(StandardCharsets.UTF_8)), Jwts.SIG.HS256)
                .compact();
        mockMvc.perform(get("/api/agenda").header("Authorization", "Bearer " + vencido))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rolNoAutorizadoYErroresDeNegocioConservanSuEstado() throws Exception {
        mockMvc.perform(get("/api/agenda").with(httpBasic("gerente@terapias.pe", "Clave123")))
                .andExpect(status().isUnauthorized());

        String tokenGerente = Jwts.builder()
                .subject("gerente@terapias.pe")
                .claim("rol", "GERENTE")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 60_000))
                .signWith(Keys.hmacShaKeyFor(secretoJwt.getBytes(StandardCharsets.UTF_8)), Jwts.SIG.HS256)
                .compact();
        mockMvc.perform(get("/api/agenda").header("Authorization", "Bearer " + tokenGerente))
                .andExpect(status().isForbidden());

        // El controlador de comprobantes responde 404 al buscar un identificador inexistente.
        mockMvc.perform(get("/api/comprobantes/999999")
                        .header("Authorization", "Bearer " + tokenValido()))
                .andExpect(status().isNotFound());
    }

    @Test
    void sesionActualLeeClaimsDelTokenYExigePropio() throws Exception {
        SecurityContextHolder.clearContext();
        ResponseStatusException sinSesion = assertThrows(ResponseStatusException.class, SesionActual::usuarioId);
        assertEquals(HttpStatus.UNAUTHORIZED, sinSesion.getStatusCode());

        Claims claims = jwtService.validarYObtenerClaims(tokenValido());
        var auth = new UsernamePasswordAuthenticationToken(
                claims.getSubject(), null, List.of(new SimpleGrantedAuthority("ROLE_RECEPCIONISTA")));
        auth.setDetails(claims);
        SecurityContextHolder.getContext().setAuthentication(auth);
        try {
            assertEquals(10L, SesionActual.usuarioId());
            assertEquals("RECEPCIONISTA", SesionActual.rol());
            assertEquals(1L, SesionActual.id("recepcionistaId"));
            SesionActual.exigirPropio("recepcionistaId", 1L);

            ResponseStatusException ajeno = assertThrows(ResponseStatusException.class,
                    () -> SesionActual.exigirPropio("recepcionistaId", 2L));
            assertEquals(HttpStatus.FORBIDDEN, ajeno.getStatusCode());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private String tokenValido() throws Exception {
        String respuesta = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"rosa.medina@terapias.pe\",\"password\":\"Clave123\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        JsonNode json = objectMapper.readTree(respuesta);
        return json.get("token").asText();
    }
}
