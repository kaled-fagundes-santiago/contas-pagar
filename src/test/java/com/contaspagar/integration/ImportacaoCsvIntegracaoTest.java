package com.contaspagar.integration;

import com.contaspagar.adapters.in.messaging.ImportacaoKafkaConsumer;
import com.contaspagar.application.port.in.ConsultarStatusImportacaoUseCase;
import com.contaspagar.application.port.in.ConsultarStatusImportacaoUseCase.StatusImportacao;
import com.contaspagar.application.port.out.FornecedorRepositoryPort;
import com.contaspagar.application.port.out.ImportacaoRepositoryPort;
import com.contaspagar.domain.enums.SituacaoImportacao;
import com.contaspagar.domain.model.Fornecedor;
import com.contaspagar.domain.model.Importacao;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testa o fluxo completo de importação CSV diretamente no consumer
 * (sem infraestrutura Kafka — o listener é chamado como método normal).
 * Cobre o critério do escopo: "1-2 testes de integração nos fluxos críticos".
 */
@SpringBootTest
@ActiveProfiles("test")
class ImportacaoCsvIntegracaoTest {

    @Autowired ImportacaoKafkaConsumer consumer;
    @Autowired ConsultarStatusImportacaoUseCase consultarStatus;
    @Autowired FornecedorRepositoryPort fornecedorRepository;
    @Autowired ImportacaoRepositoryPort importacaoRepository;

    // Impede que KafkaEventPublisherAdapter tente conectar a um broker real
    @MockBean
    @SuppressWarnings("unused")
    KafkaTemplate<String, String> kafkaTemplate;

    @Test
    void deveProcessarCsvComLinhasValidasEInvalidasERegistrarErros() {
        Fornecedor fornecedor = new Fornecedor("Fornecedor Integração");
        fornecedorRepository.salvar(fornecedor);

        String csv = "fornecedor_id,valor,descricao,data_vencimento,data_pagamento\n"
            + fornecedor.getId() + ",100.00,Nota 001,2026-07-01,\n"
            + fornecedor.getId() + ",200.00,Nota 002,2026-07-15,2026-06-10\n"
            + "00000000-0000-0000-0000-ffffffffffff,50.00,Invalida,2026-07-01,\n";

        Importacao importacao = new Importacao("contas.csv", csv);
        importacaoRepository.salvar(importacao);

        consumer.processar(importacao.getProtocolo().toString());

        StatusImportacao status = consultarStatus.consultar(importacao.getProtocolo());
        assertThat(status.situacao()).isEqualTo(SituacaoImportacao.CONCLUIDO_COM_FALHAS);
        assertThat(status.contadorSucesso()).isEqualTo(2);
        assertThat(status.contadorFalha()).isEqualTo(1);
        assertThat(status.erros()).hasSize(1);
        assertThat(status.erros().get(0).numeroLinha()).isEqualTo(3);
        assertThat(status.erros().get(0).motivoErro()).contains("Fornecedor não encontrado");
    }

    @Test
    void deveFinalizarComConcluidoQuandoTodasLinhasSaoValidas() {
        Fornecedor fornecedor = new Fornecedor("Fornecedor B");
        fornecedorRepository.salvar(fornecedor);

        String csv = "fornecedor_id,valor,descricao,data_vencimento,data_pagamento\n"
            + fornecedor.getId() + ",500.00,Fatura Maio,2026-05-31,\n"
            + fornecedor.getId() + ",300.00,Fatura Junho,2026-06-30,\n";

        Importacao importacao = new Importacao("sucesso.csv", csv);
        importacaoRepository.salvar(importacao);

        consumer.processar(importacao.getProtocolo().toString());

        StatusImportacao status = consultarStatus.consultar(importacao.getProtocolo());
        assertThat(status.situacao()).isEqualTo(SituacaoImportacao.CONCLUIDO);
        assertThat(status.contadorSucesso()).isEqualTo(2);
        assertThat(status.contadorFalha()).isEqualTo(0);
        assertThat(status.erros()).isEmpty();
    }

    @Test
    void deveFinalizarComoFalhadoQuandoTodasLinhasSaoInvalidas() {
        String csv = "fornecedor_id,valor,descricao,data_vencimento,data_pagamento\n"
            + "00000000-0000-0000-0000-aaaaaaaaaaaa,100.00,Invalida,2026-07-01,\n";

        Importacao importacao = new Importacao("invalido.csv", csv);
        importacaoRepository.salvar(importacao);

        consumer.processar(importacao.getProtocolo().toString());

        StatusImportacao status = consultarStatus.consultar(importacao.getProtocolo());
        assertThat(status.situacao()).isEqualTo(SituacaoImportacao.FALHADO);
        assertThat(status.contadorFalha()).isEqualTo(1);
        assertThat(status.contadorSucesso()).isEqualTo(0);
    }
}
