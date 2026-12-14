package es.safareyes.cinetown.client;

import es.safareyes.cinetown.client.dto.CrearCuponRequest;
import es.safareyes.cinetown.client.dto.CuponResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "coffeestation",
        url = "${safareyes.coffeestation.url}",
        configuration = ClienteIntegracionConfig.class)
public interface CoffeeStationClient {
    @PostMapping("/api/v1/integracion/cupones")
    CuponResponse pedirCupon(@RequestBody CrearCuponRequest peticion);
}