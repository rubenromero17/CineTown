package es.safareyes.cinetown.client.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CuponResponse(
        String codigo, String email, String tipo,
        BigDecimal valor, LocalDate validoHasta, int usosMaximos) {}