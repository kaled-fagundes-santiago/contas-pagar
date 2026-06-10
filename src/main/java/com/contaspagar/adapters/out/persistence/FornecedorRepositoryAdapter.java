package com.contaspagar.adapters.out.persistence;

import com.contaspagar.adapters.out.persistence.mapper.FornecedorMapper;
import com.contaspagar.application.port.out.FornecedorRepositoryPort;
import com.contaspagar.domain.model.Fornecedor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class FornecedorRepositoryAdapter implements FornecedorRepositoryPort {

    private final FornecedorJpaRepository repository;
    private final FornecedorMapper mapper;

    @Override
    public void salvar(Fornecedor fornecedor) {
        repository.save(mapper.toEntity(fornecedor));
    }

    @Override
    public Optional<Fornecedor> buscarPorId(UUID id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public boolean existePorId(UUID id) {
        return repository.existsById(id);
    }
}
