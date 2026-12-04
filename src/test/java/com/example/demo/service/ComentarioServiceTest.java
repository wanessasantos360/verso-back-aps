package com.example.demo.service;

import com.example.demo.model.ComentarioModel;
import com.example.demo.model.LivroModel;
import com.example.demo.repository.ComentarioRepository;
import com.example.demo.repository.LivroRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static com.example.demo.support.StatusAssertions.assertStatus;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ComentarioServiceTest {

    private static final LocalDateTime ONTEM = LocalDateTime.of(2026, 12, 3, 10, 0);
    private static final LocalDateTime HOJE = LocalDateTime.of(2026, 12, 4, 10, 0);

    @Mock
    private ComentarioRepository comentarioRepository;

    @Mock
    private LivroRepository livroRepository;

    @InjectMocks
    private ComentarioService service;

    @Test
    void listarDevolveTodosOsComentarios() {
        List<ComentarioModel> todos = List.of(comentario(1L, "a", null, livroRef(1L)));
        when(comentarioRepository.findAll()).thenReturn(todos);

        assertThat(service.listar()).isSameAs(todos);
    }

    @Test
    void listarPorLivroDevolveOsComentariosDoLivro() {
        LivroModel livro = livroRef(1L);
        List<ComentarioModel> doLivro = List.of(comentario(1L, "a", null, livro));
        when(livroRepository.findById(1L)).thenReturn(Optional.of(livro));
        when(comentarioRepository.findByLivroId(1L)).thenReturn(doLivro);

        assertThat(service.listarPorLivro(1L)).isSameAs(doLivro);
    }

    @Test
    void listarPorLivroInexistenteRetorna404() {
        when(livroRepository.findById(9L)).thenReturn(Optional.empty());

        assertStatus(() -> service.listarPorLivro(9L), HttpStatus.NOT_FOUND, "Livro não encontrado");
        verify(comentarioRepository, never()).findByLivroId(any());
    }

    @Test
    void buscarPorIdInexistenteRetorna404() {
        when(comentarioRepository.findById(9L)).thenReturn(Optional.empty());

        assertStatus(() -> service.buscarPorId(9L), HttpStatus.NOT_FOUND, "Comentário não encontrado");
    }

    @Test
    void salvarTrocaAReferenciaPeloLivroPersistido() {
        LivroModel persistido = livroRef(1L);
        persistido.setTitulo("Duna");
        ComentarioModel novo = comentario(null, "Ótimo", 9, livroRef(1L));
        when(livroRepository.findById(1L)).thenReturn(Optional.of(persistido));
        when(comentarioRepository.save(novo)).thenReturn(novo);

        ComentarioModel salvo = service.salvar(novo);

        assertThat(salvo.getLivro()).isSameAs(persistido);
    }

    @Test
    void salvarSemLivroRetorna400() {
        ComentarioModel semLivro = comentario(null, "Ótimo", 9, null);

        assertStatus(() -> service.salvar(semLivro), HttpStatus.BAD_REQUEST, "Livro do comentário é obrigatório");
        verify(comentarioRepository, never()).save(any());
    }

    @Test
    void salvarComLivroSemIdRetorna400() {
        ComentarioModel livroSemId = comentario(null, "Ótimo", 9, new LivroModel());

        assertStatus(() -> service.salvar(livroSemId), HttpStatus.BAD_REQUEST, "Livro do comentário é obrigatório");
    }

    @Test
    void salvarComLivroInexistenteRetorna404() {
        when(livroRepository.findById(9L)).thenReturn(Optional.empty());

        assertStatus(() -> service.salvar(comentario(null, "Ótimo", 9, livroRef(9L))),
                HttpStatus.NOT_FOUND, "Livro não encontrado");
        verify(comentarioRepository, never()).save(any());
    }

    @Test
    void atualizarCopiaTextoNotaDataELivro() {
        ComentarioModel existente = comentario(1L, "Antigo", 5, livroRef(1L));
        existente.setAutor("Ana");
        existente.setDataComentario(ONTEM);
        LivroModel outroLivro = livroRef(2L);
        ComentarioModel alteracao = comentario(null, "Novo", 8, livroRef(2L));
        alteracao.setDataComentario(HOJE);
        when(comentarioRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(livroRepository.findById(2L)).thenReturn(Optional.of(outroLivro));
        when(comentarioRepository.save(existente)).thenReturn(existente);

        service.atualizar(1L, alteracao);

        assertThat(existente.getTexto()).isEqualTo("Novo");
        assertThat(existente.getNota()).isEqualTo(8);
        assertThat(existente.getDataComentario()).isEqualTo(HOJE);
        assertThat(existente.getLivro()).isSameAs(outroLivro);
    }

    @Test
    void atualizarSemAutorMantemOAutorAnterior() {
        ComentarioModel existente = comentario(1L, "Antigo", 5, livroRef(1L));
        existente.setAutor("Ana");
        when(comentarioRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(livroRepository.findById(1L)).thenReturn(Optional.of(livroRef(1L)));
        when(comentarioRepository.save(existente)).thenReturn(existente);

        service.atualizar(1L, comentario(null, "Novo", 8, livroRef(1L)));

        assertThat(existente.getAutor()).isEqualTo("Ana");
    }

    @Test
    void atualizarComAutorSubstituiOAutor() {
        ComentarioModel existente = comentario(1L, "Antigo", 5, livroRef(1L));
        existente.setAutor("Ana");
        ComentarioModel alteracao = comentario(null, "Novo", 8, livroRef(1L));
        alteracao.setAutor("Bia");
        when(comentarioRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(livroRepository.findById(1L)).thenReturn(Optional.of(livroRef(1L)));
        when(comentarioRepository.save(existente)).thenReturn(existente);

        service.atualizar(1L, alteracao);

        assertThat(existente.getAutor()).isEqualTo("Bia");
    }

    @Test
    void atualizarComentarioInexistenteRetorna404() {
        when(comentarioRepository.findById(9L)).thenReturn(Optional.empty());

        assertStatus(() -> service.atualizar(9L, comentario(null, "x", 1, livroRef(1L))),
                HttpStatus.NOT_FOUND, "Comentário não encontrado");
        verify(comentarioRepository, never()).save(any());
    }

    @Test
    void excluirRemoveOComentarioEncontrado() {
        ComentarioModel existente = comentario(1L, "a", null, livroRef(1L));
        when(comentarioRepository.findById(1L)).thenReturn(Optional.of(existente));

        service.excluir(1L);

        verify(comentarioRepository).delete(existente);
    }

    @Test
    void excluirComentarioInexistenteRetorna404() {
        when(comentarioRepository.findById(9L)).thenReturn(Optional.empty());

        assertStatus(() -> service.excluir(9L), HttpStatus.NOT_FOUND, "Comentário não encontrado");
        verify(comentarioRepository, never()).delete(any());
    }

    private static LivroModel livroRef(Long id) {
        LivroModel livro = new LivroModel();
        livro.setId(id);
        return livro;
    }

    private static ComentarioModel comentario(Long id, String texto, Integer nota, LivroModel livro) {
        ComentarioModel comentario = new ComentarioModel();
        comentario.setId(id);
        comentario.setTexto(texto);
        comentario.setNota(nota);
        comentario.setLivro(livro);
        return comentario;
    }
}
