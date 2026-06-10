package com.contaspagar.domain.model;

import com.contaspagar.domain.exception.DomainException;

import java.util.Objects;
import java.util.UUID;

public class Fornecedor {

    private final UUID id;
    private String nome;

    public Fornecedor(String nome) {
        Objects.requireNonNull(nome, "Nome é obrigatório");
        if (nome.isBlank()) throw new DomainException("Nome do fornecedor não pode ser vazio");
        this.id = UUID.randomUUID();
        this.nome = nome;
    }

    private Fornecedor(UUID id, String nome) {
        this.id = id;
        this.nome = nome;
    }

    public static Fornecedor reconstituir(UUID id, String nome) {
        return new Fornecedor(id, nome);
    }

    public UUID getId() { return id; }
    public String getNome() { return nome; }
}
