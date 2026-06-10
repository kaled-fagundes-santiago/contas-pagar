package com.contaspagar.adapters.out.persistence.mapper;

import com.contaspagar.adapters.out.persistence.ContaJpaEntity;
import com.contaspagar.domain.model.Conta;
import com.contaspagar.domain.model.Valor;
import org.springframework.stereotype.Component;

@Component
public class ContaMapper {

    public Conta toDomain(ContaJpaEntity entity) {
        return Conta.reconstituir(
            entity.getId(),
            entity.getFornecedorId(),
            Valor.de(entity.getValor()),
            entity.getDescricao(),
            entity.getDataVencimento(),
            entity.getDataPagamento(),
            entity.getSituacao()
        );
    }

    public ContaJpaEntity toEntity(Conta conta) {
        ContaJpaEntity entity = new ContaJpaEntity();
        entity.setId(conta.getId());
        entity.setFornecedorId(conta.getFornecedorId());
        entity.setValor(conta.getValor().quantia());
        entity.setDescricao(conta.getDescricao());
        entity.setDataVencimento(conta.getDataVencimento());
        entity.setDataPagamento(conta.getDataPagamento());
        entity.setSituacao(conta.getSituacao());
        return entity;
    }
}
