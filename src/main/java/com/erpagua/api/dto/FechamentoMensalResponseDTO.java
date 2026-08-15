package com.erpagua.api.dto;

import com.erpagua.api.entity.StatusPagamento;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Payload de saída retornado pela API para um fechamento mensal.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FechamentoMensalResponseDTO {

    private UUID id;
    private UUID clienteId;
    private String clienteNome;
    private int mesReferencia;
    private int anoReferencia;
    private int quantidadeEntregas;
    private BigDecimal valorTotal;
    private LocalDateTime dataFechamento;

    private StatusPagamento statusPagamento;
    private LocalDateTime dataPagamento;
    private String formaPagamento;

    /**
     * Datas das entregas que compõem este fechamento. Corresponde à
     * informação exibida no campo de informações complementares da
     * NF-e ("REFERENTE AOS DIAS: 02, 04, 06...").
     */
    private List<LocalDate> datasEntregas;
}
