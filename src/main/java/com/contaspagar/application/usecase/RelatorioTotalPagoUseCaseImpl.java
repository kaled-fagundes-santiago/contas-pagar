package com.contaspagar.application.usecase;

import com.contaspagar.application.port.in.RelatorioTotalPagoUseCase;
import com.contaspagar.application.port.out.ContaRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class RelatorioTotalPagoUseCaseImpl implements RelatorioTotalPagoUseCase {

    private final ContaRepositoryPort contaRepository;

    @Override
    public BigDecimal calcular(Query query) {
        return contaRepository.totalPagoPorPeriodo(query.dataInicio(), query.dataFim());
    }
}
