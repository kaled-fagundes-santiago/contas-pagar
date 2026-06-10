package com.contaspagar.application.usecase;

import com.contaspagar.application.exception.RecursoNaoEncontradoException;
import com.contaspagar.application.port.in.AtualizarContaUseCase.Command;
import com.contaspagar.application.port.out.ContaRepositoryPort;
import com.contaspagar.application.port.out.FornecedorRepositoryPort;
import com.contaspagar.domain.exception.DomainException;
import com.contaspagar.domain.model.Conta;
import com.contaspagar.domain.model.Valor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AtualizarContaUseCaseImplTest {

    @Mock ContaRepositoryPort contaRepository;
    @Mock FornecedorRepositoryPort fornecedorRepository;
    @InjectMocks AtualizarContaUseCaseImpl useCase;

    @Test
    void deveAtualizarContaPendente() {
        Conta conta = new Conta(UUID.randomUUID(), Valor.de(new BigDecimal("100.00")),
            "original", LocalDate.now().plusDays(5));
        UUID novoFornecedorId = UUID.randomUUID();
        when(contaRepository.buscarPorId(conta.getId())).thenReturn(Optional.of(conta));
        when(fornecedorRepository.existePorId(novoFornecedorId)).thenReturn(true);

        useCase.atualizar(new Command(conta.getId(), novoFornecedorId,
            new BigDecimal("250.00"), "nova descricao", LocalDate.now().plusDays(30)));

        assertThat(conta.getDescricao()).isEqualTo("nova descricao");
        assertThat(conta.getValor().quantia()).isEqualByComparingTo("250.00");
        verify(contaRepository).salvar(conta);
    }

    @Test
    void deveLancarExcecaoSeContaJaPaga() {
        Conta conta = new Conta(UUID.randomUUID(), Valor.de(BigDecimal.TEN),
            "desc", LocalDate.now());
        conta.pagar(LocalDate.now());
        when(contaRepository.buscarPorId(conta.getId())).thenReturn(Optional.of(conta));
        when(fornecedorRepository.existePorId(any())).thenReturn(true);

        assertThatThrownBy(() -> useCase.atualizar(new Command(
            conta.getId(), UUID.randomUUID(), BigDecimal.TEN, "nova", LocalDate.now())))
            .isInstanceOf(DomainException.class);
    }

    @Test
    void deveLancarExcecaoSeFornecedorNaoExiste() {
        Conta conta = new Conta(UUID.randomUUID(), Valor.de(BigDecimal.TEN),
            "desc", LocalDate.now().plusDays(1));
        UUID novoFornecedor = UUID.randomUUID();
        when(contaRepository.buscarPorId(conta.getId())).thenReturn(Optional.of(conta));
        when(fornecedorRepository.existePorId(novoFornecedor)).thenReturn(false);

        assertThatThrownBy(() -> useCase.atualizar(new Command(
            conta.getId(), novoFornecedor, BigDecimal.TEN, "desc", LocalDate.now())))
            .isInstanceOf(RecursoNaoEncontradoException.class);
    }
}
