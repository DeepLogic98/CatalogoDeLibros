package com.catalogo.libros.repository;

import com.catalogo.libros.model.Libro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LibroRepository extends JpaRepository<Libro, Long> {

    boolean existsByGutendexId(Long gutendexId);

    Optional<Libro> findByGutendexId(Long gutendexId);

    List<Libro> findByIdiomaIgnoreCaseOrderByTituloAsc(String idioma);

    List<Libro> findAllByOrderByTituloAsc();
}
