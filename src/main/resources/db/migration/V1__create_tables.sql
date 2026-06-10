CREATE TABLE fornecedores (
    id          UUID         PRIMARY KEY,
    nome        VARCHAR(255) NOT NULL,
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE TABLE contas (
    id               UUID           PRIMARY KEY,
    fornecedor_id    UUID           NOT NULL REFERENCES fornecedores(id),
    valor            NUMERIC(15, 2) NOT NULL,
    descricao        VARCHAR(500)   NOT NULL,
    data_vencimento  DATE           NOT NULL,
    data_pagamento   DATE,
    situacao         VARCHAR(20)    NOT NULL DEFAULT 'PENDENTE',
    created_at       TIMESTAMP      NOT NULL DEFAULT NOW(),
    updated_at       TIMESTAMP      NOT NULL DEFAULT NOW()
);

CREATE TABLE importacoes (
    id               UUID         PRIMARY KEY,
    protocolo        UUID         NOT NULL UNIQUE,
    nome_arquivo     VARCHAR(255) NOT NULL,
    conteudo_csv     TEXT         NOT NULL,
    situacao         VARCHAR(30)  NOT NULL DEFAULT 'RECEBIDO',
    contador_sucesso INTEGER      NOT NULL DEFAULT 0,
    contador_falha   INTEGER      NOT NULL DEFAULT 0,
    created_at       TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at       TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE TABLE importacao_linhas_erro (
    id              UUID    PRIMARY KEY,
    importacao_id   UUID    NOT NULL REFERENCES importacoes(id),
    numero_linha    INTEGER NOT NULL,
    conteudo_linha  TEXT,
    motivo_erro     TEXT    NOT NULL
);

CREATE INDEX idx_contas_fornecedor_id    ON contas(fornecedor_id);
CREATE INDEX idx_contas_situacao         ON contas(situacao);
CREATE INDEX idx_contas_data_vencimento  ON contas(data_vencimento);
CREATE INDEX idx_importacoes_protocolo   ON importacoes(protocolo);
