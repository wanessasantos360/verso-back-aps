package com.example.demo.dto;

import com.example.demo.model.UsuarioModel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioResponseDTO {

	private Long id;
	private String email;
	private LocalDateTime dataCriacao;

	public UsuarioResponseDTO(UsuarioModel usuario) {
		this.id = usuario.getId();
		this.email = usuario.getEmail();
		this.dataCriacao = usuario.getDataCriacao();
	}

}