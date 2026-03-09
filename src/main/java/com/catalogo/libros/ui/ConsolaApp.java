package com.catalogo.libros.ui;

import com.catalogo.libros.model.Autor;
import com.catalogo.libros.model.Libro;
import com.catalogo.libros.service.BusquedaLibroResultado;
import com.catalogo.libros.service.CatalogoService;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.Scanner;

@Component
public class ConsolaApp {

    private final CatalogoService catalogoService;
    private final Scanner scanner;

    public ConsolaApp(CatalogoService catalogoService) {
        this.catalogoService = catalogoService;
        this.scanner = new Scanner(System.in);
    }

    public void ejecutar() {
        int opcion = -1;

        while (opcion != 0) {
            mostrarMenu();
            opcion = leerEntero("Elige una opcion: ");

            switch (opcion) {
                case 1 -> buscarLibroPorTitulo();
                case 2 -> listarLibrosRegistrados();
                case 3 -> listarAutoresRegistrados();
                case 4 -> listarAutoresVivosPorAnio();
                case 5 -> listarLibrosPorIdioma();
                case 0 -> System.out.println("Hasta luego.");
                default -> System.out.println("Opcion invalida. Intenta de nuevo.");
            }

            if (opcion != 0) {
                System.out.println();
                System.out.println("Presiona ENTER para continuar...");
                scanner.nextLine();
            }
        }
    }

    private void mostrarMenu() {
        System.out.println("====================================");
        System.out.println("      CATALOGO DE LIBROS");
        System.out.println("====================================");
        System.out.println("1. Buscar libro por titulo");
        System.out.println("2. Listar libros registrados");
        System.out.println("3. Listar autores registrados");
        System.out.println("4. Listar autores vivos en un anio");
        System.out.println("5. Listar libros por idioma (ES, EN, FR, PT)");
        System.out.println("0. Salir");
        System.out.println("====================================");
    }

    private void buscarLibroPorTitulo() {
        System.out.print("Ingresa el titulo del libro a buscar: ");
        String titulo = scanner.nextLine().trim();

        if (titulo.isBlank()) {
            System.out.println("Debes ingresar un titulo valido.");
            return;
        }

        BusquedaLibroResultado resultado = catalogoService.buscarYGuardarLibroPorTitulo(titulo);

        switch (resultado.estado()) {
            case NO_ENCONTRADO -> System.out.println("Libro no encontrado.");
            case GUARDADO_NUEVO -> {
                System.out.println("Libro registrado correctamente:");
                imprimirLibro(resultado.libro());
            }
            case YA_EXISTIA -> {
                System.out.println("El libro ya estaba registrado. Datos existentes:");
                imprimirLibro(resultado.libro());
            }
            case ERROR_CONSULTA_API -> System.out.println("No fue posible consultar la API de libros en este momento. Intenta nuevamente.");
        }
    }

    private void listarLibrosRegistrados() {
        List<Libro> libros = catalogoService.listarLibros();

        if (libros.isEmpty()) {
            System.out.println("No hay libros registrados.");
            return;
        }

        System.out.println("\nLibros registrados:");
        libros.forEach(this::imprimirLibro);
    }

    private void listarAutoresRegistrados() {
        List<Autor> autores = catalogoService.listarAutores();

        if (autores.isEmpty()) {
            System.out.println("No hay autores registrados.");
            return;
        }

        System.out.println("\nAutores registrados:");
        for (Autor autor : autores) {
            String nacimiento = autor.getAnioNacimiento() != null ? autor.getAnioNacimiento().toString() : "Desconocido";
            String fallecimiento = autor.getAnioFallecimiento() != null ? autor.getAnioFallecimiento().toString() : "N/A";
            int cantidadLibros = autor.getLibros() != null ? autor.getLibros().size() : 0;

            System.out.printf("- %s | Nacimiento: %s | Fallecimiento: %s | Libros: %d%n",
                    autor.getNombre(), nacimiento, fallecimiento, cantidadLibros);
        }
    }

    private void listarAutoresVivosPorAnio() {
        int anio = leerEntero("Ingresa el anio a consultar: ");

        List<Autor> autores = catalogoService.listarAutoresVivosEnAnio(anio);

        if (autores.isEmpty()) {
            System.out.println("No se encontraron autores vivos en ese anio.");
            return;
        }

        System.out.println("\nAutores vivos en el anio " + anio + ":");
        autores.forEach(autor -> System.out.printf("- %s%n", autor.getNombre()));
    }

    private void listarLibrosPorIdioma() {
        System.out.print("Ingresa el idioma (ES, EN, FR, PT): ");
        String idioma = scanner.nextLine().trim().toLowerCase(Locale.ROOT);

        if (!("es".equals(idioma) || "en".equals(idioma) || "fr".equals(idioma) || "pt".equals(idioma))) {
            System.out.println("Idioma invalido. Debe ser ES, EN, FR o PT.");
            return;
        }

        List<Libro> libros = catalogoService.listarLibrosPorIdioma(idioma);

        if (libros.isEmpty()) {
            System.out.println("No hay libros registrados para el idioma " + idioma.toUpperCase(Locale.ROOT) + ".");
            return;
        }

        System.out.println("\nLibros en idioma " + idioma.toUpperCase(Locale.ROOT) + ":");
        libros.forEach(this::imprimirLibro);
    }

    private int leerEntero(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String entrada = scanner.nextLine().trim();
            try {
                return Integer.parseInt(entrada);
            } catch (NumberFormatException ex) {
                System.out.println("Ingresa un numero valido.");
            }
        }
    }

    private void imprimirLibro(Libro libro) {
        String autor = libro.getAutor() != null ? libro.getAutor().getNombre() : "Desconocido";
        System.out.printf("- Titulo: %s | Autor: %s | Idioma: %s | Descargas: %d%n",
                libro.getTitulo(),
                autor,
                libro.getIdioma() != null ? libro.getIdioma().toUpperCase(Locale.ROOT) : "N/A",
                libro.getNumeroDescargas() != null ? libro.getNumeroDescargas() : 0);
    }
}
