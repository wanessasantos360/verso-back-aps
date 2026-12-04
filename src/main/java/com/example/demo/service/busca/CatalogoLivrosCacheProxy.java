package com.example.demo.service.busca;

import com.example.demo.dto.LivroBuscaResponseDTO;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Proxy: tem a mesma interface do catálogo real e guarda os resultados por um tempo,
 * evitando repetir a chamada HTTP para a mesma busca. Resultados vazios não são guardados.
 */
public class CatalogoLivrosCacheProxy implements CatalogoLivros {

    private final CatalogoLivros catalogo;
    private final Duration validade;
    private final Clock relogio;
    private final Map<String, Entrada> cache = new ConcurrentHashMap<>();

    public CatalogoLivrosCacheProxy(CatalogoLivros catalogo, Duration validade, Clock relogio) {
        this.catalogo = catalogo;
        this.validade = validade;
        this.relogio = relogio;
    }

    @Override
    public List<LivroBuscaResponseDTO> buscar(EstrategiaBusca estrategia, String termo) {
        String chave = estrategia.tipo() + ":" + termo.toLowerCase(Locale.ROOT);

        Entrada entrada = cache.get(chave);
        if (entrada != null && estaValida(entrada)) {
            return entrada.livros();
        }

        List<LivroBuscaResponseDTO> livros = catalogo.buscar(estrategia, termo);
        if (!livros.isEmpty()) {
            cache.put(chave, new Entrada(livros, relogio.instant()));
        }
        return livros;
    }

    private boolean estaValida(Entrada entrada) {
        return entrada.salvaEm().isAfter(relogio.instant().minus(validade));
    }

    private record Entrada(List<LivroBuscaResponseDTO> livros, Instant salvaEm) {
    }
}
