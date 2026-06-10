package com.contaspagar.application.port.in;

import java.util.UUID;

public interface BuscarFornecedorUseCase {
    FornecedorDetalhe buscar(UUID id);

    record FornecedorDetalhe(UUID id, String nome) {}
}
