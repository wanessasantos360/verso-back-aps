package com.example.demo.service.busca;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * Factory: cria a estratégia de busca a partir do parâmetro "tipo" da requisição.
 * Quem pede a busca não conhece as classes concretas; um tipo novo entra só aqui.
 */
@Component
public class EstrategiaBuscaFactory {

    private static final String TIPO_PADRAO = "titulo";

    private final Map<String, Supplier<EstrategiaBusca>> construtores = new LinkedHashMap<>();

    public EstrategiaBuscaFactory() {
        construtores.put("titulo", BuscaPorTitulo::new);
        construtores.put("tag", BuscaPorTag::new);
    }

    public EstrategiaBusca criar(String tipo) {
        Supplier<EstrategiaBusca> construtor = construtores.get(normalizar(tipo));
        if (construtor == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tipo inválido. Use " + tiposAceitos());
        }
        return construtor.get();
    }

    private static String normalizar(String tipo) {
        return tipo == null || tipo.isBlank() ? TIPO_PADRAO : tipo.trim().toLowerCase(Locale.ROOT);
    }

    private String tiposAceitos() {
        return construtores.keySet().stream()
                .map(tipo -> "'" + tipo + "'")
                .collect(Collectors.joining(" ou "));
    }
}
