package com.example.demo.service;

import com.example.demo.model.ComentarioModel;
import com.example.demo.repository.ComentarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ComentarioService {

	private final ComentarioRepository comentarioRepository;

	public ComentarioService(ComentarioRepository comentarioRepository) {
		this.comentarioRepository = comentarioRepository;
	}

	public List<ComentarioModel> listar() {
		return comentarioRepository.findAll();
	}

	public ComentarioModel buscarPorId(Long id) {
		return comentarioRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Comentário não encontrado"));
	}

	public ComentarioModel salvar(ComentarioModel comentario) {
		return comentarioRepository.save(comentario);
	}

	public ComentarioModel atualizar(Long id, ComentarioModel comentario) {
		ComentarioModel existente = buscarPorId(id);
		existente.setTexto(comentario.getTexto());
		existente.setNota(comentario.getNota());
		existente.setDataComentario(comentario.getDataComentario());
		return comentarioRepository.save(existente);
	}

	public void excluir(Long id) {
		comentarioRepository.delete(buscarPorId(id));
	}

}
