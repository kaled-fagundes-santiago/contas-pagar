package com.contaspagar.adapters.out.persistence.mapper;

import com.contaspagar.adapters.out.persistence.FornecedorJpaEntity;
import com.contaspagar.domain.model.Fornecedor;
import org.springframework.stereotype.Component;

@Component
public class FornecedorMapper {

    public Fornecedor toDomain(FornecedorJpaEntity entity) {
        return Fornecedor.reconstituir(entity.getId(), entity.getNome());
    }

    public FornecedorJpaEntity toEntity(Fornecedor fornecedor) {
        FornecedorJpaEntity entity = new FornecedorJpaEntity();
        entity.setId(fornecedor.getId());
        entity.setNome(fornecedor.getNome());
        return entity;
    }
}
