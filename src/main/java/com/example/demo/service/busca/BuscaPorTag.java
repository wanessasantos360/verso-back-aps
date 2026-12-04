package com.example.demo.service.busca;

import java.util.Locale;
import java.util.Map;

public class BuscaPorTag implements EstrategiaBusca {

    private static final Map<String, String> TRADUCOES = Map.of(
            "fantasia", "fantasy",
            "ficção científica", "science fiction",
            "terror", "horror",
            "romance", "romance",
            "mistério", "mystery",
            "biografia", "biography",
            "história", "history",
            "poesia", "poetry"
    );

    @Override
    public String tipo() {
        return "tag";
    }

    @Override
    public String parametro() {
        return "q";
    }

    @Override
    public String consulta(String termo) {
        return "subject:" + entreAspasSeTiverEspaco(traduzir(termo));
    }

    @Override
    public int limite() {
        return 20;
    }

    private static String traduzir(String termo) {
        return TRADUCOES.getOrDefault(termo.toLowerCase(Locale.ROOT), termo);
    }

    private static String entreAspasSeTiverEspaco(String assunto) {
        return assunto.matches(".*\\s+.*") ? "\"" + assunto + "\"" : assunto;
    }
}
