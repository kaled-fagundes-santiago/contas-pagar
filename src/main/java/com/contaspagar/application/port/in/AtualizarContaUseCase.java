package com.contaspagar.application.port.in;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public interface AtualizarContaUseCase {
    void atualizar(Command command);

    record Command(UUID id, UUID fornecedorId, BigDecimal valor, String descricao, LocalDate dataVencimento) {}
}
