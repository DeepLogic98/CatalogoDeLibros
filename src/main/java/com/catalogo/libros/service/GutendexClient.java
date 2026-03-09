package com.catalogo.libros.service;

import com.catalogo.libros.dto.GutendexBookDto;
import com.catalogo.libros.dto.GutendexResponseDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.Duration;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

@Service
public class GutendexClient {

    private final String baseUrl;
    private final Duration requestTimeout;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public GutendexClient(
            ObjectMapper objectMapper,
            @Value("${catalogo.api.base-url:https://gutendex.com/books/?search=}") String baseUrl,
            @Value("${catalogo.api.connect-timeout-seconds:10}") long connectTimeoutSeconds,
            @Value("${catalogo.api.request-timeout-seconds:15}") long requestTimeoutSeconds
    ) {
        this.baseUrl = baseUrl;
        this.requestTimeout = Duration.ofSeconds(requestTimeoutSeconds);
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(connectTimeoutSeconds))
                .build();
        this.objectMapper = objectMapper;
    }

    public Optional<GutendexBookDto> buscarPrimerLibroPorTitulo(String titulo) {
        try {
            String termino = URLEncoder.encode(titulo, StandardCharsets.UTF_8);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + termino))
                    .timeout(requestTimeout)
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new IllegalStateException("Respuesta inesperada de Gutendex: " + response.statusCode());
            }

            GutendexResponseDto body = objectMapper.readValue(response.body(), GutendexResponseDto.class);
            List<GutendexBookDto> resultados = body.results();

            if (resultados == null || resultados.isEmpty()) {
                return Optional.empty();
            }

            return Optional.of(resultados.get(0));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Consulta a Gutendex interrumpida", e);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo consultar Gutendex", e);
        }
    }
}
