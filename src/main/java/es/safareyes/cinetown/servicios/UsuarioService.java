package es.safareyes.cinetown.servicios;

import es.safareyes.cinetown.dto.CambiarRolDTO;
import es.safareyes.cinetown.dto.CrearUsuarioDTO;
import es.safareyes.cinetown.dto.RegistroRequest;
import es.safareyes.cinetown.dto.UsuarioDTO;
import es.safareyes.cinetown.dto.UsuarioResponse;
import es.safareyes.cinetown.exepciones.ConflictoException;
import es.safareyes.cinetown.exepciones.RecursoNoEncontradoException;
import es.safareyes.cinetown.exepciones.ReglaNegocioException;
import es.safareyes.cinetown.modelos.Usuario;
import es.safareyes.cinetown.repositorios.ICompraRepository;
import es.safareyes.cinetown.repositorios.IUsuarioRepository;
import es.safareyes.cinetown.seguridad.UsuarioAutenticado;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UsuarioService {

    private final IUsuarioRepository usuarioRepository;
    private final ICompraRepository compraRepository;
    private final PasswordEncoder passwordEncoder;
    private final UsuarioAutenticado usuarioAutenticado;

    @Transactional
    public UsuarioResponse registrarCliente(RegistroRequest peticion) {
        String emailNormalizado = peticion.email().trim().toLowerCase();
        if (usuarioRepository.existsByEmailIgnoreCase(emailNormalizado)) {
            throw new ConflictoException("Ya existe una cuenta registrada con el email: " + emailNormalizado);
        }

        Usuario usuario = Usuario.builder()
                .nombre(peticion.nombre().trim())
                .email(emailNormalizado)
                .contrasenia(passwordEncoder.encode(peticion.contrasenia()))
                .rol(Usuario.Rol.CLIENTE)
                .activo(true)
                .build();

        Usuario guardado = usuarioRepository.save(usuario);
        return new UsuarioResponse(
                guardado.getId(),
                guardado.getNombre(),
                guardado.getEmail(),
                guardado.getRol().name(),
                guardado.getActivo()
        );
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public UsuarioDTO crearPorAdmin(CrearUsuarioDTO dto) {
        String emailNormalizado = dto.getEmail().trim().toLowerCase();
        if (usuarioRepository.existsByEmailIgnoreCase(emailNormalizado)) {
            throw new ConflictoException("Ya existe una cuenta registrada con el email: " + emailNormalizado);
        }

        Usuario usuario = Usuario.builder()
                .nombre(dto.getNombre().trim())
                .email(emailNormalizado)
                .contrasenia(passwordEncoder.encode(dto.getContrasenia()))
                .rol(dto.getRol())
                .activo(dto.getActivo() != null ? dto.getActivo() : true)
                .build();

        return toDto(usuarioRepository.save(usuario), List.of());
    }

    @PreAuthorize("hasRole('ADMIN')")
    public List<UsuarioDTO> listarTodos() {
        List<Usuario> usuarios = usuarioRepository.findAllByOrderByIdAsc();
        List<ICompraRepository.CompraResumenClienteProjection> comprasActivas =
                compraRepository.obtenerResumenComprasClientes();

        return usuarios.stream()
                .map(usuario -> toDto(usuario, comprasActivas))
                .toList();
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public UsuarioDTO cambiarRol(Integer id, CambiarRolDTO dto) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado con id: " + id));

        Usuario adminActual = usuarioAutenticado.obligatorio().usuario();
        if (adminActual.getId().equals(usuario.getId()) && dto.getRol() != Usuario.Rol.ADMIN) {
            throw new ReglaNegocioException("No puedes quitarte tu propio rol de administrador");
        }

        usuario.setRol(dto.getRol());
        Usuario actualizado = usuarioRepository.save(usuario);
        return toDto(actualizado, compraRepository.obtenerResumenComprasClientes());
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public UsuarioDTO cambiarEstado(Integer id, Boolean activo) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado con id: " + id));

        Usuario adminActual = usuarioAutenticado.obligatorio().usuario();
        boolean nuevoEstado = activo != null ? activo : !Boolean.TRUE.equals(usuario.getActivo());
        if (adminActual.getId().equals(usuario.getId()) && !nuevoEstado) {
            throw new ReglaNegocioException("No puedes desactivar tu propia cuenta de administrador");
        }

        usuario.setActivo(nuevoEstado);
        Usuario actualizado = usuarioRepository.save(usuario);
        return toDto(actualizado, compraRepository.obtenerResumenComprasClientes());
    }

    private UsuarioDTO toDto(
            Usuario usuario,
            List<ICompraRepository.CompraResumenClienteProjection> comprasActivas) {
        long comprasCliente = 0L;
        long entradasCliente = 0L;

        String emailUsuario = usuario.getEmail() != null ? usuario.getEmail().trim().toLowerCase() : "";

        for (var c : comprasActivas) {
            boolean esClienteDeEstaCompra =
                    (c.getIdCliente() != null && c.getIdCliente().equals(usuario.getId())) ||
                            (c.getEmailCliente() != null && c.getEmailCliente().equals(emailUsuario));

            if (esClienteDeEstaCompra) {
                comprasCliente++;
                entradasCliente += c.getCantidad() != null ? c.getCantidad() : 0;
            }
        }

        return UsuarioDTO.builder()
                .id(usuario.getId())
                .nombre(usuario.getNombre())
                .email(usuario.getEmail())
                .rol(usuario.getRol().name())
                .activo(usuario.getActivo())
                .comprasCliente(comprasCliente)
                .entradasCliente(entradasCliente)
                .build();
    }
}