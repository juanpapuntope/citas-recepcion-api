package pe.edu.senati.citas_recepcion_api.auth.dto;

public record SesionResponse(
        Long usuarioId,
        String email,
        String rol,
        Long recepcionistaId,
        String nombre,
        String turno,
        String token,
        long expiraEnMinutos) {
}
