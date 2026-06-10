package com.contaspagar.adapters.in.web.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CriarContaRequest(
        @NotNull(message = "fornecedorId é obrigatório")
        UUID fornecedorId,

        @NotNull(message = "valor é obrigatório")
        @DecimalMin(value = "0.0", inclusive = false, message = "valor deve ser positivo")
        BigDecimal valor,

        @NotBlank(message = "descrição é obrigatória")
        String descricao,

        @NotNull(message = "dataVencimento é obrigatória")
        LocalDate dataVencimento
) {}
