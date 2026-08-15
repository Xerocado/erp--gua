package com.erpagua.api.controller;

import com.erpagua.api.dto.ClienteRequestDTO;
import com.erpagua.api.dto.ClienteResponseDTO;
import com.erpagua.api.service.ClienteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Endpoints REST para o cadastro de clientes.
 */
@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    /**
     * {@code @Valid} dispara as validações do Bean Validation
     * declaradas no DTO antes da execução do método; em caso de
     * falha, a requisição é interceptada pelo
     * {@code GlobalExceptionHandler} sem chegar ao corpo do método.
     */
    @PostMapping
    public ResponseEntity<ClienteResponseDTO> criar(@Valid @RequestBody ClienteRequestDTO dto) {
        ClienteResponseDTO criado = clienteService.criar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(criado);
    }

    /**
     * Busca um cliente pelo identificador.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ClienteResponseDTO> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(clienteService.buscarPorId(id));
    }

    /**
     * Lista os clientes ativos.
     */
    @GetMapping
    public ResponseEntity<List<ClienteResponseDTO>> listar() {
        return ResponseEntity.ok(clienteService.listarAtivos());
    }

    /**
     * Atualiza os dados de um cliente existente.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ClienteResponseDTO> atualizar(
            @PathVariable UUID id,
            @Valid @RequestBody ClienteRequestDTO dto
    ) {
        return ResponseEntity.ok(clienteService.atualizar(id, dto));
    }

    /**
     * Inativa um cliente (soft delete). Retorna 204 No Content, já
     * que não há corpo de resposta a devolver.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> inativar(@PathVariable UUID id) {
        clienteService.inativar(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Reativa um cliente previamente inativado. Utiliza PATCH, e não
     * PUT, por alterar apenas parte do estado do recurso (o campo
     * {@code ativo}), sem substituí-lo por completo.
     */
    @PatchMapping("/{id}/ativar")
    public ResponseEntity<Void> ativar(@PathVariable UUID id) {
        clienteService.ativar(id);
        return ResponseEntity.noContent().build();
    }
}
