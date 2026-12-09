package es.safareyes.cinetown.seguridad;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class UsuarioAutenticado {

    public Optional<UsuarioDetails> actual() {
        Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();
        if (autenticacion == null
                || !autenticacion.isAuthenticated()
                || !(autenticacion.getPrincipal() instanceof UsuarioDetails detalles)) {
            return Optional.empty();
        }
        return Optional.of(detalles);
    }

    public UsuarioDetails obligatorio() {
        return actual().orElseThrow(
                () -> new AccessDeniedException("Esta operación requiere iniciar sesión"));
    }
}