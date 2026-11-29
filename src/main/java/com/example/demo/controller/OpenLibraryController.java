package com.example.demo.controller;

import com.example.demo.dto.LivroBuscaResponseDTO;
import com.example.demo.service.OpenLibraryService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/integracoes/open-library")
public class OpenLibraryController {

    private final OpenLibraryService openLibraryService;

    public OpenLibraryController(OpenLibraryService openLibraryService) {
        this.openLibraryService = openLibraryService;
    }

    // Mantém a rota antiga; tipo decide título (padrão) ou tag.
    @GetMapping
    public List<LivroBuscaResponseDTO> buscarLivros(
            @RequestParam String q,
            @RequestParam(required = false, defaultValue = "titulo") String tipo
    ) {
        return openLibraryService.buscarLivros(q, tipo);
    }
}
