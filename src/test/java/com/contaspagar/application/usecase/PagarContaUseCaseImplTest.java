package com.contaspagar.application.usecase;

import com.contaspagar.application.exception.RecursoNaoEncontradoException;
import com.contaspagar.application.port.in.PagarContaUseCase.Command;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PagarContaUseCaseImplTest {

    @Mock ContaRepositoryPort contaRepository;
    @InjectMocks PagarContaUseCaseImpl useCase;

    private Conta contaPendente() {
        return new Conta(UUID.randomUUID(), Valor.de(new BigDecimal("100.00")),
            "desc", LocalDate.now().plusDays(5));
    }

    @Test
    void devePagarContaPendente() {
        Conta conta = contaPendente();
        when(contaRepository.buscarPorId(conta.getId())).thenReturn(Optional.of(conta));

        useCase.pagar(new Command(conta.getId(), LocalDate.now()));

        assertThat(conta.getSituacao()).isEqualTo(SituacaoConta.PAGO);
        verify(contaRepository).salvar(conta);
    }

    @Test
    void deveLancarExcecaoSeContaNaoEncontrada() {
        UUID id = UUID.randomUUID();
        when(contaRepository.buscarPorId(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.pagar(new Command(id, LocalDate.now())))
            .isInstanceOf(RecursoNaoEncontradoException.class);
    }

    @Test
    void deveLancarExcecaoAoPagarContaJaPaga() {
        Conta conta = contaPendente();
        conta.pagar(LocalDate.now());
        when(contaRepository.buscarPorId(conta.getId())).thenReturn(Optional.of(conta));

        assertThatThrownBy(() -> useCase.pagar(new Command(conta.getId(), LocalDate.now())))
            .isInstanceOf(TransicaoInvalidaException.class);
    }
}
