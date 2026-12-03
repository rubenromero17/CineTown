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
public class DetallePeliculaDTO {
    private Integer id;

    @NotBlank(message = "El título de la película no puede estar vacío")
    @Size(max = 100, message = "El título de la película no puede exceder los 100 caracteres")
    private String titulo;

    @NotBlank(message = "La sinopsis de la película no puede estar vacía")
    @Size(max = 1000, message = "La sinopsis de la película no puede exceder los 1000 caracteres")
    private String sinopsis;

    @NotNull(message = "La duración es obligatoria")
    @Min(value = 1, message = "La duración debe ser al menos 1 minuto")
    @Max(value = 300, message = "La duración no puede superar los 300 minutos")
    private Integer duracion;

    @NotNull(message = "El año de la película no puede ser nulo")
    @Min(value = 1888, message = "El año de la película debe ser al menos 1888")
    private Integer anio;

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

    @Size(max = 255, message = "El enlace del tráiler no puede exceder los 255 caracteres")
    private String trailer;

    @NotEmpty(message = "Toda película debe tener al menos un género")
    private Set<GeneroDTO> generos;
}