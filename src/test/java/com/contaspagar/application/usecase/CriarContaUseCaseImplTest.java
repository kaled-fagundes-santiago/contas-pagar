package com.contaspagar.application.usecase;

import com.contaspagar.application.exception.RecursoNaoEncontradoException;
import com.contaspagar.application.port.in.CriarContaUseCase.Command;
import com.contaspagar.application.port.out.ContaRepositoryPort;
import com.contaspagar.application.port.out.FornecedorRepositoryPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CriarContaUseCaseImplTest {

    @Mock ContaRepositoryPort contaRepository;
    @Mock FornecedorRepositoryPort fornecedorRepository;
    @InjectMocks CriarContaUseCaseImpl useCase;

    @Test
    void deveCriarContaQuandoFornecedorExiste() {
        UUID fornecedorId = UUID.randomUUID();
        when(fornecedorRepository.existePorId(fornecedorId)).thenReturn(true);
        doNothing().when(contaRepository).salvar(any());

        UUID id = useCase.criar(new Command(fornecedorId, new BigDecimal("200.00"),
            "Nota fiscal 123", LocalDate.now().plusDays(30)));

        assertThat(id).isNotNull();
        verify(contaRepository).salvar(any());
    }

    @Test
    void deveLancarExcecaoQuandoFornecedorNaoExiste() {
        UUID fornecedorId = UUID.randomUUID();
        when(fornecedorRepository.existePorId(fornecedorId)).thenReturn(false);

        assertThatThrownBy(() -> useCase.criar(new Command(fornecedorId,
            new BigDecimal("200.00"), "desc", LocalDate.now())))
            .isInstanceOf(RecursoNaoEncontradoException.class);

        verify(contaRepository, never()).salvar(any());
    }
}
