package com.erpagua.api.dto;

import com.erpagua.api.entity.TipoPessoa;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Payload de saída retornado pela API ao consultar um cliente.
 * Inclui campos ausentes do request ({@code id}, {@code ativo},
 * {@code dataCadastro}) por serem gerados e controlados pelo servidor.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClienteResponseDTO {

    private UUID id;
    private TipoPessoa tipoPessoa;
    private String nomeOuRazaoSocial;
    private String nomeFantasia;
    private String cpf;
    private String cnpj;
    private String email;
    private String telefone;
    private EnderecoDTO endereco;
    private String observacoes;
    private java.math.BigDecimal valorPadraoEntrega;
    private boolean ativo;
    private LocalDateTime dataCadastro;
}
