package com.example.demo.dto;

import com.example.demo.model.LivroModel;
import lombok.Getter;

@Getter
public class LivroResponseDTO {

    private final String id;
    private final String title;
    private final String author;
    private final String cover;
    private final String description;

    public LivroResponseDTO(LivroModel livro) {
        this.id = livro.getId().toString();
        this.title = livro.getTitulo();
        this.author = livro.getAutor();
        this.cover = livro.getCapa();
        this.description = livro.getDescricao();
    }
}
