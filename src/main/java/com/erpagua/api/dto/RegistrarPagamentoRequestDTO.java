package com.erpagua.api.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Payload de entrada para registrar o pagamento de um fechamento mensal.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RegistrarPagamentoRequestDTO {

    @NotBlank(message = "Forma de pagamento é obrigatória")
    private String formaPagamento; // Ex.: "Pix", "Dinheiro", "Transferência"
}
