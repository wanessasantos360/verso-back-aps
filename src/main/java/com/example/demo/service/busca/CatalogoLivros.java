package com.example.demo.service.busca;

import com.example.demo.dto.LivroBuscaResponseDTO;

import java.util.List;

/**
 * Catálogo externo de livros. Interface comum ao catálogo real e ao proxy de cache.
 */
public interface CatalogoLivros {

    List<LivroBuscaResponseDTO> buscar(EstrategiaBusca estrategia, String termo);
}
