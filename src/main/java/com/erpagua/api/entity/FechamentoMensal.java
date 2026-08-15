package com.erpagua.api.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Consolida as entregas de um cliente em um período mensal, gerando
 * um valor total de cobrança. Este registro é a base para a futura
 * emissão de NF-e e para o controle de contas a receber.
 *
 * A constraint única sobre (cliente_id, mes_referencia, ano_referencia)
 * garante, em nível de banco de dados, que um mesmo cliente não possa
 * ter dois fechamentos para o mesmo período.
 */
@Entity
@Table(
        name = "fechamento_mensal",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_fechamento_cliente_mes_ano",
                columnNames = {"cliente_id", "mes_referencia", "ano_referencia"}
        )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FechamentoMensal {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @Column(name = "mes_referencia", nullable = false)
    private int mesReferencia; // 1 a 12

    @Column(name = "ano_referencia", nullable = false)
    private int anoReferencia;

    @Column(name = "quantidade_entregas", nullable = false)
    private int quantidadeEntregas;

    @Column(name = "valor_total", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorTotal;

    @Column(name = "data_fechamento", nullable = false, updatable = false)
    private LocalDateTime dataFechamento;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_pagamento", nullable = false)
    private StatusPagamento statusPagamento;

    @Column(name = "data_pagamento")
    private LocalDateTime dataPagamento;

    @Column(name = "forma_pagamento")
    private String formaPagamento;

    /**
     * Lado inverso do relacionamento: a chave estrangeira reside na
     * tabela {@code entrega} ({@code mappedBy = "fechamentoMensal"}).
     * Esta coleção apenas permite a navegação em memória de
     * FechamentoMensal para suas entregas; não gera coluna adicional
     * no banco de dados.
     */
    @OneToMany(mappedBy = "fechamentoMensal", cascade = CascadeType.PERSIST)
    private List<Entrega> entregas;

    @PrePersist
    public void prePersist() {
        if (this.id == null) {
            this.id = UUID.randomUUID();
        }
        this.dataFechamento = LocalDateTime.now();
        if (this.statusPagamento == null) {
            this.statusPagamento = StatusPagamento.PENDENTE;
        }
    }
}
