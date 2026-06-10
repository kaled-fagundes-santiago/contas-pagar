package com.contaspagar.application.usecase;

import com.contaspagar.application.exception.RecursoNaoEncontradoException;
import com.contaspagar.application.port.in.PagarContaUseCase;
import com.contaspagar.application.port.out.ContaRepositoryPort;
import com.contaspagar.domain.model.Conta;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class PagarContaUseCaseImpl implements PagarContaUseCase {

    private final ContaRepositoryPort contaRepository;

    @Override
    public void pagar(Command command) {
        Conta conta = contaRepository.buscarPorId(command.id())
            .orElseThrow(() -> new RecursoNaoEncontradoException(
                "Conta não encontrada: " + command.id()));
        conta.pagar(command.dataPagamento());
        contaRepository.salvar(conta);
    }
}
