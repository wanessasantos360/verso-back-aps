package com.example.demo.service;

import com.example.demo.dto.LivroBuscaResponseDTO;
import com.example.demo.service.busca.CatalogoLivros;
import com.example.demo.service.busca.EstrategiaBusca;
import com.example.demo.service.busca.EstrategiaBuscaFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class OpenLibraryService {

    private final EstrategiaBuscaFactory estrategias;
    private final CatalogoLivros catalogo;

    public OpenLibraryService(EstrategiaBuscaFactory estrategias, CatalogoLivros catalogo) {
        this.estrategias = estrategias;
        this.catalogo = catalogo;
    }

    public List<LivroBuscaResponseDTO> buscarLivros(String termo, String tipo) {
        if (termo == null || termo.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O termo de pesquisa não pode estar vazio");
        }
        EstrategiaBusca estrategia = estrategias.criar(tipo);
        return catalogo.buscar(estrategia, termo.trim());
    }
}
