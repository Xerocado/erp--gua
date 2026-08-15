package com.erpagua.api.dto;

import com.erpagua.api.entity.TipoPessoa;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Payload de entrada para criação e atualização de cliente.
 * Não inclui {@code id}, {@code ativo} ou {@code dataCadastro} -
 * campos controlados pelo servidor, não pelo cliente da API.
 *
 * Os campos {@code cpf} e {@code cnpj} não possuem {@code @NotBlank}
 * porque sua obrigatoriedade depende de {@code tipoPessoa}, uma regra
 * condicional que o Bean Validation não expressa de forma nativa.
 * Essa validação é feita em {@code ClienteService}.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ClienteRequestDTO {

    @NotNull(message = "Tipo de pessoa é obrigatório (FISICA ou JURIDICA)")
    private TipoPessoa tipoPessoa;

    @NotBlank(message = "Nome (ou razão social) é obrigatório")
    private String nomeOuRazaoSocial;

    private String nomeFantasia;

    private String cpf;

    private String cnpj;

    @Email(message = "E-mail inválido")
    private String email;

    private String telefone;

    @NotNull(message = "Endereço é obrigatório")
    @Valid
    private EnderecoDTO endereco;

    private String observacoes;

    @PositiveOrZero(message = "Valor padrão de entrega não pode ser negativo")
    private BigDecimal valorPadraoEntrega;
}
