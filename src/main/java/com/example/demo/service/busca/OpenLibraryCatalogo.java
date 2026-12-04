package com.example.demo.service.busca;

import com.example.demo.dto.LivroBuscaResponseDTO;
import com.example.demo.dto.OpenLibraryResponseDTO;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.SocketTimeoutException;
import java.net.URI;
import java.util.List;

/**
 * Catálogo real: consulta a API de busca da Open Library e converte a resposta para o DTO do Verso.
 */
public class OpenLibraryCatalogo implements CatalogoLivros {

    private static final String BASE_URL = "https://openlibrary.org";
    private static final String CAMPOS = "key,title,author_name,cover_i,isbn,first_publish_year";
    private static final String URL_CAPA = "https://covers.openlibrary.org/b/id/%d-L.jpg";
    private static final String FALHA_NA_CONSULTA = "Não foi possível consultar o Open Library";

    private final RestTemplate restTemplate;

    public OpenLibraryCatalogo(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public List<LivroBuscaResponseDTO> buscar(EstrategiaBusca estrategia, String termo) {
        OpenLibraryResponseDTO resposta = consultar(montarUri(estrategia, termo));
        if (resposta == null || resposta.getDocs() == null) {
            return List.of();
        }
        return resposta.getDocs().stream()
                .filter(OpenLibraryCatalogo::temTitulo)
                .map(OpenLibraryCatalogo::converter)
                .toList();
    }

    private static URI montarUri(EstrategiaBusca estrategia, String termo) {
        return UriComponentsBuilder.fromUriString(BASE_URL)
                .path("/search.json")
                .queryParam(estrategia.parametro(), estrategia.consulta(termo))
                .queryParam("fields", CAMPOS)
                .queryParam("limit", estrategia.limite())
                .build()
                .encode()
                .toUri();
    }

    private OpenLibraryResponseDTO consultar(URI uri) {
        try {
            return restTemplate.getForObject(uri, OpenLibraryResponseDTO.class);
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof SocketTimeoutException) {
                throw new ResponseStatusException(HttpStatus.GATEWAY_TIMEOUT, "A Open Library não respondeu a tempo", e);
            }
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, FALHA_NA_CONSULTA, e);
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, FALHA_NA_CONSULTA, e);
        }
    }

    private static boolean temTitulo(OpenLibraryResponseDTO.Doc doc) {
        return doc != null && doc.getTitle() != null && !doc.getTitle().isBlank();
    }

    private static LivroBuscaResponseDTO converter(OpenLibraryResponseDTO.Doc doc) {
        return new LivroBuscaResponseDTO(
                doc.getKey(),
                doc.getTitle(),
                autores(doc),
                null,
                capa(doc),
                List.of(),
                isbns(doc),
                doc.getFirstPublishYear()
        );
    }

    private static String autores(OpenLibraryResponseDTO.Doc doc) {
        return doc.getAuthorName() == null ? null : String.join(", ", doc.getAuthorName());
    }

    private static String capa(OpenLibraryResponseDTO.Doc doc) {
        return doc.getCoverI() == null ? null : URL_CAPA.formatted(doc.getCoverI());
    }

    private static List<String> isbns(OpenLibraryResponseDTO.Doc doc) {
        if (doc.getIsbn() == null) {
            return List.of();
        }
        return doc.getIsbn().stream()
                .filter(isbn -> isbn != null && !isbn.isBlank())
                .toList();
    }
}
