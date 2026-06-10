package com.contaspagar.domain.model;

import com.contaspagar.domain.exception.ValorInvalidoException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;

class ValorTest {

    @Test
    void deveCriarValorValido() {
        Valor valor = Valor.de(new BigDecimal("100.00"));
        assertThat(valor.quantia()).isEqualByComparingTo("100.00");
    }

    @Test
    void deveNormalizarEscalaParaDuasCasas() {
        Valor valor = Valor.de(new BigDecimal("100.1"));
        assertThat(valor.quantia().scale()).isEqualTo(2);
        assertThat(valor.quantia()).isEqualByComparingTo("100.10");
    }

    @Test
    void deveRejeitarValorNegativo() {
        assertThatThrownBy(() -> Valor.de(new BigDecimal("-0.01")))
            .isInstanceOf(ValorInvalidoException.class);
    }

    @Test
    void deveRejeitarValorNulo() {
        assertThatThrownBy(() -> Valor.de(null))
            .isInstanceOf(NullPointerException.class);
    }

    @Test
    void deveRejeitarValorZero() {
        assertThatThrownBy(() -> Valor.de(BigDecimal.ZERO))
            .isInstanceOf(ValorInvalidoException.class);
    }
}
