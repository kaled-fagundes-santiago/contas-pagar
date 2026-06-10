package com.contaspagar.application.usecase;

import com.contaspagar.application.port.in.ImportarCsvUseCase;
import com.contaspagar.application.port.out.EventPublisherPort;
import com.contaspagar.application.port.out.ImportacaoRepositoryPort;
import com.contaspagar.domain.model.Importacao;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class ImportarCsvUseCaseImpl implements ImportarCsvUseCase {

    private final ImportacaoRepositoryPort importacaoRepository;
    private final EventPublisherPort eventPublisher;

    @Value("${kafka.topics.importacao-solicitada}")
    private String topico;

    @Override
    public UUID importar(Command command) {
        String conteudo = new String(command.conteudo(), StandardCharsets.UTF_8);
        Importacao importacao = new Importacao(command.nomeArquivo(), conteudo);
        importacaoRepository.salvar(importacao);
        eventPublisher.publicar(topico, importacao.getProtocolo().toString());
        return importacao.getProtocolo();
    }
}
