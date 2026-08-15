package com.erpagua.api.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/**
 * Payload de entrada para a consolidação (fechamento) das entregas
 * pendentes de um cliente em um período de referência.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FechamentoMensalRequestDTO {

    @NotNull(message = "Cliente é obrigatório")
    private UUID clienteId;

    @NotNull(message = "Mês de referência é obrigatório")
    @Min(value = 1, message = "Mês deve ser entre 1 e 12")
    @Max(value = 12, message = "Mês deve ser entre 1 e 12")
    private Integer mesReferencia;

    @NotNull(message = "Ano de referência é obrigatório")
    @Min(value = 2020, message = "Ano inválido")
    private Integer anoReferencia;
}
