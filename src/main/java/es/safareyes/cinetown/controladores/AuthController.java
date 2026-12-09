package es.safareyes.cinetown.controladores;

import es.safareyes.cinetown.dto.LoginRequest;
import es.safareyes.cinetown.dto.RegistroRequest;
import es.safareyes.cinetown.dto.TokenResponse;
import es.safareyes.cinetown.dto.UsuarioResponse;
import es.safareyes.cinetown.seguridad.JwtService;
import es.safareyes.cinetown.seguridad.UsuarioDetails;
import es.safareyes.cinetown.servicios.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UsuarioService usuarioService;

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest peticion) {
        Authentication autenticacion = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(
                        peticion.email().trim(), peticion.contrasenia()));

        UsuarioDetails detalles = (UsuarioDetails) autenticacion.getPrincipal();
        return new TokenResponse(
                jwtService.generar(detalles),
                "Bearer",
                jwtService.getSegundosDeVida(),
                detalles.usuario().getId(),
                detalles.usuario().getNombre(),
                detalles.usuario().getEmail(),
                detalles.usuario().getRol().name());
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse registro(@Valid @RequestBody RegistroRequest peticion) {
        return usuarioService.registrarCliente(peticion);
    }
}