package com.contaspagar.application.usecase;

import com.contaspagar.application.exception.RecursoNaoEncontradoException;
import com.contaspagar.application.port.in.AtualizarContaUseCase;
import com.contaspagar.application.port.out.ContaRepositoryPort;
import com.contaspagar.application.port.out.FornecedorRepositoryPort;
import com.contaspagar.domain.model.Conta;
import com.contaspagar.domain.model.Valor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class AtualizarContaUseCaseImpl implements AtualizarContaUseCase {

    private final ContaRepositoryPort contaRepository;
    private final FornecedorRepositoryPort fornecedorRepository;

    @Override
    public void atualizar(Command command) {
        Conta conta = contaRepository.buscarPorId(command.id())
            .orElseThrow(() -> new RecursoNaoEncontradoException(
                "Conta não encontrada: " + command.id()));
        if (!fornecedorRepository.existePorId(command.fornecedorId())) {
            throw new RecursoNaoEncontradoException(
                "Fornecedor não encontrado: " + command.fornecedorId());
        }
        conta.atualizar(
            command.fornecedorId(),
            Valor.de(command.valor()),
            command.descricao(),
            command.dataVencimento()
        );
        contaRepository.salvar(conta);
    }
}
