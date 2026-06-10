package com.contaspagar.adapters.out.persistence;

import com.contaspagar.adapters.out.persistence.projection.ContaComFornecedorProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public interface ContaJpaRepository extends JpaRepository<ContaJpaEntity, UUID> {

    @Query("""
            SELECT new com.contaspagar.adapters.out.persistence.projection.ContaComFornecedorProjection(
                c.id, c.fornecedorId, f.nome, c.valor, c.descricao,
                c.dataVencimento, c.dataPagamento, c.situacao
            )
            FROM ContaJpaEntity c
            JOIN FornecedorJpaEntity f ON c.fornecedorId = f.id
            WHERE c.dataVencimento >= :dataVencimentoInicio
              AND c.dataVencimento <= :dataVencimentoFim
              AND LOWER(c.descricao) LIKE :descricaoPattern
            """)
    Page<ContaComFornecedorProjection> listarComFornecedor(
            @Param("dataVencimentoInicio") LocalDate dataVencimentoInicio,
            @Param("dataVencimentoFim") LocalDate dataVencimentoFim,
            @Param("descricaoPattern") String descricaoPattern,
            Pageable pageable);

    @Query("""
            SELECT SUM(c.valor)
            FROM ContaJpaEntity c
            WHERE c.situacao = com.contaspagar.domain.enums.SituacaoConta.PAGO
              AND c.dataPagamento >= :dataInicio
              AND c.dataPagamento <= :dataFim
            """)
    BigDecimal totalPagoPorPeriodo(
            @Param("dataInicio") LocalDate dataInicio,
            @Param("dataFim") LocalDate dataFim);
}
