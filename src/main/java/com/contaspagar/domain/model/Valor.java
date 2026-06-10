package com.contaspagar.domain.model;

import com.contaspagar.domain.exception.ValorInvalidoException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public record Valor(BigDecimal quantia) {

    public Valor {
        Objects.requireNonNull(quantia, "Valor não pode ser nulo");
        if (quantia.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValorInvalidoException("Valor deve ser positivo: " + quantia);
        }
        quantia = quantia.setScale(2, RoundingMode.HALF_EVEN);
    }

    public static Valor de(BigDecimal valor) {
        return new Valor(valor);
    }
}
