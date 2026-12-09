package es.safareyes.cinetown.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ResumenInformeDTO {
    private Long totalEntradasVendidas;
    private Double recaudacionTotal;
    private Long totalComprasActivas;
    private Long totalComprasCanceladas;
    private Double ocupacionMediaGlobal;
}