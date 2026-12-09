package es.safareyes.cinetown.controladores;

import es.safareyes.cinetown.dto.OcupacionSesionDTO;
import es.safareyes.cinetown.dto.ResumenInformeDTO;
import es.safareyes.cinetown.servicios.InformeService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/informes")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class InformeController {

    private final InformeService informeService;

    @GetMapping("/resumen")
    public ResponseEntity<ResumenInformeDTO> obtenerResumen() {
        return ResponseEntity.ok(informeService.obtenerResumenGlobal());
    }

    @GetMapping("/ocupacion")
    public ResponseEntity<List<OcupacionSesionDTO>> obtenerOcupacion(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return ResponseEntity.ok(informeService.obtenerOcupacionPorFecha(fecha));
    }
}