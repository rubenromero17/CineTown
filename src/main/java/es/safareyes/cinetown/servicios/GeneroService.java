package es.safareyes.cinetown.servicios;

import es.safareyes.cinetown.dto.GeneroConTotalPeliculasDTO;
import es.safareyes.cinetown.exepciones.RecursoNoEncontradoException;
import es.safareyes.cinetown.repositorios.IGeneroRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GeneroService {

    private final IGeneroRepository generoRepository;

    public List<GeneroConTotalPeliculasDTO> listarConTotalPeliculas() {
        List<GeneroConTotalPeliculasDTO> generos = generoRepository.findGeneroConTotalPeliculas();
        if (generos.isEmpty()) {
            throw new RecursoNoEncontradoException("No hay géneros registrados");
        }
        return generos;
    }
}