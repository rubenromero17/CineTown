package es.safareyes.cinetown.repositorios;

import es.safareyes.cinetown.modelos.Sesion;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ISesionRepository extends JpaRepository<Sesion, Integer> {

    interface OcupacionSesionProjection {
        Integer getIdSesion();
        String getTituloPelicula();
        Integer getNumeroSala();
        String getDia();
        String getHoraSesion();
        Integer getCapacidad();
        Integer getAsientosDisponibles();
        Integer getEntradasVendidas();
        Double getRecaudacionSesion();
        Double getPorcentajeOcupacion();
    }

    @Override
    @EntityGraph(attributePaths = {"pelicula", "sala"})
    Optional<Sesion> findById(Integer id);

    @EntityGraph(attributePaths = {"pelicula", "sala"})
    List<Sesion> findAllByOrderByDiaAscHoraSesionAsc();

    @EntityGraph(attributePaths = {"pelicula", "sala"})
    List<Sesion> findByDiaAndPelicula_IdOrderByHoraSesionAsc(String dia, Integer id);

    @EntityGraph(attributePaths = {"pelicula", "sala"})
    List<Sesion> findByDiaOrderByHoraSesionAsc(String dia);

    @EntityGraph(attributePaths = {"pelicula", "sala"})
    List<Sesion> findByPelicula_IdOrderByDiaAscHoraSesionAsc(Integer id);

    @Query("""
        SELECT COUNT(s) > 0
        FROM Sesion s
        WHERE s.sala.id = :idSala
          AND s.dia = :dia
          AND s.horaSesion < :finSesion
          AND s.finSesion > :horaSesion
    """)
    boolean existeSolapamiento(
            @Param("idSala") Integer idSala,
            @Param("dia") String dia,
            @Param("horaSesion") LocalTime horaSesion,
            @Param("finSesion") LocalTime finSesion
    );

    @Query(value = """
        SELECT
            s.id_sesion AS idSesion,
            p.titulo AS tituloPelicula,
            sa.numero_sala AS numeroSala,
            s.dia AS dia,
            TO_CHAR(s.hora_sesion, 'HH24:MI') AS horaSesion,
            sa.capacidad AS capacidad,
            s.asientos_disponibles AS asientosDisponibles,
            (sa.capacidad - s.asientos_disponibles) AS entradasVendidas,
            COALESCE((
                SELECT SUM(c.total)
                FROM compra c
                WHERE c.id_sesion = s.id_sesion AND c.estado = 'comprada'
            ), 0) AS recaudacionSesion,
            ROUND(((sa.capacidad - s.asientos_disponibles)::numeric / NULLIF(sa.capacidad, 0)::numeric) * 100, 2) AS porcentajeOcupacion
        FROM sesion s
        JOIN pelicula p ON s.id_pelicula = p.id_pelicula
        JOIN salas sa ON s.id_salas = sa.id_salas
        WHERE (:dia IS NULL OR s.dia = :dia)
        ORDER BY s.dia ASC, s.hora_sesion ASC, porcentajeOcupacion DESC
        """, nativeQuery = true)
    List<OcupacionSesionProjection> obtenerOcupacionSesiones(@Param("dia") String dia);
}