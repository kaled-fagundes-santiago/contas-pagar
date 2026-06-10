package com.contaspagar.adapters.in.web.dto;

import jakarta.validation.constraints.NotBlank;

public record CriarFornecedorRequest(
        @NotBlank(message = "nome é obrigatório")
        String nome
) {}
