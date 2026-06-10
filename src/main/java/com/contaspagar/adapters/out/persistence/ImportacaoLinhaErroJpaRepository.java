package com.contaspagar.adapters.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ImportacaoLinhaErroJpaRepository extends JpaRepository<ImportacaoLinhaErroJpaEntity, UUID> {
    List<ImportacaoLinhaErroJpaEntity> findByImportacaoIdOrderByNumeroLinhaAsc(UUID importacaoId);
}
