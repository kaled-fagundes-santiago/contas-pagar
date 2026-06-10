package com.contaspagar.domain.enums;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SituacaoContaTest {

    @Test
    void pendentePodeTransicionarParaPago() {
        assertThat(SituacaoConta.PENDENTE.podeTransicionarPara(SituacaoConta.PAGO)).isTrue();
    }

    @Test
    void pendentePodeTransicionarParaCancelado() {
        assertThat(SituacaoConta.PENDENTE.podeTransicionarPara(SituacaoConta.CANCELADO)).isTrue();
    }

    @Test
    void pagoNaoPodeTransicionarParaNenhumEstado() {
        assertThat(SituacaoConta.PAGO.podeTransicionarPara(SituacaoConta.PENDENTE)).isFalse();
        assertThat(SituacaoConta.PAGO.podeTransicionarPara(SituacaoConta.CANCELADO)).isFalse();
    }

    @Test
    void canceladoNaoPodeTransicionarParaNenhumEstado() {
        assertThat(SituacaoConta.CANCELADO.podeTransicionarPara(SituacaoConta.PENDENTE)).isFalse();
        assertThat(SituacaoConta.CANCELADO.podeTransicionarPara(SituacaoConta.PAGO)).isFalse();
    }
}
