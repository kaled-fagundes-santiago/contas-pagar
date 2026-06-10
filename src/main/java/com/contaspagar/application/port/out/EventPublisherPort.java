package com.contaspagar.application.port.out;

public interface EventPublisherPort {
    void publicar(String topico, String mensagem);
}
