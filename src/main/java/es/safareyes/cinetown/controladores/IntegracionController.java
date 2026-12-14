package es.safareyes.cinetown.controladores;

import es.safareyes.cinetown.dto.integracion.CanjeParkingRequest;
import es.safareyes.cinetown.dto.integracion.CanjeParkingResponse;
import es.safareyes.cinetown.servicios.CanjeParkingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/integracion")
@RequiredArgsConstructor
public class IntegracionController {

    private final CanjeParkingService canjeParkingService;

    @PostMapping("/compras/{codigo}/canje-parking")
    public CanjeParkingResponse canjear(@PathVariable("codigo") String codigo,
                                        @Valid @RequestBody CanjeParkingRequest peticion) {
        return canjeParkingService.canjear(codigo, peticion.matricula());
    }
}