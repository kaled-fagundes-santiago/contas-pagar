package com.contaspagar.application.usecase;

import com.contaspagar.application.exception.RecursoNaoEncontradoException;
import com.contaspagar.application.port.in.BuscarContaUseCase;
import com.contaspagar.application.port.out.ContaRepositoryPort;
import com.contaspagar.application.port.out.FornecedorRepositoryPort;
import com.contaspagar.domain.model.Conta;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class BuscarContaUseCaseImpl implements BuscarContaUseCase {

    private final ContaRepositoryPort contaRepository;
    private final FornecedorRepositoryPort fornecedorRepository;

    @Override
    public ContaDetalhe buscar(UUID id) {
        Conta conta = contaRepository.buscarPorId(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Conta não encontrada: " + id));

        String nomeFornecedor = fornecedorRepository.buscarPorId(conta.getFornecedorId())
            .map(f -> f.getNome())
            .orElse("(fornecedor removido)");

        return new ContaDetalhe(
            conta.getId(), conta.getFornecedorId(), nomeFornecedor,
            conta.getValor().quantia(), conta.getDescricao(),
            conta.getDataVencimento(), conta.getDataPagamento(),
            conta.getSituacao()
        );
    }
}
