
package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LivroBuscaResponseDTO {

    private String idExterno;
    private String titulo;
    private String autor;
    private String descricao;
    private String capa;
    private List<String> categorias;
    private List<String> isbn;
    private Integer anoPublicacao;
}
