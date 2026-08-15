package com.erpagua.api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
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
 * Representa uma entrega de água a um cliente em uma data específica.
 * É criada sem vínculo a um fechamento ({@code fechamentoMensal = null})
 * e passa a referenciar um {@link FechamentoMensal} quando o período é
 * consolidado em uma cobrança.
 */
@Entity
@Table(name = "entrega")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Entrega {

    @Id
    private UUID id;

    /**
     * Carregamento preguiçoso (LAZY): o Hibernate só consulta os dados
     * do cliente quando {@code getCliente()} é efetivamente chamado,
     * evitando consultas desnecessárias ao listar entregas em lote.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @Column(name = "data_entrega", nullable = false)
    private LocalDate dataEntrega;

    /**
     * Valor cobrado por esta entrega específica. Preenchido a partir
     * de {@code Cliente#valorPadraoEntrega} no momento do registro,
     * podendo ser sobrescrito pontualmente.
     */
    @Column(name = "valor_unitario", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorUnitario;

    private String observacao;

    /**
     * Nula enquanto a entrega ainda não entrou em nenhum fechamento
     * mensal. Depois de fechada, aponta para o FechamentoMensal
     * correspondente e não deve mais ser alterada.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fechamento_mensal_id")
    private FechamentoMensal fechamentoMensal;

    @Column(name = "data_registro", nullable = false, updatable = false)
    private LocalDateTime dataRegistro;

    @PrePersist
    public void prePersist() {
        if (this.id == null) {
            this.id = UUID.randomUUID();
        }
        this.dataRegistro = LocalDateTime.now();
    }
}
