package com.catalogo.libros.service;

import com.catalogo.libros.model.Libro;

public record BusquedaLibroResultado(
        EstadoBusquedaLibro estado,
        Libro libro
) {
}
