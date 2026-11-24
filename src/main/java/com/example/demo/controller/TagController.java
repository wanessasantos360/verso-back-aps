package com.example.demo.controller;

import com.example.demo.dto.TagRequestDTO;
import com.example.demo.dto.TagResponseDTO;
import com.example.demo.service.TagService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tags")
public class TagController {

    private final TagService tagService;

    public TagController(TagService tagService) {
        this.tagService = tagService;
    }

    @GetMapping
    public List<TagResponseDTO> listar() {
        return tagService.listar();
    }

    @GetMapping("/{id}")
    public TagResponseDTO buscarPorId(@PathVariable Long id) {
        return tagService.buscarPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TagResponseDTO salvar(@RequestBody TagRequestDTO dto) {
        return tagService.salvar(dto);
    }

    @PutMapping("/{id}")
    public TagResponseDTO atualizar(
            @PathVariable Long id,
            @RequestBody TagRequestDTO dto
    ) {
        return tagService.atualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        tagService.excluir(id);
    }
}
