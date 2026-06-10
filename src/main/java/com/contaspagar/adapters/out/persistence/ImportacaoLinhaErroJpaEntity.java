package com.contaspagar.adapters.out.persistence;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "importacao_linhas_erro")
@Getter
@Setter
@NoArgsConstructor
public class ImportacaoLinhaErroJpaEntity {

    @Id
    @Column(columnDefinition = "uuid")
    private UUID id;

    @Column(name = "importacao_id", columnDefinition = "uuid", nullable = false)
    private UUID importacaoId;

    @Column(name = "numero_linha", nullable = false)
    private int numeroLinha;

    @Column(name = "conteudo_linha", columnDefinition = "TEXT")
    private String conteudoLinha;

    @Column(name = "motivo_erro", nullable = false, columnDefinition = "TEXT")
    private String motivoErro;
}
