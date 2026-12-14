package es.safareyes.cinetown.dto.integracion;

import java.time.LocalDateTime;

public record CanjeParkingResponse(
        String codigo, boolean valido,
        LocalDateTime fechaSesion, LocalDateTime canjeadoEn) {}