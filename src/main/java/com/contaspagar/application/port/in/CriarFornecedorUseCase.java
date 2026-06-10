package com.contaspagar.application.port.in;

import java.util.UUID;

public interface CriarFornecedorUseCase {
    UUID criar(Command command);

    record Command(String nome) {}
}
