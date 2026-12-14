package es.safareyes.cinetown.client;

import es.safareyes.cinetown.seguridad.ApiKeyFilter;
import feign.RequestInterceptor;
import feign.codec.ErrorDecoder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;

public class ClienteIntegracionConfig {
    @Bean
    RequestInterceptor apiKeyInterceptor(
            @Value("${safareyes.coffeestation.api-key}") String clave) { // ← cambia fitzone
        return plantilla -> plantilla.header(ApiKeyFilter.CABECERA, clave);
    }
    @Bean
    ErrorDecoder integracionErrorDecoder() {
        return new IntegracionErrorDecoder();
    }
}