package pe.edu.senati.citas_recepcion_api.seguridad;

import io.jsonwebtoken.Claims;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;

/** Datos del usuario que hizo la petición, tomados del token JWT (nunca del body). */
public final class SesionActual {

    private SesionActual() {
    }

    private static Claims datos() {
        Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();
        if (autenticacion == null || !(autenticacion.getDetails() instanceof Claims claims)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "No hay una sesión válida");
        }
        return claims;
    }

    public static Long usuarioId() {
        return datos().get("usuarioId", Long.class);
    }

    public static String rol() {
        return datos().get("rol", String.class);
    }

    /** Devuelve un id numérico guardado en los claims del token, por ejemplo "recepcionistaId". */
    public static Long id(String nombre) {
        return datos().get(nombre, Long.class);
    }

    /** OWASP API1: solo permite operar sobre recursos propios; si el id de la ruta no coincide -> 403. */
    public static void exigirPropio(String nombre, Long idDeLaRuta) {
        Long idToken = id(nombre);
        if (idDeLaRuta == null || idToken == null || !idDeLaRuta.equals(idToken)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Solo puedes ver o cambiar tus propios datos");
        }
    }
}
