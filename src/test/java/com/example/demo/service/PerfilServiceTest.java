package com.example.demo.service;

import com.example.demo.dto.PerfilRequestDTO;
import com.example.demo.dto.PerfilResponseDTO;
import com.example.demo.model.PerfilModel;
import com.example.demo.model.UsuarioModel;
import com.example.demo.repository.PerfilRepository;
import com.example.demo.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Optional;

import static com.example.demo.support.StatusAssertions.assertStatus;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PerfilServiceTest {

    @Mock
    private PerfilRepository perfilRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private PerfilService service;

    // ---------- consultas ----------

    @Test
    void listarConverteTodosOsPerfis() {
        when(perfilRepository.findAll()).thenReturn(List.of(perfil(1L, "Ana", usuario(10L))));

        assertThat(service.listar()).extracting(PerfilResponseDTO::getUsuarioId).containsExactly(10L);
    }

    @Test
    void buscarPorIdInexistenteRetorna404() {
        when(perfilRepository.findById(9L)).thenReturn(Optional.empty());

        assertStatus(() -> service.buscarPorId(9L), HttpStatus.NOT_FOUND, "Perfil não encontrado");
    }

    @Test
    void buscarPorUsuarioRetornaOPerfil() {
        when(perfilRepository.findByUsuarioId(10L)).thenReturn(Optional.of(perfil(1L, "Ana", usuario(10L))));

        assertThat(service.buscarPorUsuario(10L).getNomeExibicao()).isEqualTo("Ana");
    }

    @Test
    void buscarPorUsuarioSemPerfilRetorna404() {
        when(perfilRepository.findByUsuarioId(10L)).thenReturn(Optional.empty());

        assertStatus(() -> service.buscarPorUsuario(10L), HttpStatus.NOT_FOUND, "Perfil não encontrado");
    }

    @Test
    void buscarPorEmailRetornaOPerfil() {
        when(perfilRepository.findByUsuarioEmail("ana@x.com")).thenReturn(Optional.of(perfil(1L, "Ana", usuario(10L))));

        assertThat(service.buscarPorEmail("ana@x.com").getId()).isEqualTo(1L);
    }

    @Test
    void buscarPorEmailSemPerfilRetorna404() {
        when(perfilRepository.findByUsuarioEmail("x@x.com")).thenReturn(Optional.empty());

        assertStatus(() -> service.buscarPorEmail("x@x.com"), HttpStatus.NOT_FOUND, "Perfil não encontrado");
    }

    // ---------- criação ----------

    @Test
    void salvarCriaPerfilLigadoAoUsuario() {
        UsuarioModel usuario = usuario(10L);
        when(usuarioRepository.findById(10L)).thenReturn(Optional.of(usuario));
        when(perfilRepository.findByUsuarioId(10L)).thenReturn(Optional.empty());
        when(perfilRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.salvar(10L, request("Ana", "Leitora", "a.png"));

        ArgumentCaptor<PerfilModel> captor = ArgumentCaptor.forClass(PerfilModel.class);
        verify(perfilRepository).save(captor.capture());
        assertThat(captor.getValue().getUsuario()).isSameAs(usuario);
        assertThat(captor.getValue().getNomeExibicao()).isEqualTo("Ana");
        assertThat(captor.getValue().getBio()).isEqualTo("Leitora");
        assertThat(captor.getValue().getAvatar()).isEqualTo("a.png");
    }

    @Test
    void salvarParaUsuarioInexistenteRetorna404() {
        when(usuarioRepository.findById(10L)).thenReturn(Optional.empty());

        assertStatus(() -> service.salvar(10L, request("Ana", null, null)),
                HttpStatus.NOT_FOUND, "Usuário não encontrado");
    }

    @Test
    void salvarSegundoPerfilParaOMesmoUsuarioRetorna409() {
        UsuarioModel usuario = usuario(10L);
        when(usuarioRepository.findById(10L)).thenReturn(Optional.of(usuario));
        when(perfilRepository.findByUsuarioId(10L)).thenReturn(Optional.of(perfil(1L, "Ana", usuario)));

        assertStatus(() -> service.salvar(10L, request("Ana", null, null)),
                HttpStatus.CONFLICT, "Este usuário já possui um perfil");
        verify(perfilRepository, never()).save(any());
    }

    // ---------- validação (preencherDados) ----------

    @Test
    void nomeDeExibicaoNuloRetorna400() {
        assertValidacao(request(null, null, null), "O nome de exibição é obrigatório");
    }

    @Test
    void nomeDeExibicaoEmBrancoRetorna400() {
        assertValidacao(request("   ", null, null), "O nome de exibição é obrigatório");
    }

    @Test
    void bioCom501CaracteresRetorna400() {
        assertValidacao(request("Ana", "x".repeat(501), null), "A bio deve ter até 500 caracteres");
    }

    @Test
    void bioCom500CaracteresEhAceita() {
        PerfilModel existente = perfil(1L, "Ana", usuario(10L));
        when(perfilRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(perfilRepository.save(existente)).thenReturn(existente);

        service.atualizar(1L, request("Ana", "x".repeat(500), null));

        assertThat(existente.getBio()).hasSize(500);
    }

    @Test
    void avatarCom2049CaracteresRetorna400() {
        assertValidacao(request("Ana", null, "x".repeat(2049)), "A URL do avatar é muito longa");
    }

    @Test
    void avatarCom2048CaracteresEhAceito() {
        PerfilModel existente = perfil(1L, "Ana", usuario(10L));
        when(perfilRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(perfilRepository.save(existente)).thenReturn(existente);

        service.atualizar(1L, request("Ana", null, "x".repeat(2048)));

        assertThat(existente.getAvatar()).hasSize(2048);
    }

    // ---------- atualização ----------

    @Test
    void atualizarSobrescreveOsDadosDoPerfil() {
        PerfilModel existente = perfil(1L, "Antigo", usuario(10L));
        existente.setBio("bio antiga");
        when(perfilRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(perfilRepository.save(existente)).thenReturn(existente);

        service.atualizar(1L, request("Novo", null, null));

        assertThat(existente.getNomeExibicao()).isEqualTo("Novo");
        assertThat(existente.getBio()).isNull();
    }

    @Test
    void salvarOuAtualizarComPerfilExistenteAtualiza() {
        PerfilModel existente = perfil(1L, "Antigo", usuario(10L));
        when(perfilRepository.findByUsuarioId(10L)).thenReturn(Optional.of(existente));
        when(perfilRepository.save(existente)).thenReturn(existente);

        PerfilResponseDTO resposta = service.salvarOuAtualizarPorUsuario(10L, request("Novo", null, null));

        assertThat(resposta.getId()).isEqualTo(1L);
        assertThat(resposta.getNomeExibicao()).isEqualTo("Novo");
        verify(usuarioRepository, never()).findById(any());
    }

    @Test
    void salvarOuAtualizarSemPerfilCria() {
        UsuarioModel usuario = usuario(10L);
        when(perfilRepository.findByUsuarioId(10L)).thenReturn(Optional.empty());
        when(usuarioRepository.findById(10L)).thenReturn(Optional.of(usuario));
        when(perfilRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        PerfilResponseDTO resposta = service.salvarOuAtualizarPorUsuario(10L, request("Ana", null, null));

        assertThat(resposta.getUsuarioId()).isEqualTo(10L);
        assertThat(resposta.getNomeExibicao()).isEqualTo("Ana");
    }

    // ---------- exclusão ----------

    @Test
    void excluirRemoveOPerfil() {
        PerfilModel existente = perfil(1L, "Ana", usuario(10L));
        when(perfilRepository.findById(1L)).thenReturn(Optional.of(existente));

        service.excluir(1L);

        verify(perfilRepository).delete(existente);
    }

    @Test
    void excluirPorUsuarioRemoveOPerfilDoUsuario() {
        PerfilModel existente = perfil(1L, "Ana", usuario(10L));
        when(perfilRepository.findByUsuarioId(10L)).thenReturn(Optional.of(existente));

        service.excluirPorUsuario(10L);

        verify(perfilRepository).delete(existente);
    }

    @Test
    void excluirPorUsuarioSemPerfilRetorna404() {
        when(perfilRepository.findByUsuarioId(10L)).thenReturn(Optional.empty());

        assertStatus(() -> service.excluirPorUsuario(10L), HttpStatus.NOT_FOUND, "Perfil não encontrado");
        verify(perfilRepository, never()).delete(any());
    }

    // ---------- auxiliares ----------

    private void assertValidacao(PerfilRequestDTO dto, String mensagem) {
        PerfilModel existente = perfil(1L, "Ana", usuario(10L));
        when(perfilRepository.findById(1L)).thenReturn(Optional.of(existente));

        assertStatus(() -> service.atualizar(1L, dto), HttpStatus.BAD_REQUEST, mensagem);
        verify(perfilRepository, never()).save(any());
        assertThat(existente.getNomeExibicao()).isEqualTo("Ana");
    }

    private static UsuarioModel usuario(Long id) {
        UsuarioModel usuario = new UsuarioModel();
        usuario.setId(id);
        usuario.setEmail("u" + id + "@x.com");
        return usuario;
    }

    private static PerfilModel perfil(Long id, String nome, UsuarioModel usuario) {
        PerfilModel perfil = new PerfilModel();
        perfil.setId(id);
        perfil.setNomeExibicao(nome);
        perfil.setUsuario(usuario);
        return perfil;
    }

    private static PerfilRequestDTO request(String nome, String bio, String avatar) {
        PerfilRequestDTO dto = new PerfilRequestDTO();
        dto.setNomeExibicao(nome);
        dto.setBio(bio);
        dto.setAvatar(avatar);
        return dto;
    }
}
