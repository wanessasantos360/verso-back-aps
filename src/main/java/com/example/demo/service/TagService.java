package com.example.demo.service;

import com.example.demo.dto.TagRequestDTO;
import com.example.demo.dto.TagResponseDTO;
import com.example.demo.model.TagModel;
import com.example.demo.repository.TagRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class TagService {

    private final TagRepository tagRepository;

    public TagService(TagRepository tagRepository) {
        this.tagRepository = tagRepository;
    }

    public List<TagResponseDTO> listar() {
        return tagRepository.findAll()
                .stream()
                .map(TagResponseDTO::new)
                .toList();
    }

    public TagResponseDTO buscarPorId(Long id) {
        TagModel tag = tagRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Tag não encontrada"
                ));

        return new TagResponseDTO(tag);
    }

    public TagResponseDTO salvar(TagRequestDTO dto) {
        TagModel tag = new TagModel();
        tag.setNome(dto.getNome());

        TagModel tagSalva = tagRepository.save(tag);

        return new TagResponseDTO(tagSalva);
    }

    public TagResponseDTO atualizar(Long id, TagRequestDTO dto) {
        TagModel tag = tagRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Tag não encontrada"
                ));

        tag.setNome(dto.getNome());

        TagModel tagAtualizada = tagRepository.save(tag);

        return new TagResponseDTO(tagAtualizada);
    }

    public void excluir(Long id) {
        if (!tagRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Tag não encontrada"
            );
        }

        tagRepository.deleteById(id);
    }
}
