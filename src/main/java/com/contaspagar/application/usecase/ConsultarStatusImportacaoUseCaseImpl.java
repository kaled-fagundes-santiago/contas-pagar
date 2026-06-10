package com.contaspagar.application.usecase;

import com.contaspagar.application.exception.RecursoNaoEncontradoException;
import com.contaspagar.application.port.in.ConsultarStatusImportacaoUseCase;
import com.contaspagar.application.port.out.ImportacaoRepositoryPort;
import com.contaspagar.domain.model.Importacao;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ConsultarStatusImportacaoUseCaseImpl implements ConsultarStatusImportacaoUseCase {

    private final ImportacaoRepositoryPort importacaoRepository;

    @Override
    public StatusImportacao consultar(UUID protocolo) {
        Importacao importacao = importacaoRepository.buscarPorProtocolo(protocolo)
            .orElseThrow(() -> new RecursoNaoEncontradoException(
                "Importação não encontrada para protocolo: " + protocolo));

        List<ErroLinha> erros = importacaoRepository.listarErrosPorImportacao(importacao.getId());

        return new StatusImportacao(
            importacao.getProtocolo(),
            importacao.getSituacao(),
            importacao.getContadorSucesso(),
            importacao.getContadorFalha(),
            erros
        );
    }
}
