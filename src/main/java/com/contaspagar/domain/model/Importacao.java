package com.contaspagar.domain.model;

import com.contaspagar.domain.enums.SituacaoImportacao;

import java.util.UUID;

public class Importacao {

    private final UUID id;
    private final UUID protocolo;
    private final String nomeArquivo;
    private final String conteudoCsv;
    private SituacaoImportacao situacao;
    private int contadorSucesso;
    private int contadorFalha;

    public Importacao(String nomeArquivo, String conteudoCsv) {
        this.id = UUID.randomUUID();
        this.protocolo = UUID.randomUUID();
        this.nomeArquivo = nomeArquivo;
        this.conteudoCsv = conteudoCsv;
        this.situacao = SituacaoImportacao.RECEBIDO;
        this.contadorSucesso = 0;
        this.contadorFalha = 0;
    }

    private Importacao(UUID id, UUID protocolo, String nomeArquivo, String conteudoCsv,
                       SituacaoImportacao situacao, int contadorSucesso, int contadorFalha) {
        this.id = id;
        this.protocolo = protocolo;
        this.nomeArquivo = nomeArquivo;
        this.conteudoCsv = conteudoCsv;
        this.situacao = situacao;
        this.contadorSucesso = contadorSucesso;
        this.contadorFalha = contadorFalha;
    }

    public static Importacao reconstituir(UUID id, UUID protocolo, String nomeArquivo,
                                          String conteudoCsv, SituacaoImportacao situacao,
                                          int contadorSucesso, int contadorFalha) {
        return new Importacao(id, protocolo, nomeArquivo, conteudoCsv,
                situacao, contadorSucesso, contadorFalha);
    }

    public void iniciarProcessamento() {
        this.situacao = SituacaoImportacao.PROCESSANDO;
    }

    public void registrarSucesso() {
        this.contadorSucesso++;
    }

    public void registrarFalha() {
        this.contadorFalha++;
    }

    public void falhar() {
        this.situacao = SituacaoImportacao.FALHADO;
    }

    public void finalizar() {
        if (contadorSucesso == 0 && contadorFalha > 0) {
            this.situacao = SituacaoImportacao.FALHADO;
        } else if (contadorFalha == 0) {
            this.situacao = SituacaoImportacao.CONCLUIDO;
        } else {
            this.situacao = SituacaoImportacao.CONCLUIDO_COM_FALHAS;
        }
    }

    public UUID getId() { return id; }
    public UUID getProtocolo() { return protocolo; }
    public String getNomeArquivo() { return nomeArquivo; }
    public String getConteudoCsv() { return conteudoCsv; }
    public SituacaoImportacao getSituacao() { return situacao; }
    public int getContadorSucesso() { return contadorSucesso; }
    public int getContadorFalha() { return contadorFalha; }
}
