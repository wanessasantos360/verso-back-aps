package com.example.demo.service;

import com.example.demo.dto.LoginDTO;
import com.example.demo.dto.RecuperarSenhaDTO;
import com.example.demo.dto.UsuarioResponseDTO;
import com.example.demo.model.UsuarioModel;
import com.example.demo.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class UsuarioService {

	private final UsuarioRepository usuarioRepository;
	private final PasswordEncoder passwordEncoder;

	public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
		this.usuarioRepository = usuarioRepository;
		this.passwordEncoder = passwordEncoder;
	}

	public List<UsuarioResponseDTO> listar() {
		return usuarioRepository.findAll().stream()
				.map(UsuarioResponseDTO::new)
				.toList();
	}

	public UsuarioResponseDTO buscarPorId(Long id) {
		UsuarioModel usuario = usuarioRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado"));
		return new UsuarioResponseDTO(usuario);
	}

	public UsuarioResponseDTO salvar(UsuarioModel usuario) {
		if (usuarioRepository.existsByEmail(usuario.getEmail())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "E-mail já cadastrado");
		}
		usuario.setId(null);
		usuario.setSenha(passwordEncoder.encode(usuario.getSenha()));
		return new UsuarioResponseDTO(usuarioRepository.save(usuario));
	}

	public UsuarioResponseDTO atualizar(Long id, UsuarioModel usuario) {
		UsuarioModel existente = usuarioRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado"));

		existente.setEmail(usuario.getEmail());
		if (usuario.getSenha() != null && !usuario.getSenha().isBlank()) {
			existente.setSenha(passwordEncoder.encode(usuario.getSenha()));
		}

		return new UsuarioResponseDTO(usuarioRepository.save(existente));
	}

	public void excluir(Long id) {
		UsuarioModel existente = usuarioRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado"));
		usuarioRepository.delete(existente);
	}

	public UsuarioResponseDTO login(LoginDTO dto) {
		UsuarioModel usuario = usuarioRepository.findByEmail(dto.getEmail())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "E-mail ou senha inválidos"));

		if (!passwordEncoder.matches(dto.getSenha(), usuario.getSenha())) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "E-mail ou senha inválidos");
		}

		return new UsuarioResponseDTO(usuario);
	}

	public void recuperarSenha(RecuperarSenhaDTO dto) {
		UsuarioModel usuario = usuarioRepository.findByEmail(dto.getEmail())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "E-mail não encontrado"));

		usuario.setSenha(passwordEncoder.encode(dto.getNovaSenha()));
		usuarioRepository.save(usuario);
	}

}