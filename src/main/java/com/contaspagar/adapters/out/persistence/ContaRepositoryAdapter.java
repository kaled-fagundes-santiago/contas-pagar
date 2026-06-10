package com.contaspagar.adapters.out.persistence;

import com.contaspagar.adapters.out.persistence.mapper.ContaMapper;
import com.contaspagar.adapters.out.persistence.projection.ContaComFornecedorProjection;
import com.contaspagar.application.Pagina;
import com.contaspagar.application.port.out.ContaRepositoryPort;
import com.contaspagar.domain.model.Conta;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ContaRepositoryAdapter implements ContaRepositoryPort {

    private final ContaJpaRepository repository;
    private final ContaMapper mapper;

    @Override
    public void salvar(Conta conta) {
        repository.save(mapper.toEntity(conta));
    }

    @Override
    public Optional<Conta> buscarPorId(UUID id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Pagina<ContaProjection> listar(FiltroContas filtro) {
        String descricaoPattern = filtro.descricao() != null
            ? "%" + filtro.descricao().toLowerCase() + "%"
            : "%";
        LocalDate inicio = filtro.dataVencimentoInicio() != null
            ? filtro.dataVencimentoInicio() : LocalDate.of(1900, 1, 1);
        LocalDate fim = filtro.dataVencimentoFim() != null
            ? filtro.dataVencimentoFim() : LocalDate.of(9999, 12, 31);
        Page<ContaComFornecedorProjection> page = repository.listarComFornecedor(
            inicio,
            fim,
            descricaoPattern,
            PageRequest.of(filtro.pagina(), filtro.tamanho())
        );
        List<ContaProjection> projections = page.getContent().stream()
            .map(p -> new ContaProjection(
                p.id(), p.fornecedorId(), p.nomeFornecedor(),
                p.valor(), p.descricao(), p.dataVencimento(),
                p.dataPagamento(), p.situacao()))
            .toList();
        return new Pagina<>(projections, page.getTotalElements(),
            page.getTotalPages(), filtro.pagina());
    }

    @Override
    public BigDecimal totalPagoPorPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        BigDecimal result = repository.totalPagoPorPeriodo(dataInicio, dataFim);
        return result != null ? result : BigDecimal.ZERO;
    }
}
