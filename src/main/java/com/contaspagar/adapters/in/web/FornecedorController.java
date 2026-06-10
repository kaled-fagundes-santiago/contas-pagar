package com.contaspagar.adapters.in.web;

import com.contaspagar.adapters.in.web.dto.CriarFornecedorRequest;
import com.contaspagar.adapters.in.web.dto.FornecedorResponse;
import com.contaspagar.application.port.in.BuscarFornecedorUseCase;
import com.contaspagar.application.port.in.CriarFornecedorUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/fornecedores")
@RequiredArgsConstructor
@Tag(name = "Fornecedores")
public class FornecedorController {

    private final CriarFornecedorUseCase criarFornecedorUseCase;
    private final BuscarFornecedorUseCase buscarFornecedorUseCase;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Criar fornecedor")
    public FornecedorResponse criar(@Valid @RequestBody CriarFornecedorRequest request) {
        UUID id = criarFornecedorUseCase.criar(new CriarFornecedorUseCase.Command(request.nome()));
        return new FornecedorResponse(id, request.nome());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar fornecedor por ID")
    public FornecedorResponse buscar(@PathVariable UUID id) {
        var detalhe = buscarFornecedorUseCase.buscar(id);
        return new FornecedorResponse(detalhe.id(), detalhe.nome());
    }
}
