package com.contaspagar.adapters.out.persistence.mapper;

import com.contaspagar.adapters.out.persistence.ImportacaoJpaEntity;
import com.contaspagar.domain.model.Importacao;
import org.springframework.stereotype.Component;

@Component
public class ImportacaoMapper {

    public Importacao toDomain(ImportacaoJpaEntity entity) {
        return Importacao.reconstituir(
            entity.getId(),
            entity.getProtocolo(),
            entity.getNomeArquivo(),
            entity.getConteudoCsv(),
            entity.getSituacao(),
            entity.getContadorSucesso(),
            entity.getContadorFalha()
        );
    }

    public ImportacaoJpaEntity toEntity(Importacao importacao) {
        ImportacaoJpaEntity entity = new ImportacaoJpaEntity();
        entity.setId(importacao.getId());
        entity.setProtocolo(importacao.getProtocolo());
        entity.setNomeArquivo(importacao.getNomeArquivo());
        entity.setConteudoCsv(importacao.getConteudoCsv());
        entity.setSituacao(importacao.getSituacao());
        entity.setContadorSucesso(importacao.getContadorSucesso());
        entity.setContadorFalha(importacao.getContadorFalha());
        return entity;
    }
}
