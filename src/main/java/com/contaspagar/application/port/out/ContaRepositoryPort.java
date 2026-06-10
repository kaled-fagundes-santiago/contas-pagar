package com.contaspagar.application.port.out;

import com.contaspagar.application.Pagina;
import com.contaspagar.domain.enums.SituacaoConta;
import com.contaspagar.domain.model.Conta;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface ContaRepositoryPort {

    void salvar(Conta conta);

    Optional<Conta> buscarPorId(UUID id);

    Pagina<ContaProjection> listar(FiltroContas filtro);

    BigDecimal totalPagoPorPeriodo(LocalDate dataInicio, LocalDate dataFim);

    record FiltroContas(LocalDate dataVencimentoInicio, LocalDate dataVencimentoFim,
                        String descricao, int pagina, int tamanho) {}

    record ContaProjection(UUID id, UUID fornecedorId, String nomeFornecedor,
                           BigDecimal valor, String descricao,
                           LocalDate dataVencimento, LocalDate dataPagamento,
                           SituacaoConta situacao) {}
}
