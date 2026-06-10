package com.contaspagar.adapters.out.persistence.projection;

import com.contaspagar.domain.enums.SituacaoConta;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record ContaComFornecedorProjection(
        UUID id,
        UUID fornecedorId,
        String nomeFornecedor,
        BigDecimal valor,
        String descricao,
        LocalDate dataVencimento,
        LocalDate dataPagamento,
        SituacaoConta situacao) {}
