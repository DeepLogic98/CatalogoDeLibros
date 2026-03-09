# Catalogo de libros (Consola)

Aplicacion de consola en Java 17 con Spring Boot, Spring Data JPA y PostgreSQL.
Consume la API de Gutendex para buscar libros por titulo y guardarlos localmente.

## Funcionalidades implementadas

1. Buscar libro por titulo en Gutendex y guardarlo en BD.
2. Listar libros registrados.
3. Listar autores registrados.
4. Listar autores vivos en un anio.
5. Listar libros por idioma (ES, EN, FR, PT).

Reglas incluidas:
- Si no existe un libro para la busqueda, muestra "Libro no encontrado".
- No permite insertar el mismo libro dos veces (por `gutendexId`).
- Si la API no responde o hay error de red, informa error de consulta sin confundirlo con "no encontrado".

## Requisitos

- Java 17
- Maven 3.9+
- PostgreSQL 14+ (o compatible)

## Configuracion de base de datos

1. Crear la base de datos:

```sql
CREATE DATABASE catalogo_libros;
```

2. Puedes ajustar credenciales en `src/main/resources/application.properties` o usar variables de entorno:

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`

Variables opcionales de la API:

- `GUTENDEX_BASE_URL`
- `GUTENDEX_CONNECT_TIMEOUT_SECONDS`
- `GUTENDEX_REQUEST_TIMEOUT_SECONDS`

## Ejecutar

```bash
mvn spring-boot:run
```

Al iniciar, veras el menu de consola para operar el catalogo.

## API utilizada

- Gutendex: https://gutendex.com/
