package com.example.demo.controller;

import com.example.demo.model.ComentarioModel;
import com.example.demo.service.ComentarioService;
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

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/comentarios")
public class ComentarioController {

	private final ComentarioService comentarioService;

	public ComentarioController(ComentarioService comentarioService) {
		this.comentarioService = comentarioService;
	}

	@GetMapping
	public List<ComentarioModel> listar() {
		return comentarioService.listar();
	}

	@GetMapping("/{id}")
	public ComentarioModel buscarPorId(@PathVariable Long id) {
		return comentarioService.buscarPorId(id);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ComentarioModel salvar(@RequestBody ComentarioModel comentario) {
		comentario.setDataComentario(LocalDateTime.now());
		return comentarioService.salvar(comentario);
	}

	@PutMapping("/{id}")
	public ComentarioModel atualizar(@PathVariable Long id, @RequestBody ComentarioModel comentario) {
		return comentarioService.atualizar(id, comentario);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void excluir(@PathVariable Long id) {
		comentarioService.excluir(id);
	}

}
