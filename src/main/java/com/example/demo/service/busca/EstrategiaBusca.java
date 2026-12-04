package com.example.demo.service.busca;

/**
 * Strategy: cada tipo de busca decide como o termo vira uma consulta na Open Library.
 */
public interface EstrategiaBusca {

    /** Identificador usado no cache, por exemplo "titulo". */
    String tipo();

    /** Nome do parâmetro de consulta na API da Open Library. */
    String parametro();

    /** Valor do parâmetro, já no formato que a Open Library espera. */
    String consulta(String termo);

    /** Quantidade máxima de resultados pedida à API. */
    int limite();
}
