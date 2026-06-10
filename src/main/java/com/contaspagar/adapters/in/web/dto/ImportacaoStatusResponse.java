package com.contaspagar.adapters.in.web.dto;

import com.contaspagar.domain.enums.SituacaoImportacao;

import java.util.List;
import java.util.UUID;

public record ImportacaoStatusResponse(
        UUID protocolo,
        SituacaoImportacao situacao,
        int contadorSucesso,
        int contadorFalha,
        List<ErroLinhaResponse> erros
) {
    public record ErroLinhaResponse(int numeroLinha, String conteudoLinha, String motivoErro) {}
}
