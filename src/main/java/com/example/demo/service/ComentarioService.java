package com.example.demo.service;

import com.example.demo.model.ComentarioModel;
import com.example.demo.model.LivroModel;
import com.example.demo.repository.ComentarioRepository;
import com.example.demo.repository.LivroRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ComentarioService {

	private final ComentarioRepository comentarioRepository;
	private final LivroRepository livroRepository;

	public ComentarioService(ComentarioRepository comentarioRepository, LivroRepository livroRepository) {
		this.comentarioRepository = comentarioRepository;
		this.livroRepository = livroRepository;
	}

	public List<ComentarioModel> listar() {
		return comentarioRepository.findAll();
	}

	public List<ComentarioModel> listarPorLivro(Long livroId) {
		buscarLivro(livroId);
		return comentarioRepository.findByLivroId(livroId);
	}

	public ComentarioModel buscarPorId(Long id) {
		return comentarioRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Comentário não encontrado"));
	}

	public ComentarioModel salvar(ComentarioModel comentario) {
		comentario.setLivro(buscarLivro(idDoLivro(comentario)));
		return comentarioRepository.save(comentario);
	}

	public ComentarioModel atualizar(Long id, ComentarioModel comentario) {
		ComentarioModel existente = buscarPorId(id);
		existente.setTexto(comentario.getTexto());
		if (comentario.getAutor() != null) {
			existente.setAutor(comentario.getAutor());
		}
		existente.setNota(comentario.getNota());
		existente.setDataComentario(comentario.getDataComentario());
		existente.setLivro(buscarLivro(idDoLivro(comentario)));
		return comentarioRepository.save(existente);
	}

	public void excluir(Long id) {
		comentarioRepository.delete(buscarPorId(id));
	}

	private Long idDoLivro(ComentarioModel comentario) {
		if (comentario.getLivro() == null || comentario.getLivro().getId() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Livro do comentário é obrigatório");
		}
		return comentario.getLivro().getId();
	}

	private LivroModel buscarLivro(Long livroId) {
		return livroRepository.findById(livroId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Livro não encontrado"));
	}

}
