package com.contaspagar.adapters.out.persistence;

import com.contaspagar.adapters.out.persistence.mapper.ImportacaoMapper;
import com.contaspagar.application.port.in.ConsultarStatusImportacaoUseCase.ErroLinha;
import com.contaspagar.application.port.out.ImportacaoRepositoryPort;
import com.contaspagar.domain.model.Importacao;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ImportacaoRepositoryAdapter implements ImportacaoRepositoryPort {

    private final ImportacaoJpaRepository importacaoRepository;
    private final ImportacaoLinhaErroJpaRepository linhaErroRepository;
    private final ImportacaoMapper mapper;

    @Override
    public Importacao salvar(Importacao importacao) {
        importacaoRepository.save(mapper.toEntity(importacao));
        return importacao;
    }

    @Override
    public Optional<Importacao> buscarPorId(UUID id) {
        return importacaoRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Importacao> buscarPorProtocolo(UUID protocolo) {
        return importacaoRepository.findByProtocolo(protocolo).map(mapper::toDomain);
    }

    @Override
    public void salvarErroLinha(UUID importacaoId, int numeroLinha, String conteudoLinha, String motivoErro) {
        ImportacaoLinhaErroJpaEntity entity = new ImportacaoLinhaErroJpaEntity();
        entity.setId(UUID.randomUUID());
        entity.setImportacaoId(importacaoId);
        entity.setNumeroLinha(numeroLinha);
        entity.setConteudoLinha(conteudoLinha);
        entity.setMotivoErro(motivoErro);
        linhaErroRepository.save(entity);
    }

    @Override
    public List<ErroLinha> listarErrosPorImportacao(UUID importacaoId) {
        return linhaErroRepository
            .findByImportacaoIdOrderByNumeroLinhaAsc(importacaoId)
            .stream()
            .map(e -> new ErroLinha(e.getNumeroLinha(), e.getConteudoLinha(), e.getMotivoErro()))
            .toList();
    }
}
