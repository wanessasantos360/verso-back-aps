package com.example.demo.service;

import com.example.demo.dto.LivroRequestDTO;
import com.example.demo.dto.LivroResponseDTO;
import com.example.demo.model.LivroModel;
import com.example.demo.repository.LivroRepository;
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
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LivroServiceTest {

    @Mock
    private LivroRepository livroRepository;

    @InjectMocks
    private LivroService service;

    @Test
    void listarConverteTodosOsLivrosParaDto() {
        when(livroRepository.findAll()).thenReturn(List.of(livro(1L, "Duna"), livro(2L, "Neuromancer")));

        List<LivroResponseDTO> livros = service.listar();

        assertThat(livros).extracting(LivroResponseDTO::getId, LivroResponseDTO::getTitle)
                .containsExactly(
                        tuple("1", "Duna"),
                        tuple("2", "Neuromancer"));
    }

    @Test
    void buscarPorIdRetornaOLivro() {
        when(livroRepository.findById(1L)).thenReturn(Optional.of(livro(1L, "Duna")));

        assertThat(service.buscarPorId(1L).getTitle()).isEqualTo("Duna");
    }

    @Test
    void buscarPorIdInexistenteRetorna404() {
        when(livroRepository.findById(9L)).thenReturn(Optional.empty());

        assertStatus(() -> service.buscarPorId(9L), HttpStatus.NOT_FOUND, "Livro não encontrado");
    }

    @Test
    void salvarCopiaOsCamposDoDtoParaONovoLivro() {
        when(livroRepository.save(any())).thenAnswer(inv -> {
            LivroModel recebido = inv.getArgument(0);
            assertThat(recebido.getId()).as("id no momento do save").isNull();
            return comId(recebido, 7L);
        });

        LivroResponseDTO salvo = service.salvar(request("Duna", "Frank Herbert", "capa.jpg", "Arrakis"));

        ArgumentCaptor<LivroModel> captor = ArgumentCaptor.forClass(LivroModel.class);
        verify(livroRepository).save(captor.capture());
        LivroModel enviado = captor.getValue();
        assertThat(enviado.getTitulo()).isEqualTo("Duna");
        assertThat(enviado.getAutor()).isEqualTo("Frank Herbert");
        assertThat(enviado.getCapa()).isEqualTo("capa.jpg");
        assertThat(enviado.getDescricao()).isEqualTo("Arrakis");
        assertThat(salvo.getId()).isEqualTo("7");
    }

    @Test
    void atualizarSobrescreveOsCamposDoLivroExistente() {
        LivroModel existente = livro(1L, "Titulo antigo");
        when(livroRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(livroRepository.save(existente)).thenReturn(existente);

        LivroResponseDTO atualizado = service.atualizar(1L, request("Novo", "Autor", "nova.jpg", null));

        assertThat(atualizado.getTitle()).isEqualTo("Novo");
        assertThat(existente.getDescricao()).isNull();
        assertThat(existente.getCapa()).isEqualTo("nova.jpg");
    }

    @Test
    void atualizarLivroInexistenteRetorna404ENaoSalva() {
        when(livroRepository.findById(9L)).thenReturn(Optional.empty());

        assertStatus(() -> service.atualizar(9L, request("x", "y", "z", null)),
                HttpStatus.NOT_FOUND, "Livro não encontrado");
        verify(livroRepository, never()).save(any());
    }

    @Test
    void excluirRemoveOLivroEncontrado() {
        LivroModel existente = livro(1L, "Duna");
        when(livroRepository.findById(1L)).thenReturn(Optional.of(existente));

        service.excluir(1L);

        verify(livroRepository).delete(existente);
    }

    @Test
    void excluirLivroInexistenteRetorna404() {
        when(livroRepository.findById(9L)).thenReturn(Optional.empty());

        assertStatus(() -> service.excluir(9L), HttpStatus.NOT_FOUND, "Livro não encontrado");
        verify(livroRepository, never()).delete(any());
    }

    private static LivroModel livro(Long id, String titulo) {
        LivroModel livro = new LivroModel();
        livro.setId(id);
        livro.setTitulo(titulo);
        livro.setAutor("Autor");
        livro.setCapa("capa.jpg");
        return livro;
    }

    private static LivroModel comId(LivroModel livro, Long id) {
        livro.setId(id);
        return livro;
    }

    private static LivroRequestDTO request(String titulo, String autor, String capa, String descricao) {
        LivroRequestDTO dto = new LivroRequestDTO();
        dto.setTitle(titulo);
        dto.setAuthor(autor);
        dto.setCover(capa);
        dto.setDescription(descricao);
        return dto;
    }
}
