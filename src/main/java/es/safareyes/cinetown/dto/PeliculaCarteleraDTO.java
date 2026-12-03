package es.safareyes.cinetown.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PeliculaCarteleraDTO {
    private Integer id;

    @NotBlank(message = "El título de la película no puede estar vacío")
    @Size(max = 100, message = "El título de la película no puede exceder los 100 caracteres")
    private String titulo;

    @NotBlank(message = "La clasificación de edad de la película no puede estar vacía")
    @Pattern(
            regexp = "^(TP|7|12|16|18)$",
            message = "La clasificación de edad debe ser TP, 7, 12, 16 o 18"
    )
    private String clasificacionEdad;

    @NotNull(message = "El estado de la publicación de la película no puede ser nulo")
    private Boolean publicada;

    @Size(max = 255, message = "La ruta de la portada no puede exceder los 255 caracteres")
    private String portada;

    @NotEmpty(message = "Toda película debe tener al menos un género")
    private Set<GeneroDTO> generos;
}