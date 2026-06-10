package com.contaspagar.application.port.in;

import com.contaspagar.domain.enums.SituacaoConta;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public interface BuscarContaUseCase {
    ContaDetalhe buscar(UUID id);

    record ContaDetalhe(UUID id, UUID fornecedorId, String nomeFornecedor,
                        BigDecimal valor, String descricao,
                        LocalDate dataVencimento, LocalDate dataPagamento,
                        SituacaoConta situacao) {}
}
