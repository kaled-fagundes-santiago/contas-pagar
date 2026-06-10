package com.contaspagar.adapters.in.web;

import com.contaspagar.adapters.in.web.dto.*;
import com.contaspagar.application.port.in.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/contas")
@RequiredArgsConstructor
@Tag(name = "Contas a Pagar")
public class ContaController {

    private final CriarContaUseCase criarContaUseCase;
    private final BuscarContaUseCase buscarContaUseCase;
    private final PagarContaUseCase pagarContaUseCase;
    private final CancelarContaUseCase cancelarContaUseCase;
    private final AtualizarContaUseCase atualizarContaUseCase;
    private final ListarContasUseCase listarContasUseCase;
    private final RelatorioTotalPagoUseCase relatorioTotalPagoUseCase;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Criar conta a pagar")
    public IdResponse criar(@Valid @RequestBody CriarContaRequest request) {
        UUID id = criarContaUseCase.criar(new CriarContaUseCase.Command(
            request.fornecedorId(), request.valor(), request.descricao(), request.dataVencimento()));
        return new IdResponse(id);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar conta por ID")
    public ContaResponse buscar(@PathVariable UUID id) {
        var d = buscarContaUseCase.buscar(id);
        return new ContaResponse(d.id(), d.fornecedorId(), d.nomeFornecedor(),
            d.valor(), d.descricao(), d.dataVencimento(), d.dataPagamento(), d.situacao());
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Atualizar conta a pagar")
    public void atualizar(@PathVariable UUID id, @Valid @RequestBody AtualizarContaRequest request) {
        atualizarContaUseCase.atualizar(new AtualizarContaUseCase.Command(
            id, request.fornecedorId(), request.valor(), request.descricao(), request.dataVencimento()));
    }

    @PatchMapping("/{id}/pagar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Registrar pagamento")
    public void pagar(@PathVariable UUID id, @Valid @RequestBody PagarContaRequest request) {
        pagarContaUseCase.pagar(new PagarContaUseCase.Command(id, request.dataPagamento()));
    }

    @PatchMapping("/{id}/cancelar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Cancelar conta")
    public void cancelar(@PathVariable UUID id) {
        cancelarContaUseCase.cancelar(id);
    }

    @GetMapping
    @Operation(summary = "Listar contas com paginação e filtros")
    public PaginaResponse<ContaResponse> listar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataVencimentoInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataVencimentoFim,
            @RequestParam(required = false) String descricao,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "10") int tamanho) {

        var resultado = listarContasUseCase.listar(new ListarContasUseCase.Query(
            dataVencimentoInicio, dataVencimentoFim, descricao, pagina, tamanho));

        var itens = resultado.itens().stream()
            .map(d -> new ContaResponse(d.id(), d.fornecedorId(), d.nomeFornecedor(),
                d.valor(), d.descricao(), d.dataVencimento(), d.dataPagamento(), d.situacao()))
            .toList();

        return new PaginaResponse<>(itens, resultado.totalItens(),
            resultado.totalPaginas(), resultado.paginaAtual());
    }

    @GetMapping("/relatorio/total-pago")
    @Operation(summary = "Total pago por período")
    public TotalPagoResponse totalPago(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim) {
        BigDecimal total = relatorioTotalPagoUseCase.calcular(
            new RelatorioTotalPagoUseCase.Query(dataInicio, dataFim));
        return new TotalPagoResponse(dataInicio, dataFim, total);
    }

    record IdResponse(UUID id) {}
    record TotalPagoResponse(LocalDate dataInicio, LocalDate dataFim, BigDecimal totalPago) {}
}
