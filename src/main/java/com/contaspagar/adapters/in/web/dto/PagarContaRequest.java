package com.contaspagar.adapters.in.web.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record PagarContaRequest(
        @NotNull(message = "dataPagamento é obrigatória")
        LocalDate dataPagamento
) {}
