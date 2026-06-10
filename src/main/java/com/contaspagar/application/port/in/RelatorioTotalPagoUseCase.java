package com.contaspagar.application.port.in;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface RelatorioTotalPagoUseCase {
    BigDecimal calcular(Query query);

    record Query(LocalDate dataInicio, LocalDate dataFim) {}
}
