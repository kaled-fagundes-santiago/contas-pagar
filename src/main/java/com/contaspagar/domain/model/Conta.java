package com.contaspagar.domain.model;

import com.contaspagar.domain.enums.SituacaoConta;
import com.contaspagar.domain.exception.DomainException;
import com.contaspagar.domain.exception.TransicaoInvalidaException;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

public class Conta {

    private final UUID id;
    private UUID fornecedorId;
    private Valor valor;
    private String descricao;
    private LocalDate dataVencimento;
    private LocalDate dataPagamento;
    private SituacaoConta situacao;

    public Conta(UUID fornecedorId, Valor valor, String descricao, LocalDate dataVencimento) {
        Objects.requireNonNull(fornecedorId, "FornecedorId é obrigatório");
        Objects.requireNonNull(valor, "Valor é obrigatório");
        Objects.requireNonNull(descricao, "Descrição é obrigatória");
        Objects.requireNonNull(dataVencimento, "Data de vencimento é obrigatória");
        if (descricao.isBlank()) {
            throw new DomainException("Descrição não pode ser vazia");
        }
        this.id = UUID.randomUUID();
        this.fornecedorId = fornecedorId;
        this.valor = valor;
        this.descricao = descricao;
        this.dataVencimento = dataVencimento;
        this.situacao = SituacaoConta.PENDENTE;
    }

    private Conta(UUID id, UUID fornecedorId, Valor valor, String descricao,
                  LocalDate dataVencimento, LocalDate dataPagamento, SituacaoConta situacao) {
        this.id = id;
        this.fornecedorId = fornecedorId;
        this.valor = valor;
        this.descricao = descricao;
        this.dataVencimento = dataVencimento;
        this.dataPagamento = dataPagamento;
        this.situacao = situacao;
    }

    public static Conta reconstituir(UUID id, UUID fornecedorId, Valor valor, String descricao,
                                     LocalDate dataVencimento, LocalDate dataPagamento,
                                     SituacaoConta situacao) {
        return new Conta(id, fornecedorId, valor, descricao, dataVencimento, dataPagamento, situacao);
    }

    public void pagar(LocalDate dataPagamento) {
        Objects.requireNonNull(dataPagamento, "Data de pagamento é obrigatória");
        if (!situacao.podeTransicionarPara(SituacaoConta.PAGO)) {
            throw new TransicaoInvalidaException(
                "Conta em situação " + situacao + " não pode ser paga");
        }
        this.situacao = SituacaoConta.PAGO;
        this.dataPagamento = dataPagamento;
    }

    public void cancelar() {
        if (!situacao.podeTransicionarPara(SituacaoConta.CANCELADO)) {
            throw new TransicaoInvalidaException(
                "Conta em situação " + situacao + " não pode ser cancelada");
        }
        this.situacao = SituacaoConta.CANCELADO;
    }

    public void atualizar(UUID fornecedorId, Valor valor, String descricao, LocalDate dataVencimento) {
        if (this.situacao != SituacaoConta.PENDENTE) {
            throw new DomainException("Somente contas PENDENTES podem ser atualizadas");
        }
        Objects.requireNonNull(fornecedorId, "FornecedorId é obrigatório");
        Objects.requireNonNull(valor, "Valor é obrigatório");
        Objects.requireNonNull(descricao, "Descrição é obrigatória");
        Objects.requireNonNull(dataVencimento, "Data de vencimento é obrigatória");
        if (descricao.isBlank()) throw new DomainException("Descrição não pode ser vazia");
        this.fornecedorId = fornecedorId;
        this.valor = valor;
        this.descricao = descricao;
        this.dataVencimento = dataVencimento;
    }

    public UUID getId() { return id; }
    public UUID getFornecedorId() { return fornecedorId; }
    public Valor getValor() { return valor; }
    public String getDescricao() { return descricao; }
    public LocalDate getDataVencimento() { return dataVencimento; }
    public LocalDate getDataPagamento() { return dataPagamento; }
    public SituacaoConta getSituacao() { return situacao; }
}
