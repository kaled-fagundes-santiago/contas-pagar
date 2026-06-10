package com.contaspagar.application.port.in;

import java.util.UUID;

public interface ImportarCsvUseCase {
    UUID importar(Command command);

    record Command(String nomeArquivo, byte[] conteudo) {}
}
