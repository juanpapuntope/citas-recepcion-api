package pe.edu.senati.citas_recepcion_api.seguridad;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
    private final SecretKey signingKey;
    private final long minutos;

    public JwtService(
            @Value("${app.jwt.secreto}") String secreto,
            @Value("${app.jwt.minutos:60}") long minutos) {
        byte[] secretBytes = secreto.getBytes(StandardCharsets.UTF_8);
        if (secretBytes.length < 32) {
            throw new IllegalArgumentException("app.jwt.secreto debe tener al menos 32 bytes para HS256");
        }
        this.signingKey = Keys.hmacShaKeyFor(secretBytes);
        this.minutos = minutos;
    }

    public String generarToken(String email, Map<String, Object> claimsAdicionales) {
        Date emitido = new Date();
        Date expiracion = new Date(emitido.getTime() + minutos * 60_000L);
        return Jwts.builder()
                .claims(claimsAdicionales)
                .subject(email)
                .issuedAt(emitido)
                .expiration(expiracion)
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
    }

    public Claims validarYObtenerClaims(String token) {
        return Jwts.parser()
                .verifyWith((javax.crypto.SecretKey) signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public long obtenerMinutosDuracion() {
        return minutos;
    }
}
