package com.catalogo.libros.repository;

import com.catalogo.libros.model.Autor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AutorRepository extends JpaRepository<Autor, Long> {

    Optional<Autor> findByNombreIgnoreCase(String nombre);

    List<Autor> findAllByOrderByNombreAsc();

    @Query("SELECT DISTINCT a FROM Autor a WHERE a.anioNacimiento IS NOT NULL AND a.anioNacimiento <= :anio " +
            "AND (a.anioFallecimiento IS NULL OR a.anioFallecimiento >= :anio) ORDER BY a.nombre")
    List<Autor> findAutoresVivosEnAnio(@Param("anio") Integer anio);
}
