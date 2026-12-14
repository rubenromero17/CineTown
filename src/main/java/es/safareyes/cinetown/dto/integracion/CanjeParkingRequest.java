package es.safareyes.cinetown.dto.integracion;

import jakarta.validation.constraints.NotBlank;

public record CanjeParkingRequest(
        @NotBlank(message = "La matrícula es obligatoria") String matricula) {}
