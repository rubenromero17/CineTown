package es.safareyes.cinetown.servicios;

import es.safareyes.cinetown.client.CoffeeStationClient;
import es.safareyes.cinetown.client.IntegracionErrorDecoder;
import es.safareyes.cinetown.client.dto.CrearCuponRequest;
import es.safareyes.cinetown.client.dto.CuponResponse;
import es.safareyes.cinetown.dto.ResultadoIntegracion;
import es.safareyes.cinetown.modelos.Compra;
import es.safareyes.cinetown.repositorios.ICompraRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class CuponCafeteriaService {

    private static final String SERVICIO = "COFFEESTATION";

    private final CoffeeStationClient coffeeStationClient;
    private final ICompraRepository compraRepository;

    public ResultadoIntegracion pedirCupon(Compra compra) {
        // 1 · Si la compra no tiene email de contacto, no hay a quién emitirlo: noAplica(...)
        if (compra.getEmail() == null || compra.getEmail().isBlank()) {
            return ResultadoIntegracion.noAplica(
                    SERVICIO, "La compra no tiene email de contacto");
        }

        try {
            // 2 · Monta la petición con el email, origen "CINETOWN" y
            // referencia = el código de la compra. Llama y lee la respuesta.
            CrearCuponRequest peticion = new CrearCuponRequest(
                    compra.getEmail(),
                    "CINETOWN",
                    compra.getCodigo()
            );
            CuponResponse respuesta = coffeeStationClient.pedirCupon(peticion);

            // 3 · Guarda el código del cupón en la compra y devuelve ok(...),
            // contando qué cupón le ha tocado.
            compra.setCodigoCupon(respuesta.codigo());
            compraRepository.save(compra);

            return ResultadoIntegracion.ok(
                    SERVICIO,
                    "Cupón emitido: " + respuesta.codigo() + " (" + respuesta.valor() + "%)",
                    true
            );

        } catch (IntegracionErrorDecoder.IntegracionRechazadaException e) {
            // 4 · La cafetería ha dicho que no (por ejemplo, 400 por un email raro).
            // log.warn y rechazado(...).
            log.warn("CoffeeStation rechazó emitir cupón para compra {}: {}", compra.getCodigo(), e.getMessage());
            return ResultadoIntegracion.rechazado(
                    SERVICIO, "CoffeeStation rechazó la solicitud del cupón");

        } catch (IntegracionErrorDecoder.IntegracionNoDisponibleException | FeignException e) {
            // 5 · La cafetería no responde. log.error y noDisponible(...).
            // LA COMPRA SE CONFIRMA IGUAL: las entradas no dependen del cupón.
            log.error("CoffeeStation no disponible al pedir cupón para compra {}: {}", compra.getCodigo(), e.getMessage());
            return ResultadoIntegracion.noDisponible(
                    SERVICIO, "Cafetería no disponible; compra confirmada sin cupón");
        }
    }
}