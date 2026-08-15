package com.erpagua.api.controller;

import com.erpagua.api.dto.EntregaRequestDTO;
import com.erpagua.api.dto.EntregaResponseDTO;
import com.erpagua.api.service.EntregaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Endpoints REST para registro e consulta de entregas.
 */
@RestController
@RequestMapping("/api/entregas")
public class EntregaController {

    private final EntregaService entregaService;

    public EntregaController(EntregaService entregaService) {
        this.entregaService = entregaService;
    }

    @PostMapping
    public ResponseEntity<EntregaResponseDTO> registrar(@Valid @RequestBody EntregaRequestDTO dto) {
        EntregaResponseDTO criada = entregaService.registrar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(criada);
    }

    /**
     * Lista as entregas de um cliente que ainda não foram vinculadas
     * a um fechamento mensal.
     */
    @GetMapping("/pendentes")
    public ResponseEntity<List<EntregaResponseDTO>> listarPendentes(@RequestParam UUID clienteId) {
        return ResponseEntity.ok(entregaService.listarPendentes(clienteId));
    }
}
