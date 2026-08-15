package com.erpagua.api.controller;

import com.erpagua.api.dto.FechamentoMensalRequestDTO;
import com.erpagua.api.dto.FechamentoMensalResponseDTO;
import com.erpagua.api.dto.RegistrarPagamentoRequestDTO;
import com.erpagua.api.service.FechamentoMensalService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Endpoints REST para consolidação mensal de entregas (fechamento) e
 * controle de pagamento.
 */
@RestController
@RequestMapping("/api/fechamentos")
public class FechamentoMensalController {

    private final FechamentoMensalService fechamentoMensalService;

    public FechamentoMensalController(FechamentoMensalService fechamentoMensalService) {
        this.fechamentoMensalService = fechamentoMensalService;
    }

    @PostMapping
    public ResponseEntity<FechamentoMensalResponseDTO> fechar(@Valid @RequestBody FechamentoMensalRequestDTO dto) {
        FechamentoMensalResponseDTO fechamento = fechamentoMensalService.fechar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(fechamento);
    }

    @GetMapping
    public ResponseEntity<List<FechamentoMensalResponseDTO>> listarPorCliente(@RequestParam UUID clienteId) {
        return ResponseEntity.ok(fechamentoMensalService.listarPorCliente(clienteId));
    }

    /**
     * Registra o pagamento de um fechamento. Utiliza PATCH por
     * alterar apenas o status de pagamento, não o fechamento inteiro.
     */
    @PatchMapping("/{id}/pagar")
    public ResponseEntity<FechamentoMensalResponseDTO> registrarPagamento(
            @PathVariable UUID id,
            @Valid @RequestBody RegistrarPagamentoRequestDTO dto
    ) {
        return ResponseEntity.ok(fechamentoMensalService.registrarPagamento(id, dto));
    }

    /**
     * Retorna a visão consolidada de contas a receber: todos os
     * fechamentos com pagamento pendente, de todos os clientes.
     */
    @GetMapping("/contas-a-receber")
    public ResponseEntity<List<FechamentoMensalResponseDTO>> listarContasAReceber() {
        return ResponseEntity.ok(fechamentoMensalService.listarContasAReceber());
    }
}
