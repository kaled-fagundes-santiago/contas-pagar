package com.contaspagar.application.usecase;

import com.contaspagar.application.exception.RecursoNaoEncontradoException;
import com.contaspagar.application.port.out.FornecedorRepositoryPort;
import com.contaspagar.domain.model.Fornecedor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BuscarFornecedorUseCaseImplTest {

    @Mock FornecedorRepositoryPort fornecedorRepository;
    @InjectMocks BuscarFornecedorUseCaseImpl useCase;

    @Test
    void deveRetornarFornecedorQuandoEncontrado() {
        Fornecedor fornecedor = new Fornecedor("Gráfica Express");
        when(fornecedorRepository.buscarPorId(fornecedor.getId()))
            .thenReturn(Optional.of(fornecedor));

        var detalhe = useCase.buscar(fornecedor.getId());

        assertThat(detalhe.id()).isEqualTo(fornecedor.getId());
        assertThat(detalhe.nome()).isEqualTo("Gráfica Express");
    }

    @Test
    void deveLancarExcecaoQuandoNaoEncontrado() {
        UUID id = UUID.randomUUID();
        when(fornecedorRepository.buscarPorId(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.buscar(id))
            .isInstanceOf(RecursoNaoEncontradoException.class);
    }
}
