package com.contaspagar.application.port.in;

import com.contaspagar.application.Pagina;
import com.contaspagar.domain.enums.SituacaoConta;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public interface ListarContasUseCase {
    Pagina<ContaDetalhe> listar(Query query);

    record Query(LocalDate dataVencimentoInicio, LocalDate dataVencimentoFim,
                 String descricao, int pagina, int tamanho) {}

    record ContaDetalhe(UUID id, UUID fornecedorId, String nomeFornecedor,
                        BigDecimal valor, String descricao,
                        LocalDate dataVencimento, LocalDate dataPagamento,
                        SituacaoConta situacao) {}
}
