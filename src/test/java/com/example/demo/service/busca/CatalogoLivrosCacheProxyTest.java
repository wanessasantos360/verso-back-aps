package com.example.demo.service.busca;

import com.example.demo.dto.LivroBuscaResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CatalogoLivrosCacheProxyTest {

    private static final Duration VALIDADE = Duration.ofMinutes(10);
    private static final EstrategiaBusca TITULO = new BuscaPorTitulo();
    private static final List<LivroBuscaResponseDTO> DUNA = List.of(livro("Duna"));

    @Mock
    private CatalogoLivros catalogoReal;

    private RelogioAjustavel relogio;
    private CatalogoLivrosCacheProxy proxy;

    @BeforeEach
    void setUp() {
        relogio = new RelogioAjustavel(Instant.parse("2026-12-04T12:00:00Z"));
        proxy = new CatalogoLivrosCacheProxy(catalogoReal, VALIDADE, relogio);
    }

    @Test
    void repeteAChamadaQuandoOCacheExpira() {
        when(catalogoReal.buscar(any(), anyString())).thenReturn(DUNA);

        proxy.buscar(TITULO, "Duna");
        relogio.avancar(VALIDADE);
        proxy.buscar(TITULO, "Duna");

        verify(catalogoReal, times(2)).buscar(TITULO, "Duna");
    }

    @Test
    void usaOCacheAteUmInstanteAntesDeExpirar() {
        when(catalogoReal.buscar(any(), anyString())).thenReturn(DUNA);

        proxy.buscar(TITULO, "Duna");
        relogio.avancar(VALIDADE.minusNanos(1));
        proxy.buscar(TITULO, "Duna");

        verify(catalogoReal, times(1)).buscar(TITULO, "Duna");
    }

    @Test
    void depoisDeExpirarGuardaOResultadoNovo() {
        List<LivroBuscaResponseDTO> edicaoNova = List.of(livro("Duna (edição nova)"));
        when(catalogoReal.buscar(any(), anyString())).thenReturn(DUNA).thenReturn(edicaoNova);

        proxy.buscar(TITULO, "Duna");
        relogio.avancar(VALIDADE);
        proxy.buscar(TITULO, "Duna");
        List<LivroBuscaResponseDTO> terceira = proxy.buscar(TITULO, "Duna");

        assertThat(terceira).isSameAs(edicaoNova);
        verify(catalogoReal, times(2)).buscar(TITULO, "Duna");
    }

    @Test
    void repassaOTermoEAEstrategiaSemAlterar() {
        EstrategiaBusca tag = new BuscaPorTag();
        when(catalogoReal.buscar(tag, "Fantasia")).thenReturn(DUNA);

        assertThat(proxy.buscar(tag, "Fantasia")).isSameAs(DUNA);
    }

    private static LivroBuscaResponseDTO livro(String titulo) {
        return new LivroBuscaResponseDTO("k", titulo, null, null, null, List.of(), List.of(), null);
    }

    private static final class RelogioAjustavel extends Clock {

        private Instant agora;

        private RelogioAjustavel(Instant inicio) {
            this.agora = inicio;
        }

        void avancar(Duration duracao) {
            agora = agora.plus(duracao);
        }

        @Override
        public Instant instant() {
            return agora;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }
    }
}
