package com.example.demo.service;

import com.example.demo.dto.LoginDTO;
import com.example.demo.dto.RecuperarSenhaDTO;
import com.example.demo.dto.UsuarioResponseDTO;
import com.example.demo.model.UsuarioModel;
import com.example.demo.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static com.example.demo.support.StatusAssertions.assertStatus;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioService service;

    @Test
    void listarNaoExpoeASenha() {
        when(usuarioRepository.findAll()).thenReturn(List.of(usuario(1L, "ana@x.com", "hash")));

        assertThat(service.listar()).singleElement().satisfies(dto -> {
            assertThat(dto.getEmail()).isEqualTo("ana@x.com");
            assertThat(UsuarioResponseDTO.class.getDeclaredFields())
                    .noneMatch(campo -> campo.getName().equals("senha"));
        });
    }

    @Test
    void buscarPorIdInexistenteRetorna404() {
        when(usuarioRepository.findById(9L)).thenReturn(Optional.empty());

        assertStatus(() -> service.buscarPorId(9L), HttpStatus.NOT_FOUND, "Usuário não encontrado");
    }

    // ---------- cadastro ----------

    @Test
    void salvarGuardaASenhaCriptografadaEIgnoraOIdEnviado() {
        UsuarioModel novo = usuario(99L, "ana@x.com", "123456");
        when(usuarioRepository.existsByEmail("ana@x.com")).thenReturn(false);
        when(passwordEncoder.encode("123456")).thenReturn("hash");
        when(usuarioRepository.save(novo)).thenReturn(novo);

        service.salvar(novo);

        assertThat(novo.getId()).isNull();
        assertThat(novo.getSenha()).isEqualTo("hash");
    }

    @Test
    void salvarComEmailJaCadastradoRetorna400() {
        when(usuarioRepository.existsByEmail("ana@x.com")).thenReturn(true);

        assertStatus(() -> service.salvar(usuario(null, "ana@x.com", "123456")),
                HttpStatus.BAD_REQUEST, "E-mail já cadastrado");
        verify(usuarioRepository, never()).save(any());
    }

    // ---------- atualização ----------

    @Test
    void atualizarComSenhaNovaCriptografaASenha() {
        UsuarioModel existente = usuario(1L, "ana@x.com", "hash-antigo");
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(passwordEncoder.encode("nova")).thenReturn("hash-novo");
        when(usuarioRepository.save(existente)).thenReturn(existente);

        service.atualizar(1L, usuario(null, "ana2@x.com", "nova"));

        assertThat(existente.getEmail()).isEqualTo("ana2@x.com");
        assertThat(existente.getSenha()).isEqualTo("hash-novo");
    }

    @Test
    void atualizarSemSenhaMantemASenhaAtual() {
        UsuarioModel existente = usuario(1L, "ana@x.com", "hash-antigo");
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(usuarioRepository.save(existente)).thenReturn(existente);

        service.atualizar(1L, usuario(null, "ana@x.com", null));

        assertThat(existente.getSenha()).isEqualTo("hash-antigo");
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void atualizarComSenhaEmBrancoMantemASenhaAtual() {
        UsuarioModel existente = usuario(1L, "ana@x.com", "hash-antigo");
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(usuarioRepository.save(existente)).thenReturn(existente);

        service.atualizar(1L, usuario(null, "ana@x.com", "   "));

        assertThat(existente.getSenha()).isEqualTo("hash-antigo");
    }

    @Test
    void atualizarUsuarioInexistenteRetorna404() {
        when(usuarioRepository.findById(9L)).thenReturn(Optional.empty());

        assertStatus(() -> service.atualizar(9L, usuario(null, "x@x.com", null)),
                HttpStatus.NOT_FOUND, "Usuário não encontrado");
    }

    // ---------- exclusão ----------

    @Test
    void excluirRemoveOUsuario() {
        UsuarioModel existente = usuario(1L, "ana@x.com", "hash");
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(existente));

        service.excluir(1L);

        verify(usuarioRepository).delete(existente);
    }

    @Test
    void excluirUsuarioInexistenteRetorna404() {
        when(usuarioRepository.findById(9L)).thenReturn(Optional.empty());

        assertStatus(() -> service.excluir(9L), HttpStatus.NOT_FOUND, "Usuário não encontrado");
    }

    // ---------- login ----------

    @Test
    void loginComCredenciaisCorretasRetornaOUsuario() {
        when(usuarioRepository.findByEmail("ana@x.com")).thenReturn(Optional.of(usuario(1L, "ana@x.com", "hash")));
        when(passwordEncoder.matches("123456", "hash")).thenReturn(true);

        assertThat(service.login(new LoginDTO("ana@x.com", "123456")).getId()).isEqualTo(1L);
    }

    @Test
    void loginComEmailDesconhecidoRetorna401() {
        when(usuarioRepository.findByEmail("x@x.com")).thenReturn(Optional.empty());

        assertStatus(() -> service.login(new LoginDTO("x@x.com", "123456")),
                HttpStatus.UNAUTHORIZED, "E-mail ou senha inválidos");
    }

    @Test
    void loginComSenhaErradaRetornaAMesmaMensagemDeEmailDesconhecido() {
        when(usuarioRepository.findByEmail("ana@x.com")).thenReturn(Optional.of(usuario(1L, "ana@x.com", "hash")));
        when(passwordEncoder.matches("errada", "hash")).thenReturn(false);

        assertStatus(() -> service.login(new LoginDTO("ana@x.com", "errada")),
                HttpStatus.UNAUTHORIZED, "E-mail ou senha inválidos");
    }

    // ---------- recuperação de senha ----------

    /** Registra o comportamento atual: basta o e-mail para trocar a senha, sem token de confirmação. */
    @Test
    void recuperarSenhaTrocaASenhaApenasComOEmail() {
        UsuarioModel existente = usuario(1L, "ana@x.com", "hash-antigo");
        when(usuarioRepository.findByEmail("ana@x.com")).thenReturn(Optional.of(existente));
        when(passwordEncoder.encode("nova")).thenReturn("hash-novo");

        service.recuperarSenha(new RecuperarSenhaDTO("ana@x.com", "nova"));

        assertThat(existente.getSenha()).isEqualTo("hash-novo");
        verify(usuarioRepository).save(existente);
    }

    @Test
    void recuperarSenhaDeEmailDesconhecidoRetorna404() {
        when(usuarioRepository.findByEmail("x@x.com")).thenReturn(Optional.empty());

        assertStatus(() -> service.recuperarSenha(new RecuperarSenhaDTO("x@x.com", "nova")),
                HttpStatus.NOT_FOUND, "E-mail não encontrado");
        verify(usuarioRepository, never()).save(any());
    }

    private static UsuarioModel usuario(Long id, String email, String senha) {
        UsuarioModel usuario = new UsuarioModel();
        usuario.setId(id);
        usuario.setEmail(email);
        usuario.setSenha(senha);
        return usuario;
    }
}
