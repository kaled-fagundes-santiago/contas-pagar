package com.contaspagar.adapters.out.persistence;

import com.contaspagar.domain.enums.SituacaoImportacao;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "importacoes")
@Getter
@Setter
@NoArgsConstructor
public class ImportacaoJpaEntity {

    @Id
    @Column(columnDefinition = "uuid")
    private UUID id;

    @Column(columnDefinition = "uuid", nullable = false, unique = true)
    private UUID protocolo;

    @Column(name = "nome_arquivo", nullable = false, length = 255)
    private String nomeArquivo;

    @Column(name = "conteudo_csv", nullable = false, columnDefinition = "TEXT")
    private String conteudoCsv;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private SituacaoImportacao situacao;

    @Column(name = "contador_sucesso", nullable = false)
    private int contadorSucesso;

    @Column(name = "contador_falha", nullable = false)
    private int contadorFalha;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    void prePersist() {
        createdAt = updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
