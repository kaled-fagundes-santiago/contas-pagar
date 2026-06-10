package com.contaspagar.adapters.in.messaging;

import com.contaspagar.application.port.out.ContaRepositoryPort;
import com.contaspagar.application.port.out.FornecedorRepositoryPort;
import com.contaspagar.application.port.out.ImportacaoRepositoryPort;
import com.contaspagar.domain.model.Conta;
import com.contaspagar.domain.model.Valor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProcessadorLinhaService {

    private final ContaRepositoryPort contaRepository;
    private final FornecedorRepositoryPort fornecedorRepository;
    private final ImportacaoRepositoryPort importacaoRepository;

    // REQUIRES_NEW garante que cada linha tem sua própria transação —
    // uma falha de constraint não contamina o EntityManager da transação pai.
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public boolean processar(UUID importacaoId, CSVRecord record, int numeroLinha) {
        try {
            UUID fornecedorId = UUID.fromString(record.get("fornecedor_id").trim());
            if (!fornecedorRepository.existePorId(fornecedorId)) {
                throw new IllegalArgumentException("Fornecedor não encontrado: " + fornecedorId);
            }
            BigDecimal valor = new BigDecimal(record.get("valor").trim());
            String descricao = record.get("descricao").trim();
            LocalDate dataVencimento = LocalDate.parse(record.get("data_vencimento").trim());

            Conta conta = new Conta(fornecedorId, Valor.de(valor), descricao, dataVencimento);

            String dataPagamentoStr = record.isMapped("data_pagamento")
                ? record.get("data_pagamento").trim() : "";
            if (!dataPagamentoStr.isBlank()) {
                conta.pagar(LocalDate.parse(dataPagamentoStr));
            }

            contaRepository.salvar(conta);
            return true;
        } catch (Exception e) {
            String motivo = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
            importacaoRepository.salvarErroLinha(
                importacaoId, numeroLinha, record.toString(), motivo);
            log.warn("Linha {} da importação {} rejeitada: {}", numeroLinha, importacaoId, e.getMessage());
            return false;
        }
    }
}
