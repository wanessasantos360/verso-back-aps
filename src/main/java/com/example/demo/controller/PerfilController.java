package com.example.demo.controller;

import com.example.demo.dto.PerfilRequestDTO;
import com.example.demo.dto.PerfilResponseDTO;
import com.example.demo.service.PerfilService;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/perfis")
public class PerfilController {

    private final PerfilService perfilService;

    public PerfilController(PerfilService perfilService) {
        this.perfilService = perfilService;
    }

    @GetMapping
    public List<PerfilResponseDTO> listar() {
        return perfilService.listar();
    }

    @GetMapping("/{id}")
    public PerfilResponseDTO buscarPorId(@PathVariable Long id) {
        return perfilService.buscarPorId(id);
    }

    @GetMapping("/usuario/{usuarioId}")
    public PerfilResponseDTO buscarPorUsuario(@PathVariable Long usuarioId) {
        return perfilService.buscarPorUsuario(usuarioId);
    }

    @PutMapping("/usuario/{usuarioId}")
    public PerfilResponseDTO salvarOuAtualizarPorUsuario(
            @PathVariable Long usuarioId,
            @RequestBody PerfilRequestDTO dto) {
        return perfilService.salvarOuAtualizarPorUsuario(usuarioId, dto);
    }

    @DeleteMapping("/usuario/{usuarioId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluirPorUsuario(@PathVariable Long usuarioId) {
        perfilService.excluirPorUsuario(usuarioId);
    }

    @GetMapping("/me")
    public PerfilResponseDTO meuPerfil(Principal principal) {
        return perfilService.buscarPorEmail(emailAutenticado(principal));
    }

    @PutMapping("/me")
    public PerfilResponseDTO atualizar(
            Principal principal,
            @RequestBody PerfilRequestDTO dto) {

        PerfilResponseDTO perfil = meuPerfil(principal);
        return perfilService.atualizar(perfil.getId(), dto);
    }

    @DeleteMapping("/me")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(Principal principal) {
        PerfilResponseDTO perfil = meuPerfil(principal);
        perfilService.excluir(perfil.getId());
    }

    private String emailAutenticado(Principal principal) {
        if (principal == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Usuário não autenticado");
        }

        return principal.getName();
    }
}