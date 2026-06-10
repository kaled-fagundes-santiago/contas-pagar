# Contas a Pagar — API REST

API de gestão de contas a pagar construída com **Arquitetura Hexagonal (Ports & Adapters)** e **DDD**, utilizando processamento assíncrono via Kafka para importação de arquivos CSV.

---

## Stack

| Tecnologia | Versão |
|---|---|
| Java | 21 |
| Spring Boot | 3.4.1 |
| PostgreSQL | 16 |
| Apache Kafka | 3.8 (KRaft) |
| Flyway | migrations automáticas |
| JWT (JJWT) | 0.12.3 |
| Springdoc OpenAPI | 2.7.0 |
| Lombok | 1.18.38 |
| Apache Commons CSV | 1.11.0 |

---

## Arquitetura

```
com.contaspagar
├── domain/              # Entidades e regras de negócio puras (sem dependências externas)
│   ├── model/           # Conta, Fornecedor, Importacao, Valor
│   ├── enums/           # SituacaoConta, SituacaoImportacao
│   └── exception/       # DomainException, TransicaoInvalidaException, ValorInvalidoException
│
├── application/         # Casos de uso e portas
│   ├── port/in/         # Interfaces dos casos de uso (entrada)
│   ├── port/out/        # Interfaces dos repositórios e publishers (saída)
│   └── usecase/         # Implementações dos casos de uso
│
└── adapters/            # Adaptadores (detalhes de infraestrutura)
    ├── in/web/          # Controllers REST + DTOs
    ├── in/messaging/    # Kafka consumer (processamento CSV)
    ├── out/persistence/ # JPA entities, repositories, mappers
    └── out/messaging/   # Kafka producer
```

### Fluxo de importação CSV (assíncrono)

```
POST /api/v1/importacoes  →  salva no banco  →  publica no Kafka
                                                       ↓
                                          KafkaConsumer processa linha a linha
                                          (transação independente por linha)
                                                       ↓
                                       GET /api/v1/importacoes/{protocolo}/status
```

---

## Como executar

### Pré-requisito
- Docker e Docker Compose instalados

### Subir o stack completo

```bash
docker compose up -d --build
```

Isso sobe PostgreSQL, Kafka e a aplicação. A aplicação estará disponível em `http://localhost:8080`.

### Parar

```bash
docker compose down
```

---

## Autenticação

A API usa **JWT Bearer Token**. Todas as rotas (exceto `/auth/**` e `/swagger-ui/**`) requerem autenticação.

**Credenciais padrão (em memória):**
- Usuário: `admin`
- Senha: `admin`

### Obter token

```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin"}'
```

Resposta:
```json
{ "token": "eyJhbGciOiJIUzM4NCJ9..." }
```

Use o token no header de todas as requisições:
```
Authorization: Bearer <token>
```

---

## Documentação interativa

Acesse o Swagger UI em: **http://localhost:8080/swagger-ui.html**

---

## Endpoints

### Autenticação

| Método | Path | Descrição | Auth |
|---|---|---|---|
| POST | `/auth/login` | Obtém JWT | Não |

### Fornecedores

| Método | Path | Descrição | Status |
|---|---|---|---|
| POST | `/api/v1/fornecedores` | Criar fornecedor | 201 |
| GET | `/api/v1/fornecedores/{id}` | Buscar por ID | 200 |

### Contas a Pagar

| Método | Path | Descrição | Status |
|---|---|---|---|
| POST | `/api/v1/contas` | Criar conta | 201 |
| GET | `/api/v1/contas` | Listar com filtros e paginação | 200 |
| GET | `/api/v1/contas/{id}` | Buscar por ID | 200 |
| PUT | `/api/v1/contas/{id}` | Atualizar (somente PENDENTE) | 204 |
| PATCH | `/api/v1/contas/{id}/pagar` | Registrar pagamento | 204 |
| PATCH | `/api/v1/contas/{id}/cancelar` | Cancelar conta | 204 |
| GET | `/api/v1/contas/relatorio/total-pago` | Total pago no período | 200 |

### Importação CSV

| Método | Path | Descrição | Status |
|---|---|---|---|
| POST | `/api/v1/importacoes` | Importar arquivo CSV (multipart) | 202 |
| GET | `/api/v1/importacoes/{protocolo}/status` | Consultar status da importação | 200 |

---

## Exemplos de uso

### Criar fornecedor

```bash
curl -X POST http://localhost:8080/api/v1/fornecedores \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"nome":"Fornecedor XYZ"}'
```

### Criar conta

