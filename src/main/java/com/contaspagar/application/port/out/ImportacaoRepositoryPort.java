package com.contaspagar.application.port.out;

import com.contaspagar.application.port.in.ConsultarStatusImportacaoUseCase.ErroLinha;
import com.contaspagar.domain.model.Importacao;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ImportacaoRepositoryPort {

    Importacao salvar(Importacao importacao);

    Optional<Importacao> buscarPorId(UUID id);

    Optional<Importacao> buscarPorProtocolo(UUID protocolo);

    void salvarErroLinha(UUID importacaoId, int numeroLinha, String conteudoLinha, String motivoErro);

    List<ErroLinha> listarErrosPorImportacao(UUID importacaoId);
}
