package es.safareyes.cinetown.controladores;

import es.safareyes.cinetown.dto.CambiarRolDTO;
import es.safareyes.cinetown.dto.CrearUsuarioDTO;
import es.safareyes.cinetown.dto.UsuarioDTO;
import es.safareyes.cinetown.servicios.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/usuarios")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class UsuarioController {

    private final UsuarioService usuarioService;

    @GetMapping
    public List<UsuarioDTO> listarTodos() {
        return usuarioService.listarTodos();
    }

    @PostMapping
    public ResponseEntity<UsuarioDTO> crearUsuario(@Valid @RequestBody CrearUsuarioDTO dto) {
        UsuarioDTO creado = usuarioService.crearPorAdmin(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @PatchMapping("/{id}/rol")
    public UsuarioDTO cambiarRol(
            @PathVariable Integer id,
            @Valid @RequestBody CambiarRolDTO dto) {
        return usuarioService.cambiarRol(id, dto);
    }

    @PatchMapping("/{id}/activo")
    public UsuarioDTO cambiarEstado(
            @PathVariable Integer id,
            @RequestParam(required = false) Boolean activo) {
        return usuarioService.cambiarEstado(id, activo);
    }
}