package com.contaspagar.adapters.in.web.dto;

import java.util.List;

public record PaginaResponse<T>(
        List<T> itens,
        long totalItens,
        int totalPaginas,
        int paginaAtual
) {}
