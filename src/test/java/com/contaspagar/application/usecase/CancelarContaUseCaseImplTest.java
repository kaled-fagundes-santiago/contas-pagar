package com.contaspagar.application.usecase;

import com.contaspagar.application.exception.RecursoNaoEncontradoException;
import com.contaspagar.application.port.out.ContaRepositoryPort;
import com.contaspagar.domain.enums.SituacaoConta;
import com.contaspagar.domain.exception.TransicaoInvalidaException;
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
class CancelarContaUseCaseImplTest {

    @Mock ContaRepositoryPort contaRepository;
    @InjectMocks CancelarContaUseCaseImpl useCase;

    private Conta contaPendente() {
        return new Conta(UUID.randomUUID(), Valor.de(new BigDecimal("100.00")),
            "desc", LocalDate.now().plusDays(5));
    }

    @Test
    void deveCancelarContaPendente() {
        Conta conta = contaPendente();
        when(contaRepository.buscarPorId(conta.getId())).thenReturn(Optional.of(conta));

        useCase.cancelar(conta.getId());

        assertThat(conta.getSituacao()).isEqualTo(SituacaoConta.CANCELADO);
        verify(contaRepository).salvar(conta);
    }

    @Test
    void deveLancarExcecaoSeContaNaoEncontrada() {
        UUID id = UUID.randomUUID();
        when(contaRepository.buscarPorId(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.cancelar(id))
            .isInstanceOf(RecursoNaoEncontradoException.class);
        verify(contaRepository, never()).salvar(any());
    }

    @Test
    void deveLancarExcecaoAoCancelarContaJaPaga() {
        Conta conta = contaPendente();
        conta.pagar(LocalDate.now());
        when(contaRepository.buscarPorId(conta.getId())).thenReturn(Optional.of(conta));

        assertThatThrownBy(() -> useCase.cancelar(conta.getId()))
            .isInstanceOf(TransicaoInvalidaException.class);
    }
}
