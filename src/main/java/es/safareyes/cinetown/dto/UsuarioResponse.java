package es.safareyes.cinetown.dto;

public record UsuarioResponse(
        Integer id,
        String nombre,
        String email,
        String rol,
        Boolean activo) {
}