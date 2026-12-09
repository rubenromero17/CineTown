package es.safareyes.cinetown.dto;

public record TokenResponse(
        String token,
        String tipo,
        long expiraEnSegundos,
        Integer idUsuario,
        String nombre,
        String email,
        String rol) {
}