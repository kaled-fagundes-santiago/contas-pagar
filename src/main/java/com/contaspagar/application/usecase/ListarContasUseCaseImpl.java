package com.contaspagar.application.usecase;

import com.contaspagar.application.Pagina;
import com.contaspagar.application.port.in.ListarContasUseCase;
import com.contaspagar.application.port.out.ContaRepositoryPort;
import com.contaspagar.application.port.out.ContaRepositoryPort.ContaProjection;
import com.contaspagar.application.port.out.ContaRepositoryPort.FiltroContas;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ListarContasUseCaseImpl implements ListarContasUseCase {

    private final ContaRepositoryPort contaRepository;

    @Override
    public Pagina<ContaDetalhe> listar(Query query) {
        FiltroContas filtro = new FiltroContas(
            query.dataVencimentoInicio(), query.dataVencimentoFim(),
            query.descricao(), query.pagina(), query.tamanho()
        );
        Pagina<ContaProjection> pagina = contaRepository.listar(filtro);
        List<ContaDetalhe> detalhes = pagina.itens().stream()
            .map(p -> new ContaDetalhe(
                p.id(), p.fornecedorId(), p.nomeFornecedor(),
                p.valor(), p.descricao(), p.dataVencimento(),
                p.dataPagamento(), p.situacao()))
            .toList();
        return new Pagina<>(detalhes, pagina.totalItens(), pagina.totalPaginas(), pagina.paginaAtual());
    }
}
