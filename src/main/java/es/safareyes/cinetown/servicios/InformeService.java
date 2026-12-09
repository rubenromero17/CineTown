package es.safareyes.cinetown.servicios;

import es.safareyes.cinetown.dto.OcupacionSesionDTO;
import es.safareyes.cinetown.dto.ResumenInformeDTO;
import es.safareyes.cinetown.repositorios.ICompraRepository;
import es.safareyes.cinetown.repositorios.ISesionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@PreAuthorize("hasRole('ADMIN')")
public class InformeService {

    private final ICompraRepository compraRepository;
    private final ISesionRepository sesionRepository;

    public ResumenInformeDTO obtenerResumenGlobal() {
        Long totalEntradas = compraRepository.obtenerTotalEntradasVendidas();
        Double recaudacion = compraRepository.obtenerRecaudacionTotalAcumulada();
        Long activas = compraRepository.contarComprasActivas();
        Long canceladas = compraRepository.contarComprasCanceladas();

        List<OcupacionSesionDTO> sesiones = obtenerOcupacionPorFecha(null);
        double ocupacionMedia = 0.0;
        if (!sesiones.isEmpty()) {
            double sumaPorcentajes = sesiones.stream()
                    .mapToDouble(s -> s.getPorcentajeOcupacion() != null ? s.getPorcentajeOcupacion() : 0.0)
                    .sum();
            ocupacionMedia = Math.round((sumaPorcentajes / sesiones.size()) * 100.0) / 100.0;
        }

        return ResumenInformeDTO.builder()
                .totalEntradasVendidas(totalEntradas != null ? totalEntradas : 0L)
                .recaudacionTotal(recaudacion != null ? Math.round(recaudacion * 100.0) / 100.0 : 0.0)
                .totalComprasActivas(activas != null ? activas : 0L)
                .totalComprasCanceladas(canceladas != null ? canceladas : 0L)
                .ocupacionMediaGlobal(ocupacionMedia)
                .build();
    }

    public List<OcupacionSesionDTO> obtenerOcupacionPorFecha(LocalDate fecha) {
        String diaStr = (fecha != null) ? fecha.toString() : null;

        return sesionRepository.obtenerOcupacionSesiones(diaStr)
                .stream()
                .map(fila -> OcupacionSesionDTO.builder()
                        .idSesion(fila.getIdSesion() != null ? fila.getIdSesion() : 0)
                        .tituloPelicula(fila.getTituloPelicula() != null ? fila.getTituloPelicula() : "")
                        .numeroSala(fila.getNumeroSala() != null ? fila.getNumeroSala() : 0)
                        .dia(fila.getDia() != null ? fila.getDia() : "")
                        .horaSesion(fila.getHoraSesion() != null ? fila.getHoraSesion() : "")
                        .capacidad(fila.getCapacidad() != null ? fila.getCapacidad() : 0)
                        .asientosDisponibles(fila.getAsientosDisponibles() != null ? fila.getAsientosDisponibles() : 0)
                        .entradasVendidas(fila.getEntradasVendidas() != null ? fila.getEntradasVendidas() : 0)
                        .recaudacionSesion(redondear(fila.getRecaudacionSesion()))
                        .porcentajeOcupacion(redondear(fila.getPorcentajeOcupacion()))
                        .build())
                .toList();
    }

    private Double redondear(Double valor) {
        return valor != null ? Math.round(valor * 100.0) / 100.0 : 0.0;
    }
}