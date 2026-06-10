package com.contaspagar.application.usecase;

import com.contaspagar.application.exception.RecursoNaoEncontradoException;
import com.contaspagar.application.port.in.CriarContaUseCase;
import com.contaspagar.application.port.out.ContaRepositoryPort;
import com.contaspagar.application.port.out.FornecedorRepositoryPort;
import com.contaspagar.domain.model.Conta;
import com.contaspagar.domain.model.Valor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class CriarContaUseCaseImpl implements CriarContaUseCase {

    private final ContaRepositoryPort contaRepository;
    private final FornecedorRepositoryPort fornecedorRepository;

    @Override
    public UUID criar(Command command) {
        if (!fornecedorRepository.existePorId(command.fornecedorId())) {
            throw new RecursoNaoEncontradoException(
                "Fornecedor não encontrado: " + command.fornecedorId());
        }
        Conta conta = new Conta(
            command.fornecedorId(),
            Valor.de(command.valor()),
            command.descricao(),
            command.dataVencimento()
        );
        contaRepository.salvar(conta);
        return conta.getId();
    }
}
