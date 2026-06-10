package com.contaspagar.application.port.out;

import com.contaspagar.domain.model.Fornecedor;

import java.util.Optional;
import java.util.UUID;

public interface FornecedorRepositoryPort {

    void salvar(Fornecedor fornecedor);

    Optional<Fornecedor> buscarPorId(UUID id);

    boolean existePorId(UUID id);
}