```bash
curl -X POST http://localhost:8080/api/v1/contas \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "fornecedorId": "uuid-do-fornecedor",
    "valor": 1500.00,
    "descricao": "Aluguel Agosto",
    "dataVencimento": "2026-08-10"
  }'
```

### Listar contas com filtros

```bash
# Sem filtros (paginação padrão: página 0, 10 itens)
curl "http://localhost:8080/api/v1/contas" \
  -H "Authorization: Bearer <token>"

# Com filtro de descrição e data de vencimento
curl "http://localhost:8080/api/v1/contas?descricao=aluguel&dataVencimentoInicio=2026-08-01&dataVencimentoFim=2026-08-31&pagina=0&tamanho=20" \
  -H "Authorization: Bearer <token>"
```

### Pagar conta

```bash
curl -X PATCH http://localhost:8080/api/v1/contas/{id}/pagar \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"dataPagamento":"2026-08-10"}'
```

### Relatório de total pago

```bash
curl "http://localhost:8080/api/v1/contas/relatorio/total-pago?dataInicio=2026-01-01&dataFim=2026-12-31" \
  -H "Authorization: Bearer <token>"
```

Resposta:
```json
{ "dataInicio": "2026-01-01", "dataFim": "2026-12-31", "totalPago": 1500.00 }
```

### Importar CSV

```bash
curl -X POST http://localhost:8080/api/v1/importacoes \
  -H "Authorization: Bearer <token>" \
  -F "arquivo=@contas.csv"
```

Resposta (202 Accepted):
```json
{ "protocolo": "uuid-do-protocolo" }
```

### Formato do CSV

```csv
fornecedor_id,valor,descricao,data_vencimento,data_pagamento
550e8400-e29b-41d4-a716-446655440000,1200.00,Aluguel,2026-08-10,
550e8400-e29b-41d4-a716-446655440000,350.50,Energia,2026-08-05,2026-08-05
```

- `data_pagamento` é opcional — se preenchida, a conta é criada já no status `PAGO`
- Cada linha é processada em transação independente; erros não cancelam as demais
- O campo `fornecedor_id` deve ser um UUID de fornecedor existente

### Consultar status da importação

```bash
curl "http://localhost:8080/api/v1/importacoes/{protocolo}/status" \
  -H "Authorization: Bearer <token>"
```

Resposta:
```json
{
  "protocolo": "uuid",
  "situacao": "CONCLUIDO",
  "contadorSucesso": 2,
  "contadorFalha": 0,
  "erros": []
}
```

Situações possíveis: `RECEBIDO` → `PROCESSANDO` → `CONCLUIDO` | `CONCLUIDO_COM_FALHAS` | `FALHADO`

---

## Regras de negócio

### Transições de estado de Conta

```
PENDENTE ──→ PAGO
PENDENTE ──→ CANCELADO
```

- Apenas contas `PENDENTE` podem ser **atualizadas** ou **canceladas**
- Apenas contas `PENDENTE` podem ser **pagas**
- Tentativas de transição inválida retornam **422 Unprocessable Entity**

### Validações

- `valor` deve ser positivo (> 0)
- `descricao` não pode ser vazia
- `fornecedorId` deve referenciar um fornecedor existente
- `dataVencimento` e `dataPagamento` no formato `yyyy-MM-dd`

---

## Erros

A API retorna erros no formato [RFC 9457 Problem Details](https://www.rfc-editor.org/rfc/rfc9457):

```json
{
  "type": "about:blank",
  "title": "Unprocessable Entity",
  "status": 422,
  "detail": "Conta em situação PAGO não pode ser paga",
  "instance": "/api/v1/contas/{id}/pagar"
}
```

| Status | Significado |
|---|---|
| 400 | Dados de entrada inválidos (validação Bean Validation) |
| 403 | Sem token ou token inválido |
| 404 | Recurso não encontrado |
| 422 | Violação de regra de negócio (domínio) |

---

## Banco de dados

As migrações são gerenciadas pelo **Flyway** e executadas automaticamente ao iniciar a aplicação.

### Tabelas

| Tabela | Descrição |
|---|---|
| `fornecedores` | Cadastro de fornecedores |
| `contas` | Contas a pagar |
| `importacoes` | Controle de importações CSV |
| `importacao_linhas_erro` | Linhas rejeitadas durante importação |

---

## Testes

```bash
# Requer JAVA_HOME apontando para JDK 21+
./mvnw test
```

- **59 testes** unitários e de integração
- Domínio testado sem dependências externas (puro JUnit)
- Use cases testados com Mockito
- Integração de importação CSV testada com H2 em memória
