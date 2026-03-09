package com.catalogo.libros;

import com.catalogo.libros.ui.ConsolaApp;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CatalogoLibrosApplication {

    public static void main(String[] args) {
        var context = SpringApplication.run(CatalogoLibrosApplication.class, args);
        var consolaApp = context.getBean(ConsolaApp.class);
        consolaApp.ejecutar();
    }
}
