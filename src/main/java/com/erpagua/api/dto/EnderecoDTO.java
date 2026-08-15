package com.erpagua.api.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Endereço utilizado em {@link ClienteRequestDTO} e
 * {@link ClienteResponseDTO}. Embora possua os mesmos campos da
 * entidade {@code Endereco}, trata-se de um tipo distinto: um é o
 * contrato público da API, o outro é a estrutura interna de persistência.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EnderecoDTO {

    @NotBlank(message = "Logradouro é obrigatório")
    private String logradouro;

    @NotBlank(message = "Número é obrigatório")
    private String numero;

    @NotBlank(message = "Bairro é obrigatório")
    private String bairro;

    @NotBlank(message = "Cidade é obrigatória")
    private String cidade;

    @NotBlank(message = "Estado (UF) é obrigatório")
    private String estado;

    @NotBlank(message = "CEP é obrigatório")
    private String cep;
}
