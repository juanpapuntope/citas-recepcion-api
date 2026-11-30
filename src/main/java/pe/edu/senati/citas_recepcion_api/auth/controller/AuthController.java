package pe.edu.senati.citas_recepcion_api.auth.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.senati.citas_recepcion_api.auth.dto.LoginRequest;
import pe.edu.senati.citas_recepcion_api.auth.dto.SesionResponse;
import pe.edu.senati.citas_recepcion_api.auth.service.AuthService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public SesionResponse login(@RequestBody(required = false) LoginRequest request) {
        return authService.login(request);
    }
}
