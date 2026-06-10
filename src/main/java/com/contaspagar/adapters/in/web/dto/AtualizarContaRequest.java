package com.contaspagar.adapters.in.web.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record AtualizarContaRequest(
        @NotNull UUID fornecedorId,
        @NotNull @DecimalMin(value = "0.0", inclusive = false) BigDecimal valor,
        @NotBlank String descricao,
        @NotNull LocalDate dataVencimento
) {}
