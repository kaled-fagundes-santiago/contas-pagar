package com.contaspagar.application.usecase;

import com.contaspagar.application.exception.RecursoNaoEncontradoException;
import com.contaspagar.application.port.in.ConsultarStatusImportacaoUseCase.ErroLinha;
import com.contaspagar.application.port.in.ConsultarStatusImportacaoUseCase.StatusImportacao;
import com.contaspagar.application.port.out.ImportacaoRepositoryPort;
import com.contaspagar.domain.enums.SituacaoImportacao;
import com.contaspagar.domain.model.Importacao;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConsultarStatusImportacaoUseCaseImplTest {

    @Mock ImportacaoRepositoryPort importacaoRepository;
    @InjectMocks ConsultarStatusImportacaoUseCaseImpl useCase;

    @Test
    void deveRetornarStatusCorreto() {
        Importacao importacao = new Importacao("test.csv", "");
        importacao.iniciarProcessamento();
        importacao.registrarSucesso();
        importacao.registrarFalha();
        importacao.finalizar();

        List<ErroLinha> erros = List.of(new ErroLinha(2, "linha ruim", "Fornecedor não encontrado"));

        when(importacaoRepository.buscarPorProtocolo(importacao.getProtocolo()))
            .thenReturn(Optional.of(importacao));
        when(importacaoRepository.listarErrosPorImportacao(importacao.getId()))
            .thenReturn(erros);

        StatusImportacao status = useCase.consultar(importacao.getProtocolo());

        assertThat(status.situacao()).isEqualTo(SituacaoImportacao.CONCLUIDO_COM_FALHAS);
        assertThat(status.contadorSucesso()).isEqualTo(1);
        assertThat(status.contadorFalha()).isEqualTo(1);
        assertThat(status.erros()).hasSize(1);
        assertThat(status.erros().get(0).numeroLinha()).isEqualTo(2);
    }

    @Test
    void deveLancarExcecaoSeProtocoloNaoEncontrado() {
        UUID protocolo = UUID.randomUUID();
        when(importacaoRepository.buscarPorProtocolo(protocolo)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.consultar(protocolo))
            .isInstanceOf(RecursoNaoEncontradoException.class);
    }

    @Test
    void deveRetornarErrosVaziosQuandoConcluidoSemFalhas() {
        Importacao importacao = new Importacao("ok.csv", "");
        importacao.iniciarProcessamento();
        importacao.registrarSucesso();
        importacao.finalizar();

        when(importacaoRepository.buscarPorProtocolo(importacao.getProtocolo()))
            .thenReturn(Optional.of(importacao));
        when(importacaoRepository.listarErrosPorImportacao(importacao.getId()))
            .thenReturn(List.of());

        StatusImportacao status = useCase.consultar(importacao.getProtocolo());

        assertThat(status.situacao()).isEqualTo(SituacaoImportacao.CONCLUIDO);
        assertThat(status.erros()).isEmpty();
    }
}
