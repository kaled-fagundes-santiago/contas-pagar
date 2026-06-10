package com.contaspagar.adapters.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ImportacaoJpaRepository extends JpaRepository<ImportacaoJpaEntity, UUID> {
    Optional<ImportacaoJpaEntity> findByProtocolo(UUID protocolo);
}
