package com.contaspagar.application.port.in;

import java.time.LocalDate;
import java.util.UUID;

public interface PagarContaUseCase {
    void pagar(Command command);

    record Command(UUID id, LocalDate dataPagamento) {}
}
