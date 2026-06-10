package com.contaspagar.application.usecase;

import com.contaspagar.application.port.in.CriarFornecedorUseCase;
import com.contaspagar.application.port.out.FornecedorRepositoryPort;
import com.contaspagar.domain.model.Fornecedor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class CriarFornecedorUseCaseImpl implements CriarFornecedorUseCase {

    private final FornecedorRepositoryPort fornecedorRepository;

    @Override
    public UUID criar(Command command) {
        Fornecedor fornecedor = new Fornecedor(command.nome());
        fornecedorRepository.salvar(fornecedor);
        return fornecedor.getId();
    }
}
