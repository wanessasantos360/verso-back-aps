
package com.example.demo.service;

import com.example.demo.dto.LivroBuscaResponseDTO;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class GoogleBooksService {

    private final RestClient restClient;

    public GoogleBooksService() {
        this.restClient = RestClient.create(
                "https://www.googleapis.com"
        );
    }

    public List<LivroBuscaResponseDTO> buscarLivros(String termo) {

        if (termo == null || termo.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "O termo de pesquisa não pode estar vazio"
            );
        }

        try {
            JsonNode resposta = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/books/v1/volumes")
                            .queryParam("q", termo.trim())
                            .queryParam("maxResults", 10)
                            .queryParam("printType", "books")
                            .build()
                    )
                    .retrieve()
                    .body(JsonNode.class);

            if (resposta == null ||
                    !resposta.path("items").isArray()) {
                return List.of();
            }

            List<LivroBuscaResponseDTO> resultados =
                    new ArrayList<>();

            for (JsonNode item : resposta.path("items")) {

                LivroBuscaResponseDTO livro = converterLivro(item);

                if (livro != null) {
                    resultados.add(livro);
                }
            }

            return resultados;

        } catch (RestClientException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Não foi possível consultar o Google Books",
                    e
            );
        }
    }

    private LivroBuscaResponseDTO converterLivro(JsonNode item) {

        JsonNode volumeInfo = item.path("volumeInfo");

        String titulo = obterTexto(volumeInfo, "title");

        if (titulo == null) {
            return null;
        }

        String autor = null;

        JsonNode autores = volumeInfo.path("authors");

        if (autores.isArray()) {
            autor = java.util.stream.StreamSupport
                    .stream(autores.spliterator(), false)
                    .map(JsonNode::asText)
                    .collect(Collectors.joining(", "));
        }

        String descricao = obterTexto(volumeInfo, "description");

        JsonNode imageLinks = volumeInfo.path("imageLinks");

        String capa = obterTexto(imageLinks, "thumbnail");

        if (capa == null) {
            capa = obterTexto(imageLinks, "smallThumbnail");
        }

        List<String> categorias = new ArrayList<>();

        JsonNode categoriasJson = volumeInfo.path("categories");

        if (categoriasJson.isArray()) {
            for (JsonNode categoria : categoriasJson) {
                categorias.add(categoria.asText());
            }
        }

        return new LivroBuscaResponseDTO(
                obterTexto(item, "id"),
                titulo,
                autor,
                descricao,
                capa,
                categorias
        );
    }

    private String obterTexto(JsonNode objeto, String campo) {

        JsonNode valor = objeto.path(campo);

        if (valor.isMissingNode() || valor.isNull()
                || valor.asText().isBlank()) {
            return null;
        }

        return valor.asText();
    }
}
