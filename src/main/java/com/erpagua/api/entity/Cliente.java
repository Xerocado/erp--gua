package com.erpagua.api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Representa um cliente da empresa (Pessoa Física ou Jurídica).
 * Usa um único tipo com o campo {@code tipoPessoa} para diferenciar
 * PF de PJ, em vez de herança JPA, mantendo o modelo simples para o
 * volume e a complexidade atuais do domínio.
 */
@Entity
@Table(name = "cliente")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Cliente {

    @Id
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoPessoa tipoPessoa;

    @Column(name = "nome_ou_razao_social", nullable = false)
    private String nomeOuRazaoSocial;

    @Column(name = "nome_fantasia")
    private String nomeFantasia;

    @Column(unique = true)
    private String cpf;

    @Column(unique = true)
    private String cnpj;

    private String email;

    private String telefone;

    @Embedded
    private Endereco endereco;

    @Column(columnDefinition = "TEXT")
    private String observacoes;

    /**
     * Valor cobrado por entrega para este cliente. Usado como valor
     * padrão ao registrar uma nova {@link Entrega}, podendo ser
     * sobrescrito pontualmente em uma entrega específica.
     */
    @Column(name = "valor_padrao_entrega", precision = 10, scale = 2)
    private BigDecimal valorPadraoEntrega;

    @Column(nullable = false)
    private boolean ativo;

    @Column(name = "data_cadastro", nullable = false, updatable = false)
    private LocalDateTime dataCadastro;

    /**
     * Callback do JPA executado antes do primeiro INSERT. Garante que
     * todo cliente novo é persistido com UUID, status ativo e data de
     * cadastro preenchidos, independentemente de quem chama o método.
     */
    @jakarta.persistence.PrePersist
    public void prePersist() {
        if (this.id == null) {
            this.id = UUID.randomUUID();
        }
        this.dataCadastro = LocalDateTime.now();
        this.ativo = true;
    }
}
