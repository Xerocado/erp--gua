package com.erpagua.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Payload de saída retornado pela API para uma entrega.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EntregaResponseDTO {

    private UUID id;
    private UUID clienteId;
    private String clienteNome;
    private LocalDate dataEntrega;
    private BigDecimal valorUnitario;
    private String observacao;

    /**
     * Indica se a entrega já foi vinculada a um fechamento mensal;
     * entregas fechadas não devem mais ser alteradas ou excluídas.
     */
    private boolean fechada;

    private LocalDateTime dataRegistro;
}
