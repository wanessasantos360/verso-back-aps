package com.example.demo.service;

import com.example.demo.dto.TagRequestDTO;
import com.example.demo.dto.TagResponseDTO;
import com.example.demo.model.TagModel;
import com.example.demo.repository.TagRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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
class TagServiceTest {

    @Mock
    private TagRepository tagRepository;

    @InjectMocks
    private TagService service;

    @Test
    void listarConverteTodasAsTags() {
        when(tagRepository.findAll()).thenReturn(List.of(new TagModel(1L, "fantasia"), new TagModel(2L, "terror")));

        assertThat(service.listar()).extracting(TagResponseDTO::getNome).containsExactly("fantasia", "terror");
    }

    @Test
    void buscarPorIdRetornaATag() {
        when(tagRepository.findById(1L)).thenReturn(Optional.of(new TagModel(1L, "fantasia")));

        assertThat(service.buscarPorId(1L).getNome()).isEqualTo("fantasia");
    }

    @Test
    void buscarPorIdInexistenteRetorna404() {
        when(tagRepository.findById(9L)).thenReturn(Optional.empty());

        assertStatus(() -> service.buscarPorId(9L), HttpStatus.NOT_FOUND, "Tag não encontrada");
    }

    @Test
    void salvarCriaTagNova() {
        when(tagRepository.save(any())).thenAnswer(inv -> {
            TagModel tag = inv.getArgument(0);
            assertThat(tag.getId()).as("id no momento do save").isNull();
            tag.setId(5L);
            return tag;
        });

        TagResponseDTO salva = service.salvar(new TagRequestDTO("poesia"));

        verify(tagRepository).save(any());
        assertThat(salva.getId()).isEqualTo(5L);
        assertThat(salva.getNome()).isEqualTo("poesia");
    }

    @Test
    void atualizarRenomeiaATag() {
        TagModel existente = new TagModel(1L, "fantasia");
        when(tagRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(tagRepository.save(existente)).thenReturn(existente);

        assertThat(service.atualizar(1L, new TagRequestDTO("alta fantasia")).getNome()).isEqualTo("alta fantasia");
    }

    @Test
    void atualizarTagInexistenteRetorna404() {
        when(tagRepository.findById(9L)).thenReturn(Optional.empty());

        assertStatus(() -> service.atualizar(9L, new TagRequestDTO("x")), HttpStatus.NOT_FOUND, "Tag não encontrada");
        verify(tagRepository, never()).save(any());
    }

    @Test
    void excluirRemoveATagExistente() {
        when(tagRepository.existsById(1L)).thenReturn(true);

        service.excluir(1L);

        verify(tagRepository).deleteById(1L);
    }

    @Test
    void excluirTagInexistenteRetorna404() {
        when(tagRepository.existsById(9L)).thenReturn(false);

        assertStatus(() -> service.excluir(9L), HttpStatus.NOT_FOUND, "Tag não encontrada");
        verify(tagRepository, never()).deleteById(any());
    }
}
