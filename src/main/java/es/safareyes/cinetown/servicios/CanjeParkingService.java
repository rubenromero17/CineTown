package es.safareyes.cinetown.servicios;

import es.safareyes.cinetown.dto.integracion.CanjeParkingResponse;
import es.safareyes.cinetown.exepciones.ConflictoException;
import es.safareyes.cinetown.exepciones.RecursoNoEncontradoException;
import es.safareyes.cinetown.exepciones.ReglaNegocioException;
import es.safareyes.cinetown.modelos.Compra;
import es.safareyes.cinetown.repositorios.ICompraRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class CanjeParkingService {

    private final ICompraRepository compraRepository;

    @Transactional
    public CanjeParkingResponse canjear(String codigo, String matricula) {
        // 1. Busca la compra por su código. Si no existe -> 404
        Compra compra = compraRepository.findByCodigoIgnoreCase(codigo.trim())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Compra no encontrada con código: " + codigo));

        // 2. Si no está confirmada ("comprada" en tu modelo) -> 422
        if (!"comprada".equalsIgnoreCase(compra.getEstado())
                && !"confirmada".equalsIgnoreCase(compra.getEstado())) {
            throw new ReglaNegocioException(
                    "La compra " + compra.getCodigo() + " no está confirmada");
        }

        // 3. Si la sesión NO es de hoy -> 422
        LocalDate fechaSesion = LocalDate.parse(compra.getSesion().getDia());
        if (!fechaSesion.equals(LocalDate.now())) {
            throw new ReglaNegocioException(
                    "La sesión no corresponde al día de hoy");
        }

        // 4. Si ya estaba canjeada -> 409 (siempre ANTES de modificar nada)
        if (Boolean.TRUE.equals(compra.getCanjeadoParking())) {
            throw new ConflictoException(
                    "La entrada " + compra.getCodigo() + " ya fue canjeada");
        }

        // 5. Marca canjeadoParking = true, guarda matrícula y fecha actual, y devuelve valido = true
        LocalDateTime ahora = LocalDateTime.now().withNano(0);
        compra.setCanjeadoParking(true);
        compra.setMatriculaCanje(matricula.trim().toUpperCase());
        compra.setCanjeadoEn(ahora);
        compraRepository.save(compra);

        LocalDateTime fechaHoraSesion = LocalDateTime.of(fechaSesion, compra.getSesion().getHoraSesion());
        log.info("Entrada {} canjeada en parking para matrícula {}", compra.getCodigo(), compra.getMatriculaCanje());

        return new CanjeParkingResponse(
                compra.getCodigo(),
                true,
                fechaHoraSesion,
                ahora
        );
    }
}