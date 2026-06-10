package com.contaspagar.domain.model;

import com.contaspagar.domain.enums.SituacaoConta;
import com.contaspagar.domain.exception.DomainException;
import com.contaspagar.domain.exception.TransicaoInvalidaException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

class ContaTest {

    private Conta novaConta() {
        return new Conta(
            UUID.randomUUID(),
            Valor.de(new BigDecimal("500.00")),
            "Fornecedor X",
            LocalDate.now().plusDays(10)
        );
    }

    @Test
    void deveNascerComSituacaoPendente() {
        assertThat(novaConta().getSituacao()).isEqualTo(SituacaoConta.PENDENTE);
    }

    @Test
    void deveGerarIdNaConstrucao() {
        assertThat(novaConta().getId()).isNotNull();
    }

    @Test
    void devePagarContaPendente() {
        Conta conta = novaConta();
        conta.pagar(LocalDate.now());
        assertThat(conta.getSituacao()).isEqualTo(SituacaoConta.PAGO);
        assertThat(conta.getDataPagamento()).isEqualTo(LocalDate.now());
    }

    @Test
    void deveCancelarContaPendente() {
        Conta conta = novaConta();
        conta.cancelar();
        assertThat(conta.getSituacao()).isEqualTo(SituacaoConta.CANCELADO);
    }

    @Test
    void naoDevePagarContaJaPaga() {
        Conta conta = novaConta();
        conta.pagar(LocalDate.now());
        assertThatThrownBy(() -> conta.pagar(LocalDate.now()))
            .isInstanceOf(TransicaoInvalidaException.class);
    }

    @Test
    void naoDevePagarContaCancelada() {
        Conta conta = novaConta();
        conta.cancelar();
        assertThatThrownBy(() -> conta.pagar(LocalDate.now()))
            .isInstanceOf(TransicaoInvalidaException.class);
    }

    @Test
    void naoDeveCancelarContaJaPaga() {
        Conta conta = novaConta();
        conta.pagar(LocalDate.now());
        assertThatThrownBy(conta::cancelar)
            .isInstanceOf(TransicaoInvalidaException.class);
    }

    @Test
    void deveRejeitarDescricaoEmBranco() {
        assertThatThrownBy(() -> new Conta(UUID.randomUUID(), Valor.de(BigDecimal.TEN),
            "  ", LocalDate.now()))
            .isInstanceOf(DomainException.class);
    }

    @Test
    void naoDeveAtualizarContaNaoPendente() {
        Conta conta = novaConta();
        conta.pagar(LocalDate.now());
        assertThatThrownBy(() -> conta.atualizar(UUID.randomUUID(),
            Valor.de(BigDecimal.TEN), "desc", LocalDate.now()))
            .isInstanceOf(DomainException.class);
    }
}
