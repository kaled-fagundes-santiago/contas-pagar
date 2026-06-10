package com.contaspagar.domain.model;

import com.contaspagar.domain.enums.SituacaoImportacao;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class ImportacaoTest {

    private Importacao novaImportacao() {
        return new Importacao("contas.csv", "fornecedor_id,valor\n");
    }

    @Test
    void deveNascerComEstadoRecebido() {
        assertThat(novaImportacao().getSituacao()).isEqualTo(SituacaoImportacao.RECEBIDO);
    }

    @Test
    void deveGerarIdEProtocoloDistintos() {
        Importacao i = novaImportacao();
        assertThat(i.getId()).isNotNull();
        assertThat(i.getProtocolo()).isNotNull();
        assertThat(i.getId()).isNotEqualTo(i.getProtocolo());
    }

    @Test
    void deveTransicionarParaProcessando() {
        Importacao i = novaImportacao();
        i.iniciarProcessamento();
        assertThat(i.getSituacao()).isEqualTo(SituacaoImportacao.PROCESSANDO);
    }

    @Test
    void deveFinalizarComConcluidoQuandoSemFalhas() {
        Importacao i = novaImportacao();
        i.iniciarProcessamento();
        i.registrarSucesso();
        i.registrarSucesso();
        i.finalizar();
        assertThat(i.getSituacao()).isEqualTo(SituacaoImportacao.CONCLUIDO);
        assertThat(i.getContadorSucesso()).isEqualTo(2);
        assertThat(i.getContadorFalha()).isEqualTo(0);
    }

    @Test
    void deveFinalizarComConcluidoComFalhasQuandoMisto() {
        Importacao i = novaImportacao();
        i.iniciarProcessamento();
        i.registrarSucesso();
        i.registrarFalha();
        i.finalizar();
        assertThat(i.getSituacao()).isEqualTo(SituacaoImportacao.CONCLUIDO_COM_FALHAS);
    }

    @Test
    void deveFinalizarComFalhadoQuandoTodasLinhasFalham() {
        Importacao i = novaImportacao();
        i.iniciarProcessamento();
        i.registrarFalha();
        i.registrarFalha();
        i.finalizar();
        assertThat(i.getSituacao()).isEqualTo(SituacaoImportacao.FALHADO);
    }

    @Test
    void deveFalharDiretamenteQuandoChamadoFalhar() {
        Importacao i = novaImportacao();
        i.iniciarProcessamento();
        i.falhar();
        assertThat(i.getSituacao()).isEqualTo(SituacaoImportacao.FALHADO);
    }
}
