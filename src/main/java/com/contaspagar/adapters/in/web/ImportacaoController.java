package com.contaspagar.adapters.in.web;

import com.contaspagar.adapters.in.web.dto.ImportacaoStatusResponse;
import com.contaspagar.application.port.in.ConsultarStatusImportacaoUseCase;
import com.contaspagar.application.port.in.ImportarCsvUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/importacoes")
@RequiredArgsConstructor
@Tag(name = "Importação CSV")
public class ImportacaoController {

    private final ImportarCsvUseCase importarCsvUseCase;
    private final ConsultarStatusImportacaoUseCase consultarStatusUseCase;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.ACCEPTED)
    @Operation(summary = "Importar contas via CSV (assíncrono)",
               description = "Aceita o arquivo, persiste, envia para fila e retorna o protocolo de acompanhamento.")
    public ProtocoloResponse importar(@RequestParam("arquivo") MultipartFile arquivo) throws IOException {
        UUID protocolo = importarCsvUseCase.importar(
            new ImportarCsvUseCase.Command(arquivo.getOriginalFilename(), arquivo.getBytes()));
        return new ProtocoloResponse(protocolo);
    }

    @GetMapping("/{protocolo}/status")
    @Operation(summary = "Consultar status da importação")
    public ImportacaoStatusResponse status(@PathVariable UUID protocolo) {
        var status = consultarStatusUseCase.consultar(protocolo);
        var erros = status.erros().stream()
            .map(e -> new ImportacaoStatusResponse.ErroLinhaResponse(
                e.numeroLinha(), e.conteudoLinha(), e.motivoErro()))
            .toList();
        return new ImportacaoStatusResponse(
            status.protocolo(), status.situacao(),
            status.contadorSucesso(), status.contadorFalha(), erros);
    }

    record ProtocoloResponse(UUID protocolo) {}
}
