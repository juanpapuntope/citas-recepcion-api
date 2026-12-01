package pe.edu.senati.citas_recepcion_api.auth.service;

import java.util.regex.Pattern;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.senati.citas_recepcion_api.auth.dto.LoginRequest;
import pe.edu.senati.citas_recepcion_api.auth.dto.SesionResponse;
import pe.edu.senati.citas_recepcion_api.comun.entity.Recepcionista;
import pe.edu.senati.citas_recepcion_api.comun.entity.Usuario;
import pe.edu.senati.citas_recepcion_api.comun.repository.RecepcionistaRepository;
import pe.edu.senati.citas_recepcion_api.comun.repository.UsuarioRepository;
import pe.edu.senati.citas_recepcion_api.seguridad.JwtService;

@Service
public class AuthService {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private final UsuarioRepository usuarioRepository;
    private final RecepcionistaRepository recepcionistaRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository, RecepcionistaRepository recepcionistaRepository,
            PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.recepcionistaRepository = recepcionistaRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public SesionResponse login(LoginRequest request) {
        String email = request == null ? null : request.email();
        String password = request == null ? null : request.password();
        if (email == null || email.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El correo es obligatorio");
        }
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Correo no válido");
        }
        if (password == null || password.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña es obligatoria");
        }

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos"));
        if (!passwordEncoder.matches(password, usuario.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos");
        }
        if (!usuario.getActivo()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "El usuario está inactivo");
        }
        String rol = usuario.getRol().getNombre();
        if (!"RECEPCIONISTA".equals(rol)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Esta API es solo para recepción (rol: " + rol + ")");
        }
        Recepcionista recepcionista = recepcionistaRepository.findByUsuarioId(usuario.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN, "La cuenta aún no tiene datos de recepcionista"));
        String token = jwtService.generarToken(usuario.getEmail(), Map.of(
                "usuarioId", usuario.getId(),
                "rol", rol,
                "recepcionistaId", recepcionista.getId()));
        return new SesionResponse(
                usuario.getId(),
                usuario.getEmail(),
                rol,
                recepcionista.getId(),
                recepcionista.getNombres() + " " + recepcionista.getApellidos(),
                recepcionista.getTurno(),
                token,
                jwtService.obtenerMinutosDuracion());
    }
}
