package com.contaspagar.application.usecase;

import com.contaspagar.application.port.out.EventPublisherPort;
import com.contaspagar.application.port.out.ImportacaoRepositoryPort;
import com.contaspagar.domain.model.Importacao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ImportarCsvUseCaseImplTest {

    @Mock ImportacaoRepositoryPort importacaoRepository;
    @Mock EventPublisherPort eventPublisher;
    @InjectMocks ImportarCsvUseCaseImpl useCase;

    @BeforeEach
    void setup() {
        ReflectionTestUtils.setField(useCase, "topico", "contas-pagar.importacao.solicitada");
    }

    @Test
    void devePersistirImportacaoEPublicarEvento() {
        byte[] conteudo = "fornecedor_id,valor\n".getBytes(StandardCharsets.UTF_8);
        when(importacaoRepository.salvar(any())).thenAnswer(inv -> inv.getArgument(0));

        UUID protocolo = useCase.importar(
            new com.contaspagar.application.port.in.ImportarCsvUseCase.Command("contas.csv", conteudo));

        assertThat(protocolo).isNotNull();

        ArgumentCaptor<Importacao> captor = ArgumentCaptor.forClass(Importacao.class);
        verify(importacaoRepository).salvar(captor.capture());
        assertThat(captor.getValue().getNomeArquivo()).isEqualTo("contas.csv");

        verify(eventPublisher).publicar(
            eq("contas-pagar.importacao.solicitada"),
            eq(protocolo.toString()));
    }

    @Test
    void deveRetornarProtocoloUUID() {
        byte[] conteudo = "test".getBytes(StandardCharsets.UTF_8);
        when(importacaoRepository.salvar(any())).thenAnswer(inv -> inv.getArgument(0));

        UUID p1 = useCase.importar(
            new com.contaspagar.application.port.in.ImportarCsvUseCase.Command("a.csv", conteudo));
        UUID p2 = useCase.importar(
            new com.contaspagar.application.port.in.ImportarCsvUseCase.Command("b.csv", conteudo));

        assertThat(p1).isNotEqualTo(p2);
    }
}
