package com.erpagua.api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Payload de entrada para registro de uma entrega individual.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EntregaRequestDTO {

    @NotNull(message = "Cliente é obrigatório")
    private UUID clienteId;

    @NotNull(message = "Data da entrega é obrigatória")
    @PastOrPresent(message = "Data da entrega não pode ser no futuro")
    private LocalDate dataEntrega;

    /**
     * Campo opcional: quando omitido, o serviço utiliza o valor
     * padrão de entrega cadastrado no cliente. Deve ser informado
     * apenas quando a entrega tem um valor diferente do padrão.
     */
    @PositiveOrZero(message = "Valor não pode ser negativo")
    private BigDecimal valorUnitario;

    private String observacao;
}
