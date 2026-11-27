package com.example.demo.dto;

import com.example.demo.model.PerfilModel;
import lombok.Getter;

@Getter
public class PerfilResponseDTO {

    private Long id;
    private String nomeExibicao;
    private String bio;
    private String avatar;
    private Long usuarioId;

    public PerfilResponseDTO(PerfilModel perfil) {
        this.id = perfil.getId();
        this.nomeExibicao = perfil.getNomeExibicao();
        this.bio = perfil.getBio();
        this.avatar = perfil.getAvatar();
        this.usuarioId = perfil.getUsuario().getId();
    }

}