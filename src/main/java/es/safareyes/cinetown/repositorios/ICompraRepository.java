package es.safareyes.cinetown.repositorios;

import es.safareyes.cinetown.dto.RecaudacionDTO;
import es.safareyes.cinetown.modelos.Compra;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ICompraRepository extends JpaRepository<Compra, Integer> {

    interface CompraResumenClienteProjection {
        Integer getIdCliente();
        String getEmailCliente();
        Integer getCantidad();
    }

    boolean existsByCodigo(String codigo);

    @EntityGraph(attributePaths = {"usuario", "sesion", "sesion.pelicula", "sesion.sala"})
    Optional<Compra> findByCodigo(String codigo);

    @EntityGraph(attributePaths = {"usuario", "sesion", "sesion.pelicula", "sesion.sala"})
    Optional<Compra> findByCodigoIgnoreCase(String codigo);

    @Override
    @EntityGraph(attributePaths = {"usuario", "sesion", "sesion.pelicula", "sesion.sala"})
    Page<Compra> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"usuario", "sesion", "sesion.pelicula", "sesion.sala"})
    Page<Compra> findByUsuario_IdOrEmailIgnoreCase(Integer idUsuario, String email, Pageable pageable);

    @EntityGraph(attributePaths = {"usuario", "sesion", "sesion.pelicula", "sesion.sala"})
    Page<Compra> findByEmailIgnoreCase(String email, Pageable pageable);

    @EntityGraph(attributePaths = {"usuario", "sesion", "sesion.pelicula", "sesion.sala"})
    Page<Compra> findByEmailIgnoreCaseOrderByFechaCompraDesc(String email, Pageable pageable);

    @Query("SELECT NEW es.safareyes.cinetown.dto.RecaudacionDTO(p.id, p.titulo, SUM(c.cantidad), SUM(c.total)) " +
            "FROM Compra c " +
            "JOIN c.sesion s " +
            "JOIN s.pelicula p " +
            "WHERE p.id = :idPelicula AND c.estado = 'comprada' " +
            "GROUP BY p.id, p.titulo")
    Optional<RecaudacionDTO> obtenerRecaudacionPelicula(@Param("idPelicula") Integer idPelicula);

    @Query("SELECT COALESCE(SUM(c.cantidad), 0) FROM Compra c WHERE c.estado = 'comprada'")
    Long obtenerTotalEntradasVendidas();

    @Query("SELECT COALESCE(SUM(c.total), 0.0) FROM Compra c WHERE c.estado = 'comprada'")
    Double obtenerRecaudacionTotalAcumulada();

    @Query("SELECT COUNT(c) FROM Compra c WHERE c.estado = 'comprada'")
    Long contarComprasActivas();

    @Query("SELECT COUNT(c) FROM Compra c WHERE c.estado = 'cancelada'")
    Long contarComprasCanceladas();

    @Query("""
        SELECT u.id AS idCliente,
               LOWER(c.email) AS emailCliente,
               c.cantidad AS cantidad
        FROM Compra c
        LEFT JOIN c.usuario u
        WHERE LOWER(c.estado) = 'comprada'
    """)
    List<CompraResumenClienteProjection> obtenerResumenComprasClientes();
}