package com.example.demo.service;

import com.example.demo.dto.PerfilRequestDTO;
import com.example.demo.dto.PerfilResponseDTO;
import com.example.demo.model.PerfilModel;
import com.example.demo.model.UsuarioModel;
import com.example.demo.repository.PerfilRepository;
import com.example.demo.repository.UsuarioRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class PerfilService {

    private final PerfilRepository perfilRepository;
    private final UsuarioRepository usuarioRepository;

    public PerfilService(PerfilRepository perfilRepository,
                         UsuarioRepository usuarioRepository) {
        this.perfilRepository = perfilRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<PerfilResponseDTO> listar() {
        return perfilRepository.findAll().stream()
                .map(PerfilResponseDTO::new)
                .toList();
    }

    public PerfilResponseDTO buscarPorId(Long id) {
        return new PerfilResponseDTO(buscarPerfil(id));
    }

    public PerfilResponseDTO buscarPorUsuario(Long usuarioId) {
        PerfilModel perfil = perfilRepository
                .findByUsuarioId(usuarioId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Perfil não encontrado"));

        return new PerfilResponseDTO(perfil);
    }

    @Transactional
    public PerfilResponseDTO salvar(Long usuarioId,
                                    PerfilRequestDTO dto) {

        UsuarioModel usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuário não encontrado"));

        if (perfilRepository.findByUsuarioId(usuarioId).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Este usuário já possui um perfil");
        }

        PerfilModel perfil = new PerfilModel();
        perfil.setUsuario(usuario);

        preencherDados(perfil, dto);

        return new PerfilResponseDTO(
                perfilRepository.save(perfil));
    }

    @Transactional
    public PerfilResponseDTO salvarOuAtualizarPorUsuario(Long usuarioId,
                                                         PerfilRequestDTO dto) {
        return perfilRepository.findByUsuarioId(usuarioId)
                .map(perfilExistente -> {
                    preencherDados(perfilExistente, dto);
                    return new PerfilResponseDTO(perfilRepository.save(perfilExistente));
                })
                .orElseGet(() -> salvar(usuarioId, dto));
    }

    @Transactional
    public PerfilResponseDTO atualizar(Long id,
                                       PerfilRequestDTO dto) {

        PerfilModel perfil = buscarPerfil(id);

        preencherDados(perfil, dto);

        return new PerfilResponseDTO(
                perfilRepository.save(perfil));
    }

    @Transactional
    public void excluir(Long id) {
        perfilRepository.delete(buscarPerfil(id));
    }

    @Transactional
    public void excluirPorUsuario(Long usuarioId) {
        PerfilModel perfil = perfilRepository
                .findByUsuarioId(usuarioId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Perfil não encontrado"));

        perfilRepository.delete(perfil);
    }

    public PerfilResponseDTO buscarPorEmail(String email) {
        PerfilModel perfil = perfilRepository
                .findByUsuarioEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Perfil não encontrado"));

        return new PerfilResponseDTO(perfil);
    }

    private PerfilModel buscarPerfil(Long id) {
        return perfilRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Perfil não encontrado"));
    }

    private void preencherDados(PerfilModel perfil,
                                PerfilRequestDTO dto) {

        if (dto.getNomeExibicao() == null ||
                dto.getNomeExibicao().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "O nome de exibição é obrigatório");
        }

        if (dto.getBio() != null &&
                dto.getBio().length() > 500) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A bio deve ter até 500 caracteres");
        }

        if (dto.getAvatar() != null &&
                dto.getAvatar().length() > 2048) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A URL do avatar é muito longa");
        }

        perfil.setNomeExibicao(dto.getNomeExibicao());
        perfil.setBio(dto.getBio());
        perfil.setAvatar(dto.getAvatar());
    }
}