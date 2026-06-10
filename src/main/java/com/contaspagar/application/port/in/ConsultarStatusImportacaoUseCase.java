package com.contaspagar.application.port.in;

import com.contaspagar.domain.enums.SituacaoImportacao;

import java.util.List;
import java.util.UUID;

public interface ConsultarStatusImportacaoUseCase {
    StatusImportacao consultar(UUID protocolo);

    record StatusImportacao(UUID protocolo, SituacaoImportacao situacao,
                             int contadorSucesso, int contadorFalha,
                             List<ErroLinha> erros) {}

    record ErroLinha(int numeroLinha, String conteudoLinha, String motivoErro) {}
}
