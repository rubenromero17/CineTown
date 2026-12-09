package es.safareyes.cinetown.servicios;

import es.safareyes.cinetown.dto.CompraDTO;
import es.safareyes.cinetown.dto.CrearCompraDTO;
import es.safareyes.cinetown.exepciones.ConflictoException;
import es.safareyes.cinetown.exepciones.RecursoNoEncontradoException;
import es.safareyes.cinetown.exepciones.ReglaNegocioException;
import es.safareyes.cinetown.mapper.CompraMapper;
import es.safareyes.cinetown.modelos.Compra;
import es.safareyes.cinetown.modelos.Sesion;
import es.safareyes.cinetown.modelos.Usuario;
import es.safareyes.cinetown.repositorios.ICompraRepository;
import es.safareyes.cinetown.repositorios.ISesionRepository;
import es.safareyes.cinetown.repositorios.IUsuarioRepository;
import es.safareyes.cinetown.seguridad.UsuarioAutenticado;
import es.safareyes.cinetown.seguridad.UsuarioDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CompraService {

    private static final String caracteres = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final SecureRandom secureRandom = new SecureRandom();
    private static final int horasAntelacionCancelacion = 2;

    private final ICompraRepository compraRepository;
    private final ISesionRepository sesionRepository;
    private final IUsuarioRepository usuarioRepository;
    private final CompraMapper compraMapper;
    private final UsuarioAutenticado usuarioAutenticado;

    public Page<CompraDTO> listarPaginado(String email, Pageable pageable) {
        UsuarioDetails quien = usuarioAutenticado.obligatorio();
        Usuario usuarioActual = quien.usuario();

        if (usuarioActual.getRol() == Usuario.Rol.TAQUILLA) {
            throw new AccessDeniedException("El rol TAQUILLA no tiene permiso para consultar el listado de compras");
        }

        Page<Compra> pagina;
        if (usuarioActual.getRol() == Usuario.Rol.CLIENTE) {
            pagina = compraRepository.findByUsuario_IdOrEmailIgnoreCase(
                    usuarioActual.getId(), usuarioActual.getEmail(), pageable);
        } else {
            boolean tieneEmail = email != null && !email.isBlank();
            pagina = tieneEmail
                    ? compraRepository.findByEmailIgnoreCase(email.trim(), pageable)
                    : compraRepository.findAll(pageable);
        }

        if (pagina.isEmpty()) {
            String mensaje = (usuarioActual.getRol() == Usuario.Rol.CLIENTE)
                    ? "Todavía no tienes compras registradas"
                    : "No se encontraron compras registradas";
            throw new RecursoNoEncontradoException(mensaje);
        }

        return pagina.map(this::mapearConPrecioUnitario);
    }

    public CompraDTO obtenerPorCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new ReglaNegocioException("El código de compra no puede estar vacío");
        }
        Compra compra = compraRepository.findByCodigoIgnoreCase(codigo.trim())
                .orElseThrow(() -> new RecursoNoEncontradoException("Compra no encontrada con código: " + codigo));

        Optional<UsuarioDetails> actual = usuarioAutenticado.actual();
        if (actual.isEmpty()) {
            if (compra.getUsuario() != null) {
                throw new AccessDeniedException("Debes iniciar sesión para consultar esta compra");
            }
        } else {
            Usuario usuarioLogueado = actual.get().usuario();
            if (usuarioLogueado.getRol() == Usuario.Rol.TAQUILLA) {
                throw new AccessDeniedException("El rol TAQUILLA no tiene permiso para consultar detalles de compras");
            }
            comprobarPropietarioOAdmin(compra, usuarioLogueado);
        }

        return mapearConPrecioUnitario(compra);
    }

    @Transactional
    public CompraDTO comprar(CrearCompraDTO dto) {
        Sesion sesion = sesionRepository.findById(dto.getIdSesion())
                .orElseThrow(() -> new RecursoNoEncontradoException("Sesión no encontrada con id: " + dto.getIdSesion()));

        if (!Boolean.TRUE.equals(sesion.getPelicula().getPublicada())) {
            throw new ReglaNegocioException("No se pueden comprar entradas para una película que no está en cartelera");
        }

        LocalDate fechaSesion = LocalDate.parse(sesion.getDia());
        LocalDateTime inicioSesion = LocalDateTime.of(fechaSesion, sesion.getHoraSesion());
        if (!inicioSesion.isAfter(LocalDateTime.now())) {
            throw new ReglaNegocioException("No se pueden comprar entradas para una sesión que ya ha comenzado o finalizado");
        }

        if (sesion.getAsientosDisponibles() == null || sesion.getAsientosDisponibles() < dto.getCantidad()) {
            throw new ReglaNegocioException("No hay suficientes asientos disponibles. Libres: " + sesion.getAsientosDisponibles());
        }

        Usuario usuarioCompra = null;
        String emailDto = (dto.getEmail() != null && !dto.getEmail().isBlank())
                ? dto.getEmail().trim().toLowerCase()
                : null;
        String emailCompra;

        Optional<UsuarioDetails> actual = usuarioAutenticado.actual();
        if (actual.isEmpty()) {
            if (emailDto == null) {
                throw new ReglaNegocioException("El email es obligatorio para comprar entradas sin iniciar sesión");
            }
            emailCompra = emailDto;
        } else {
            Usuario usuarioLogueado = actual.get().usuario();
            if (usuarioLogueado.getRol() == Usuario.Rol.CLIENTE) {
                usuarioCompra = usuarioRepository.findById(usuarioLogueado.getId())
                        .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
                emailCompra = usuarioCompra.getEmail();
            } else {
                if (emailDto == null) {
                    throw new ReglaNegocioException("Debes indicar el correo electrónico del comprador");
                }
                Optional<Usuario> usuarioPorEmail = usuarioRepository.findByEmailIgnoreCase(emailDto);
                if (usuarioPorEmail.isPresent()) {
                    Usuario cliente = usuarioPorEmail.get();
                    if (Boolean.FALSE.equals(cliente.getActivo())) {
                        throw new ReglaNegocioException("La cuenta de este usuario está desactivada");
                    }
                    usuarioCompra = cliente;
                    emailCompra = cliente.getEmail();
                } else {
                    usuarioCompra = null;
                    emailCompra = emailDto;
                }
            }
        }

        double precioUnitario = calcularPrecioAplicado(sesion.getPrecioBase(), fechaSesion, sesion.getHoraSesion());
        double total = Math.round((precioUnitario * dto.getCantidad()) * 100.0) / 100.0;

        sesion.setAsientosDisponibles(sesion.getAsientosDisponibles() - dto.getCantidad());
        sesionRepository.save(sesion);

        Compra compra = Compra.builder()
                .usuario(usuarioCompra)
                .sesion(sesion)
                .codigo(generarCodigoUnico())
                .cantidad(dto.getCantidad())
                .total(total)
                .estado("comprada")
                .email(emailCompra)
                .fechaCompra(LocalDateTime.now().withNano(0))
                .build();

        Compra guardada = compraRepository.save(compra);

        CompraDTO respuesta = compraMapper.toDto(guardada);
        respuesta.setPrecioUnitario(precioUnitario);
        return respuesta;
    }

    @Transactional
    public CompraDTO cancelar(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new ReglaNegocioException("El código de compra no puede estar vacío");
        }

        Compra compra = compraRepository.findByCodigoIgnoreCase(codigo.trim())
                .orElseThrow(() -> new RecursoNoEncontradoException("Compra no encontrada con código: " + codigo));

        Usuario usuarioActual = usuarioAutenticado.obligatorio().usuario();
        if (usuarioActual.getRol() == Usuario.Rol.CLIENTE) {
            comprobarPropietarioOAdmin(compra, usuarioActual);
        }

        if (!"comprada".equalsIgnoreCase(compra.getEstado())) {
            throw new ConflictoException("La compra con código " + compra.getCodigo() + " ya se encuentra cancelada");
        }

        Sesion sesion = compra.getSesion();
        LocalDateTime inicioSesion = LocalDateTime.of(LocalDate.parse(sesion.getDia()), sesion.getHoraSesion());

        if (LocalDateTime.now().isAfter(inicioSesion.minusHours(horasAntelacionCancelacion))) {
            throw new ReglaNegocioException("No se puede cancelar la compra con menos de "
                    + horasAntelacionCancelacion + " horas de antelación al inicio de la sesión");
        }

        int asientosActuales = sesion.getAsientosDisponibles() != null ? sesion.getAsientosDisponibles() : 0;
        int asientosRestaurados = asientosActuales + compra.getCantidad();
        if (sesion.getSala() != null && sesion.getSala().getCapacidad() != null) {
            asientosRestaurados = Math.min(asientosRestaurados, sesion.getSala().getCapacidad());
        }

        sesion.setAsientosDisponibles(asientosRestaurados);
        sesionRepository.save(sesion);

        compra.setEstado("cancelada");
        Compra cancelada = compraRepository.save(compra);

        return mapearConPrecioUnitario(cancelada);
    }

    private void comprobarPropietarioOAdmin(Compra compra, Usuario usuarioActual) {
        if (usuarioActual.getRol() == Usuario.Rol.ADMIN) {
            return;
        }
        boolean coincideId = compra.getUsuario() != null
                && compra.getUsuario().getId() != null
                && compra.getUsuario().getId().equals(usuarioActual.getId());
        boolean coincideEmail = compra.getEmail() != null
                && compra.getEmail().equalsIgnoreCase(usuarioActual.getEmail());

        if (!coincideId && !coincideEmail) {
            throw new AccessDeniedException("No tienes permiso para acceder o modificar una compra de otro usuario");
        }
    }

    private CompraDTO mapearConPrecioUnitario(Compra compra) {
        CompraDTO dto = compraMapper.toDto(compra);
        if (compra.getTotal() != null && compra.getCantidad() != null && compra.getCantidad() > 0) {
            dto.setPrecioUnitario(Math.round((compra.getTotal() / compra.getCantidad()) * 100.0) / 100.0);
        }
        return dto;
    }

    private String generarCodigoUnico() {
        String codigo;
        do {
            StringBuilder sb = new StringBuilder("CMP");
            for (int i = 0; i < 5; i++) {
                sb.append(caracteres.charAt(secureRandom.nextInt(caracteres.length())));
            }
            codigo = sb.toString();
        } while (compraRepository.existsByCodigo(codigo));
        return codigo;
    }

    private double calcularPrecioAplicado(double precioBase, LocalDate dia, LocalTime horaSesion) {
        DayOfWeek diaSemana = dia.getDayOfWeek();
        double precio = precioBase;

        if (diaSemana == DayOfWeek.WEDNESDAY) {
            precio = precioBase * 0.70;
        } else if (horaSesion.isBefore(LocalTime.of(14, 0))) {
            precio = precioBase * 0.80;
        } else if (diaSemana == DayOfWeek.FRIDAY || diaSemana == DayOfWeek.SATURDAY || diaSemana == DayOfWeek.SUNDAY) {
            precio = precioBase * 1.15;
        }

        return Math.round(precio * 100.0) / 100.0;
    }
}