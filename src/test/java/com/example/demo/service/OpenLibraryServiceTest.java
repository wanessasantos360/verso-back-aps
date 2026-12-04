package com.example.demo.service;

import com.example.demo.config.OpenLibraryConfig;
import com.example.demo.dto.LivroBuscaResponseDTO;
import com.example.demo.service.busca.CatalogoLivros;
import com.example.demo.service.busca.CatalogoLivrosCacheProxy;
import com.example.demo.service.busca.EstrategiaBuscaFactory;
import com.example.demo.service.busca.OpenLibraryCatalogo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.ExpectedCount;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.client.RequestMatcher;
import org.springframework.test.web.client.ResponseCreator;
import org.springframework.web.client.RestTemplate;

import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.time.Clock;
import java.time.Duration;
import java.util.List;

import static com.example.demo.support.StatusAssertions.assertStatus;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class OpenLibraryServiceTest {

    private static final String UMA_OBRA = """
            {"docs":[{"key":"/works/OL1W","title":"Dom Casmurro","author_name":["Machado de Assis"],
                      "cover_i":123,"isbn":["8535910719"],"first_publish_year":1899}]}
            """;
    private static final String SEM_RESULTADOS = """
            {"docs":[]}
            """;

    private OpenLibraryService service;
    private MockRestServiceServer servidor;

    /** Monta o mesmo grafo de objetos do OpenLibraryConfig, trocando só a rede pelo servidor simulado. */
    @BeforeEach
    void setUp() {
        RestTemplate restTemplate = new OpenLibraryConfig().openLibraryRestTemplate();
        servidor = MockRestServiceServer.bindTo(restTemplate).build();
        CatalogoLivros catalogo = new CatalogoLivrosCacheProxy(
                new OpenLibraryCatalogo(restTemplate), Duration.ofMinutes(10), Clock.systemUTC());
        service = new OpenLibraryService(new EstrategiaBuscaFactory(), catalogo);
    }

    // ---------- validação da entrada ----------

    @Test
    void termoVazioRetorna400() {
        assertStatus(() -> service.buscarLivros("   ", "titulo"),
                HttpStatus.BAD_REQUEST, "O termo de pesquisa não pode estar vazio");
    }

    @Test
    void termoNuloRetorna400() {
        assertStatus(() -> service.buscarLivros(null, "titulo"),
                HttpStatus.BAD_REQUEST, "O termo de pesquisa não pode estar vazio");
    }

    @Test
    void tipoDesconhecidoRetorna400() {
        assertStatus(() -> service.buscarLivros("duna", "autor"),
                HttpStatus.BAD_REQUEST, "Tipo inválido. Use 'titulo' ou 'tag'");
    }

    // ---------- montagem da consulta ----------

    @Test
    void tipoNuloUsaBuscaPorTitulo() {
        servidor.expect(consultaContem("title=Duna", "limit=10"))
                .andRespond(json(SEM_RESULTADOS));

        service.buscarLivros("Duna", null);

        servidor.verify();
    }

    @Test
    void tipoEmBrancoUsaBuscaPorTitulo() {
        servidor.expect(consultaContem("title=Duna"))
                .andRespond(json(SEM_RESULTADOS));

        service.buscarLivros("Duna", "  ");

        servidor.verify();
    }

    @Test
    void buscaPorTituloRemoveEspacosDasPontasEPedeOsCamposNecessarios() {
        servidor.expect(method(HttpMethod.GET))
                .andExpect(consultaContem(
                        "title=Dom Casmurro",
                        "fields=key,title,author_name,cover_i,isbn,first_publish_year",
                        "limit=10"))
                .andRespond(json(SEM_RESULTADOS));

        service.buscarLivros("  Dom Casmurro  ", "titulo");

        servidor.verify();
    }

    @Test
    void buscaPorTagTraduzOAssuntoEUsaLimite20() {
        servidor.expect(consultaContem("q=subject:fantasy", "limit=20"))
                .andRespond(json(SEM_RESULTADOS));

        service.buscarLivros("Fantasia", "tag");

        servidor.verify();
    }

    @Test
    void tipoTagIgnoraMaiusculasEEspacos() {
        servidor.expect(consultaContem("q=subject:horror"))
                .andRespond(json(SEM_RESULTADOS));

        service.buscarLivros("terror", "  TAG ");

        servidor.verify();
    }

    @Test
    void tagComEspacoViraFraseEntreAspas() {
        servidor.expect(consultaContem("q=subject:\"science fiction\""))
                .andRespond(json(SEM_RESULTADOS));

        service.buscarLivros("ficção científica", "tag");

        servidor.verify();
    }

    @Test
    void tagSemTraducaoEnviadaComoDigitada() {
        servidor.expect(consultaContem("q=subject:\"graphic novel\""))
                .andRespond(json(SEM_RESULTADOS));

        service.buscarLivros("graphic novel", "tag");

        servidor.verify();
    }

    @Test
    void enviaUserAgentIdentificandoOVerso() {
        servidor.expect(header("User-Agent", "Verso/1.0 (contato: seuemail@exemplo.com)"))
                .andRespond(json(SEM_RESULTADOS));

        service.buscarLivros("Duna", "titulo");

        servidor.verify();
    }

    // ---------- conversão da resposta ----------

    @Test
    void converteObraParaODtoDoVerso() {
        servidor.expect(consultaContem("title=Dom Casmurro")).andRespond(json(UMA_OBRA));

        List<LivroBuscaResponseDTO> livros = service.buscarLivros("Dom Casmurro", "titulo");

        assertThat(livros).singleElement().satisfies(livro -> {
            assertThat(livro.getIdExterno()).isEqualTo("/works/OL1W");
            assertThat(livro.getTitulo()).isEqualTo("Dom Casmurro");
            assertThat(livro.getAutor()).isEqualTo("Machado de Assis");
            assertThat(livro.getCapa()).isEqualTo("https://covers.openlibrary.org/b/id/123-L.jpg");
            assertThat(livro.getIsbn()).containsExactly("8535910719");
            assertThat(livro.getAnoPublicacao()).isEqualTo(1899);
            assertThat(livro.getDescricao()).isNull();
            assertThat(livro.getCategorias()).isEmpty();
        });
    }

    @Test
    void juntaVariosAutoresComVirgula() {
        servidor.expect(consultaContem("title=Good Omens")).andRespond(json("""
                {"docs":[{"key":"k","title":"Good Omens","author_name":["Terry Pratchett","Neil Gaiman"]}]}
                """));

        List<LivroBuscaResponseDTO> livros = service.buscarLivros("Good Omens", "titulo");

        assertThat(livros.get(0).getAutor()).isEqualTo("Terry Pratchett, Neil Gaiman");
    }

    @Test
    void camposOpcionaisAusentesFicamNulosOuVazios() {
        servidor.expect(consultaContem("title=Anonimo")).andRespond(json("""
                {"docs":[{"key":"k","title":"Anonimo"}]}
                """));

        LivroBuscaResponseDTO livro = service.buscarLivros("Anonimo", "titulo").get(0);

        assertThat(livro.getAutor()).isNull();
        assertThat(livro.getCapa()).isNull();
        assertThat(livro.getIsbn()).isEmpty();
        assertThat(livro.getAnoPublicacao()).isNull();
    }

    @Test
    void descartaIsbnsEmBrancoOuNulos() {
        servidor.expect(consultaContem("title=Duna")).andRespond(json("""
                {"docs":[{"key":"k","title":"Duna","isbn":["", null, "  ", "9788576573135"]}]}
                """));

        LivroBuscaResponseDTO livro = service.buscarLivros("Duna", "titulo").get(0);

        assertThat(livro.getIsbn()).containsExactly("9788576573135");
    }

    @Test
    void descartaObrasSemTitulo() {
        servidor.expect(consultaContem("title=Duna")).andRespond(json("""
                {"docs":[{"key":"a"},{"key":"b","title":"  "},null,{"key":"c","title":"Duna"}]}
                """));

        List<LivroBuscaResponseDTO> livros = service.buscarLivros("Duna", "titulo");

        assertThat(livros).extracting(LivroBuscaResponseDTO::getIdExterno).containsExactly("c");
    }

    @Test
    void respostaSemDocsRetornaListaVazia() {
        servidor.expect(consultaContem("title=Duna")).andRespond(json("{}"));

        assertThat(service.buscarLivros("Duna", "titulo")).isEmpty();
    }

    // ---------- cache ----------

    @Test
    void segundaBuscaIgualVemDoCacheSemNovaChamada() {
        servidor.expect(ExpectedCount.once(), consultaContem("title=Dom Casmurro")).andRespond(json(UMA_OBRA));

        List<LivroBuscaResponseDTO> primeira = service.buscarLivros("Dom Casmurro", "titulo");
        List<LivroBuscaResponseDTO> segunda = service.buscarLivros("  dom casmurro ", "titulo");

        servidor.verify();
        assertThat(segunda).isSameAs(primeira);
    }

    @Test
    void cacheSeparaBuscaPorTituloDeBuscaPorTag() {
        servidor.expect(consultaContem("title=romance")).andRespond(json(UMA_OBRA));
        servidor.expect(consultaContem("q=subject:romance")).andRespond(json(UMA_OBRA));

        service.buscarLivros("romance", "titulo");
        service.buscarLivros("romance", "tag");

        servidor.verify();
    }

    @Test
    void resultadoVazioNaoEntraNoCache() {
        servidor.expect(ExpectedCount.twice(), consultaContem("title=xyz")).andRespond(json(SEM_RESULTADOS));

        service.buscarLivros("xyz", "titulo");
        service.buscarLivros("xyz", "titulo");

        servidor.verify();
    }

    // ---------- falhas da Open Library ----------

    @Test
    void timeoutDeLeituraRetorna504() {
        servidor.expect(consultaContem("title=Duna"))
                .andRespond(withException(new SocketTimeoutException("Read timed out")));

        assertStatus(() -> service.buscarLivros("Duna", "titulo"),
                HttpStatus.GATEWAY_TIMEOUT, "A Open Library não respondeu a tempo");
    }

    @Test
    void falhaDeConexaoRetorna502() {
        servidor.expect(consultaContem("title=Duna"))
                .andRespond(withException(new ConnectException("Connection refused")));

        assertStatus(() -> service.buscarLivros("Duna", "titulo"),
                HttpStatus.BAD_GATEWAY, "Não foi possível consultar o Open Library");
    }

    @Test
    void erro5xxDaOpenLibraryRetorna502() {
        servidor.expect(consultaContem("title=Duna")).andRespond(withServerError());

        assertStatus(() -> service.buscarLivros("Duna", "titulo"),
                HttpStatus.BAD_GATEWAY, "Não foi possível consultar o Open Library");
    }

    // ---------- auxiliares ----------

    /** Confere a query string já decodificada, para não depender de como o encoder escapa aspas e espaços. */
    private static RequestMatcher consultaContem(String... trechos) {
        return request -> {
            assertThat(request.getURI().getHost()).isEqualTo("openlibrary.org");
            assertThat(request.getURI().getPath()).isEqualTo("/search.json");
            assertThat(request.getURI().getQuery()).contains(trechos);
        };
    }

    private static ResponseCreator json(String corpo) {
        return withSuccess(corpo, MediaType.APPLICATION_JSON);
    }
}
