package com.contaspagar.adapters.in.messaging;

import com.contaspagar.application.port.out.ImportacaoRepositoryPort;
import com.contaspagar.domain.model.Importacao;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.StringReader;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class ImportacaoKafkaConsumer {

    private final ImportacaoRepositoryPort importacaoRepository;
    private final ProcessadorLinhaService processadorLinhaService;

    @KafkaListener(
        topics = "${kafka.topics.importacao-solicitada}",
        groupId = "${spring.kafka.consumer.group-id}"
    )
    @Transactional
    public void processar(String mensagem) {
        UUID protocolo = UUID.fromString(mensagem.trim());
        log.info("Processando importação com protocolo {}", protocolo);

        Importacao importacao = importacaoRepository.buscarPorProtocolo(protocolo)
            .orElseThrow(() -> new IllegalStateException(
                "Importação não encontrada para protocolo: " + protocolo));

        importacao.iniciarProcessamento();
        importacaoRepository.salvar(importacao);

        try {
            processarLinhas(importacao);
            importacao.finalizar();
        } catch (Exception e) {
            log.error("Erro catastrófico ao processar importação {}: {}", protocolo, e.getMessage(), e);
            importacao.falhar();
        }

        importacaoRepository.salvar(importacao);
        log.info("Importação {} finalizada — situação: {}, sucesso: {}, falha: {}",
            protocolo, importacao.getSituacao(),
            importacao.getContadorSucesso(), importacao.getContadorFalha());
    }

    private void processarLinhas(Importacao importacao) throws IOException {
        CSVFormat formato = CSVFormat.DEFAULT.builder()
            .setHeader()
            .setSkipHeaderRecord(true)
            .setTrim(true)
            .build();

        try (CSVParser parser = formato.parse(new StringReader(importacao.getConteudoCsv()))) {
            int numeroLinha = 1;
            for (CSVRecord record : parser) {
                boolean sucesso = processadorLinhaService.processar(
                    importacao.getId(), record, numeroLinha);
                if (sucesso) {
                    importacao.registrarSucesso();
                } else {
                    importacao.registrarFalha();
                }
                numeroLinha++;
            }
        }
    }
}
