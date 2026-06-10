package com.contaspagar.application.usecase;

import com.contaspagar.application.exception.RecursoNaoEncontradoException;
import com.contaspagar.application.port.in.CancelarContaUseCase;
import com.contaspagar.application.port.out.ContaRepositoryPort;
import com.contaspagar.domain.model.Conta;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class CancelarContaUseCaseImpl implements CancelarContaUseCase {

    private final ContaRepositoryPort contaRepository;

    @Override
    public void cancelar(UUID id) {
        Conta conta = contaRepository.buscarPorId(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException(
                "Conta não encontrada: " + id));
        conta.cancelar();
        contaRepository.salvar(conta);
    }
}
