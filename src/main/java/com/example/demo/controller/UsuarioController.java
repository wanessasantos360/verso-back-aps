package com.example.demo.controller;

import com.example.demo.dto.LoginDTO;
import com.example.demo.dto.RecuperarSenhaDTO;
import com.example.demo.dto.UsuarioResponseDTO;
import com.example.demo.model.UsuarioModel;
import com.example.demo.service.UsuarioService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

	private final UsuarioService usuarioService;

	public UsuarioController(UsuarioService usuarioService) {
		this.usuarioService = usuarioService;
	}

	@GetMapping
	public List<UsuarioResponseDTO> listar() {
		return usuarioService.listar();
	}

	@GetMapping("/{id}")
	public UsuarioResponseDTO buscarPorId(@PathVariable Long id) {
		return usuarioService.buscarPorId(id);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public UsuarioResponseDTO salvar(@RequestBody UsuarioModel usuario) {
		return usuarioService.salvar(usuario);
	}

	@PutMapping("/{id}")
	public UsuarioResponseDTO atualizar(@PathVariable Long id, @RequestBody UsuarioModel usuario) {
		return usuarioService.atualizar(id, usuario);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void excluir(@PathVariable Long id) {
		usuarioService.excluir(id);
	}

	@PostMapping("/login")
	public UsuarioResponseDTO login(@RequestBody LoginDTO dto) {
		return usuarioService.login(dto);
	}

	@PostMapping("/recuperar-senha")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void recuperarSenha(@RequestBody RecuperarSenhaDTO dto) {
		usuarioService.recuperarSenha(dto);
	}

}