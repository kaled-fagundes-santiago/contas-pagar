package com.contaspagar.application.usecase;

import com.contaspagar.application.port.in.CriarFornecedorUseCase.Command;
import com.contaspagar.application.port.out.FornecedorRepositoryPort;
import com.contaspagar.domain.exception.DomainException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CriarFornecedorUseCaseImplTest {

    @Mock FornecedorRepositoryPort fornecedorRepository;
    @InjectMocks CriarFornecedorUseCaseImpl useCase;

    @Test
    void deveCriarFornecedorERetornarId() {
        UUID id = useCase.criar(new Command("Distribuidora ABC"));

        assertThat(id).isNotNull();
        verify(fornecedorRepository).salvar(argThat(f -> f.getNome().equals("Distribuidora ABC")));
    }

    @Test
    void deveRejeitarNomeEmBrancoNoDominio() {
        assertThatThrownBy(() -> useCase.criar(new Command("   ")))
            .isInstanceOf(DomainException.class);
        verify(fornecedorRepository, never()).salvar(any());
    }

    @Test
    void deveCadaFornecedorTerIdUnico() {
        ArgumentCaptor<com.contaspagar.domain.model.Fornecedor> captor =
            ArgumentCaptor.forClass(com.contaspagar.domain.model.Fornecedor.class);

        useCase.criar(new Command("Empresa A"));
        useCase.criar(new Command("Empresa B"));

        verify(fornecedorRepository, times(2)).salvar(captor.capture());
        var ids = captor.getAllValues().stream().map(f -> f.getId()).toList();
        assertThat(ids.get(0)).isNotEqualTo(ids.get(1));
    }
}
