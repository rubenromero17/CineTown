package es.safareyes.cinetown.client.mock;

import es.safareyes.cinetown.client.dto.CrearCuponRequest;
import es.safareyes.cinetown.client.dto.CuponResponse;
import es.safareyes.cinetown.exepciones.ReglaNegocioException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/integracion")
@Profile("mock")
@Slf4j
public class CoffeeStationSimulador {

    @PostMapping("/cupones")
    public CuponResponse cupon(@RequestBody CrearCuponRequest peticion)
            throws InterruptedException {
        String email = peticion.email();
        log.info("SIMULADOR CoffeeStation · cupón para {}", email);

        if (email.startsWith("lento")) { Thread.sleep(5000); } // timeout
        if (email.startsWith("malo")) { throw new ReglaNegocioException("Email no válido"); }
        if (email.startsWith("roto")) { throw new IllegalStateException("Fallo simulado"); }

        return new CuponResponse("CINE-4F7K2Q", email, "PORCENTAJE",
                new BigDecimal("20.00"), LocalDate.now().plusDays(7), 1);
    }
}