package com.contaspagar.application.usecase;

import com.contaspagar.application.port.in.RelatorioTotalPagoUseCase.Query;
import com.contaspagar.application.port.out.ContaRepositoryPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RelatorioTotalPagoUseCaseImplTest {

    @Mock ContaRepositoryPort contaRepository;
    @InjectMocks RelatorioTotalPagoUseCaseImpl useCase;

    @Test
    void deveRetornarTotalPagoNoPeriodo() {
        LocalDate inicio = LocalDate.of(2026, 1, 1);
        LocalDate fim = LocalDate.of(2026, 1, 31);
        when(contaRepository.totalPagoPorPeriodo(inicio, fim))
            .thenReturn(new BigDecimal("1500.00"));

        BigDecimal total = useCase.calcular(new Query(inicio, fim));

        assertThat(total).isEqualByComparingTo("1500.00");
    }

    @Test
    void deveRetornarZeroQuandoNenhumPagamento() {
        LocalDate inicio = LocalDate.of(2026, 6, 1);
        LocalDate fim = LocalDate.of(2026, 6, 30);
        when(contaRepository.totalPagoPorPeriodo(inicio, fim))
            .thenReturn(BigDecimal.ZERO);

        BigDecimal total = useCase.calcular(new Query(inicio, fim));

        assertThat(total).isEqualByComparingTo(BigDecimal.ZERO);
    }
}
