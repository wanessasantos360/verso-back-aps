package com.example.demo.service.busca;

public class BuscaPorTitulo implements EstrategiaBusca {

    @Override
    public String tipo() {
        return "titulo";
    }

    @Override
    public String parametro() {
        return "title";
    }

    @Override
    public String consulta(String termo) {
        return termo;
    }

    @Override
    public int limite() {
        return 10;
    }
}
