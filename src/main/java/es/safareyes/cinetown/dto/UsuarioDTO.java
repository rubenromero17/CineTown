package es.safareyes.cinetown.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UsuarioDTO {
    private Integer id;
    private String nombre;
    private String email;
    private String rol;
    private Boolean activo;
    private Long comprasCliente;
    private Long entradasCliente;
}