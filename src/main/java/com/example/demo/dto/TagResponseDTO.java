package com.example.demo.dto;

import com.example.demo.model.TagModel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TagResponseDTO {

    private Long id;
    private String nome;

    public TagResponseDTO(TagModel tag) {
        this.id = tag.getId();
        this.nome = tag.getNome();
    }

}
