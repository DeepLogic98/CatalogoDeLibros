package com.catalogo.libros.service;

import com.catalogo.libros.dto.GutendexAuthorDto;
import com.catalogo.libros.dto.GutendexBookDto;
import com.catalogo.libros.model.Autor;
import com.catalogo.libros.model.Libro;
import com.catalogo.libros.repository.AutorRepository;
import com.catalogo.libros.repository.LibroRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class CatalogoService {

    private final GutendexClient gutendexClient;
    private final LibroRepository libroRepository;
    private final AutorRepository autorRepository;

    public CatalogoService(GutendexClient gutendexClient, LibroRepository libroRepository, AutorRepository autorRepository) {
        this.gutendexClient = gutendexClient;
        this.libroRepository = libroRepository;
        this.autorRepository = autorRepository;
    }

    @Transactional
    public BusquedaLibroResultado buscarYGuardarLibroPorTitulo(String titulo) {
        Optional<GutendexBookDto> optBook;
        try {
            optBook = gutendexClient.buscarPrimerLibroPorTitulo(titulo);
        } catch (RuntimeException ex) {
            return new BusquedaLibroResultado(EstadoBusquedaLibro.ERROR_CONSULTA_API, null);
        }

        if (optBook.isEmpty()) {
            return new BusquedaLibroResultado(EstadoBusquedaLibro.NO_ENCONTRADO, null);
        }

        GutendexBookDto dto = optBook.get();

        if (dto.id() == null) {
            return new BusquedaLibroResultado(EstadoBusquedaLibro.NO_ENCONTRADO, null);
        }

        Optional<Libro> existente = libroRepository.findByGutendexId(dto.id());
        if (existente.isPresent()) {
            return new BusquedaLibroResultado(EstadoBusquedaLibro.YA_EXISTIA, existente.get());
        }

        Autor autor = resolverAutor(dto.authors());

        String idioma = (dto.languages() != null && !dto.languages().isEmpty())
                ? dto.languages().get(0).toLowerCase(Locale.ROOT)
                : null;

        Libro nuevo = new Libro(dto.id(), dto.title(), idioma, dto.download_count(), autor);
        Libro guardado = libroRepository.save(nuevo);

        return new BusquedaLibroResultado(EstadoBusquedaLibro.GUARDADO_NUEVO, guardado);
    }

    public List<Libro> listarLibros() {
        return libroRepository.findAllByOrderByTituloAsc();
    }

    public List<Autor> listarAutores() {
        return autorRepository.findAllByOrderByNombreAsc();
    }

    public List<Autor> listarAutoresVivosEnAnio(Integer anio) {
        return autorRepository.findAutoresVivosEnAnio(anio);
    }

    public List<Libro> listarLibrosPorIdioma(String idioma) {
        return libroRepository.findByIdiomaIgnoreCaseOrderByTituloAsc(idioma);
    }

    private Autor resolverAutor(List<GutendexAuthorDto> autoresDto) {
        if (autoresDto == null || autoresDto.isEmpty()) {
            return autorRepository.findByNombreIgnoreCase("Autor desconocido")
                    .orElseGet(() -> autorRepository.save(new Autor("Autor desconocido", null, null)));
        }

        GutendexAuthorDto autorApi = autoresDto.get(0);
        String nombre = autorApi.name() != null ? autorApi.name() : "Autor desconocido";

        return autorRepository.findByNombreIgnoreCase(nombre)
                .map(autorExistente -> {
                    if (autorExistente.getAnioNacimiento() == null && autorApi.birth_year() != null) {
                        autorExistente.setAnioNacimiento(autorApi.birth_year());
                    }
                    if (autorExistente.getAnioFallecimiento() == null && autorApi.death_year() != null) {
                        autorExistente.setAnioFallecimiento(autorApi.death_year());
                    }
                    return autorRepository.save(autorExistente);
                })
                .orElseGet(() -> autorRepository.save(
                        new Autor(nombre, autorApi.birth_year(), autorApi.death_year())
                ));
    }
}
