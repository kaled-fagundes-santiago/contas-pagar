package com.contaspagar.application.usecase;

import com.contaspagar.application.exception.RecursoNaoEncontradoException;
import com.contaspagar.application.port.out.ContaRepositoryPort;
import com.contaspagar.application.port.out.FornecedorRepositoryPort;
import com.contaspagar.domain.model.Conta;
import com.contaspagar.domain.model.Fornecedor;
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
class BuscarContaUseCaseImplTest {

    @Mock ContaRepositoryPort contaRepository;
    @Mock FornecedorRepositoryPort fornecedorRepository;
    @InjectMocks BuscarContaUseCaseImpl useCase;

    @Test
    void deveRetornarContaComNomeFornecedor() {
        Fornecedor fornecedor = new Fornecedor("Tech Supplies");
        Conta conta = new Conta(fornecedor.getId(), Valor.de(new BigDecimal("750.00")),
            "Equipamentos TI", LocalDate.now().plusDays(20));

        when(contaRepository.buscarPorId(conta.getId())).thenReturn(Optional.of(conta));
        when(fornecedorRepository.buscarPorId(fornecedor.getId())).thenReturn(Optional.of(fornecedor));

        var detalhe = useCase.buscar(conta.getId());

        assertThat(detalhe.id()).isEqualTo(conta.getId());
        assertThat(detalhe.nomeFornecedor()).isEqualTo("Tech Supplies");
        assertThat(detalhe.valor()).isEqualByComparingTo("750.00");
    }

    @Test
    void deveLancarExcecaoSeContaNaoEncontrada() {
        UUID id = UUID.randomUUID();
        when(contaRepository.buscarPorId(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.buscar(id))
            .isInstanceOf(RecursoNaoEncontradoException.class);
    }

    @Test
    void deveTolereFornecedorRemovido() {
        Conta conta = new Conta(UUID.randomUUID(), Valor.de(BigDecimal.TEN),
            "desc", LocalDate.now().plusDays(1));

        when(contaRepository.buscarPorId(conta.getId())).thenReturn(Optional.of(conta));
        when(fornecedorRepository.buscarPorId(conta.getFornecedorId())).thenReturn(Optional.empty());

        var detalhe = useCase.buscar(conta.getId());

        assertThat(detalhe.nomeFornecedor()).isEqualTo("(fornecedor removido)");
    }
}
