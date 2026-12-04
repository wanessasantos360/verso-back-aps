package com.example.demo.service;

import com.example.demo.dto.LivroBuscaResponseDTO;
import com.example.demo.dto.OpenLibraryResponseDTO;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.SocketTimeoutException;
import java.net.URI;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OpenLibraryService {

    private static final String BASE_URL = "https://openlibrary.org";
    private static final String USER_AGENT = "Verso/1.0 (contato: seuemail@exemplo.com)";
    private static final Duration CACHE_DURACAO = Duration.ofMinutes(10);

    private static final Map<String, String> TRADUCOES_TAGS = Map.of(
            "fantasia", "fantasy",
            "ficção científica", "science fiction",
            "terror", "horror",
            "romance", "romance",
            "mistério", "mystery",
            "biografia", "biography",
            "história", "history",
            "poesia", "poetry"
    );

    private final RestTemplate restTemplate;
    private final Map<String, List<LivroBuscaResponseDTO>> cache = new ConcurrentHashMap<>();
    private final Map<String, Instant> cacheSalvoEm = new ConcurrentHashMap<>();

    public OpenLibraryService() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(3));
        factory.setReadTimeout(Duration.ofSeconds(10));
        this.restTemplate = new RestTemplate(factory);
        restTemplate.getInterceptors().add((request, body, execution) -> {
            request.getHeaders().set(HttpHeaders.USER_AGENT, USER_AGENT);
            return execution.execute(request, body);
        });
    }

    public List<LivroBuscaResponseDTO> buscarLivros(String termo, String tipo) {

        if (termo == null || termo.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "O termo de pesquisa não pode estar vazio"
            );
        }

        String tipoBusca = tipo == null || tipo.isBlank()
                ? "titulo"
                : tipo.trim().toLowerCase(Locale.ROOT);

        if (!tipoBusca.equals("titulo") && !tipoBusca.equals("tag")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Tipo inválido. Use 'titulo' ou 'tag'"
            );
        }

        String termoLimpo = termo.trim();
        String chaveCache = tipoBusca + ":" + termoLimpo.toLowerCase(Locale.ROOT);
        Instant salvoEm = cacheSalvoEm.get(chaveCache);
        if (salvoEm != null && salvoEm.isAfter(Instant.now().minus(CACHE_DURACAO))) {
            List<LivroBuscaResponseDTO> emCache = cache.get(chaveCache);
            if (emCache != null) {
                return emCache;
            }
        }

        String consulta = termoLimpo;

        if (tipoBusca.equals("tag")) {
            String chaveTag = termoLimpo.toLowerCase(Locale.ROOT);
            String nomeTag = TRADUCOES_TAGS.getOrDefault(chaveTag, termoLimpo);

            nomeTag = nomeTag.matches(".*\\s+.*")
                    ? "\"" + nomeTag + "\""
                    : nomeTag;
            consulta = "subject:" + nomeTag;
        }

        String parametroBusca = tipoBusca.equals("tag") ? "q" : "title";

        URI uri = UriComponentsBuilder.fromUriString(BASE_URL)
                .path("/search.json")
                .queryParam(parametroBusca, consulta)
                .queryParam("fields", "key,title,author_name,cover_i,isbn,first_publish_year")
                .queryParam("limit", tipoBusca.equals("titulo") ? 10 : 20)
                .build()
                .encode()
                .toUri();

        try {
            OpenLibraryResponseDTO resposta =
                    restTemplate.getForObject(uri, OpenLibraryResponseDTO.class);

            if (resposta == null || resposta.getDocs() == null
                    || resposta.getDocs().isEmpty()) {
                return List.of();
            }

            List<LivroBuscaResponseDTO> resultados = new ArrayList<>();

            for (OpenLibraryResponseDTO.Doc doc : resposta.getDocs()) {
                LivroBuscaResponseDTO livro = converterLivro(doc);

                if (livro != null) {
                    resultados.add(livro);
                }
            }

            if (!resultados.isEmpty()) {
                cache.put(chaveCache, resultados);
                cacheSalvoEm.put(chaveCache, Instant.now());
            }

            return resultados;

        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof SocketTimeoutException) {
                throw new ResponseStatusException(
                        HttpStatus.GATEWAY_TIMEOUT,
                        "A Open Library não respondeu a tempo",
                        e
                );
            }
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Não foi possível consultar o Open Library",
                    e
            );
        } catch (RestClientException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Não foi possível consultar o Open Library",
                    e
            );
        }
    }
    private LivroBuscaResponseDTO converterLivro(OpenLibraryResponseDTO.Doc doc) {

        if (doc == null || doc.getTitle() == null || doc.getTitle().isBlank()) {
            return null;
        }

        String autor = doc.getAuthorName() == null
                ? null
                : String.join(", ", doc.getAuthorName());

        String capa = doc.getCoverI() == null
                ? null
                : "https://covers.openlibrary.org/b/id/" + doc.getCoverI() + "-L.jpg";

        List<String> isbns = doc.getIsbn() == null
                ? List.of()
                : doc.getIsbn().stream()
                        .filter(isbn -> isbn != null && !isbn.isBlank())
                        .toList();

        return new LivroBuscaResponseDTO(
                doc.getKey(),
                doc.getTitle(),
                autor,
                null,
                capa,
                List.of(),
                isbns,
                doc.getFirstPublishYear()
        );
    }
}
