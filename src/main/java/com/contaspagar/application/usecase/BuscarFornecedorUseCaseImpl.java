package com.contaspagar.application.usecase;

import com.contaspagar.application.exception.RecursoNaoEncontradoException;
import com.contaspagar.application.port.in.BuscarFornecedorUseCase;
import com.contaspagar.application.port.out.FornecedorRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class BuscarFornecedorUseCaseImpl implements BuscarFornecedorUseCase {

    private final FornecedorRepositoryPort fornecedorRepository;

    @Override
    public FornecedorDetalhe buscar(UUID id) {
        return fornecedorRepository.buscarPorId(id)
            .map(f -> new FornecedorDetalhe(f.getId(), f.getNome()))
            .orElseThrow(() -> new RecursoNaoEncontradoException(
                "Fornecedor não encontrado: " + id));
    }
}
