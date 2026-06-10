package com.contaspagar.adapters.out.messaging;

import com.contaspagar.application.port.out.EventPublisherPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Component
@RequiredArgsConstructor
@Slf4j
public class KafkaEventPublisherAdapter implements EventPublisherPort {

    private final KafkaTemplate<String, String> kafkaTemplate;

    @Override
    public void publicar(String topico, String mensagem) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            // Garante que o Kafka só recebe a mensagem depois do commit JPA,
            // evitando race condition onde o consumer tenta ler um registro ainda não commitado.
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    enviar(topico, mensagem);
                }
            });
        } else {
            enviar(topico, mensagem);
        }
    }

    private void enviar(String topico, String mensagem) {
        kafkaTemplate.send(topico, mensagem)
            .whenComplete((result, ex) -> {
                if (ex != null) {
                    log.error("Falha ao publicar mensagem no tópico {}: {}", topico, ex.getMessage());
                } else {
                    log.debug("Mensagem publicada no tópico {} offset {}",
                        topico, result.getRecordMetadata().offset());
                }
            });
    }
}
