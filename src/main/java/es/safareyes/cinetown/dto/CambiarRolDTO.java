package es.safareyes.cinetown.dto;

import es.safareyes.cinetown.modelos.Usuario;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CambiarRolDTO {

    @NotNull(message = "El nuevo rol es obligatorio")
    private Usuario.Rol rol;
}