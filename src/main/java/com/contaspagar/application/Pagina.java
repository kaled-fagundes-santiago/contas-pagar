package com.contaspagar.application;

import java.util.List;

public record Pagina<T>(List<T> itens, long totalItens, int totalPaginas, int paginaAtual) {}
