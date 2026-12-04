package com.example.demo.service;

import com.example.demo.dto.LivroRequestDTO;
import com.example.demo.dto.LivroResponseDTO;
import com.example.demo.model.LivroModel;
import com.example.demo.repository.LivroRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class LivroService {

    private final LivroRepository livroRepository;

    public LivroService(LivroRepository livroRepository) {
        this.livroRepository = livroRepository;
    }

    public List<LivroResponseDTO> listar() {
        return livroRepository.findAll()
                .stream()
                .map(LivroResponseDTO::new)
                .toList();
    }

    public LivroResponseDTO buscarPorId(Long id) {
        return new LivroResponseDTO(buscarLivro(id));
    }

    public LivroResponseDTO salvar(LivroRequestDTO dto) {
        LivroModel livro = new LivroModel();
        preencherLivro(livro, dto);
        return new LivroResponseDTO(livroRepository.save(livro));
    }

    public LivroResponseDTO atualizar(Long id, LivroRequestDTO dto) {
        LivroModel livro = buscarLivro(id);
        preencherLivro(livro, dto);
        return new LivroResponseDTO(livroRepository.save(livro));
    }

    @Transactional
    public void excluir(Long id) {
        livroRepository.delete(buscarLivro(id));
    }

    private LivroModel buscarLivro(Long id) {
        return livroRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Livro não encontrado"
                ));
    }

    private void preencherLivro(LivroModel livro, LivroRequestDTO dto) {
        livro.setTitulo(dto.getTitle());
        livro.setAutor(dto.getAuthor());
        livro.setCapa(dto.getCover());
        livro.setDescricao(dto.getDescription());
    }
}
