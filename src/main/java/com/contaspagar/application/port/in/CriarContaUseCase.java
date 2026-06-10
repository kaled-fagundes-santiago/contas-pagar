package com.contaspagar.application.port.in;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public interface CriarContaUseCase {
    UUID criar(Command command);

    record Command(UUID fornecedorId, BigDecimal valor, String descricao, LocalDate dataVencimento) {}
}
