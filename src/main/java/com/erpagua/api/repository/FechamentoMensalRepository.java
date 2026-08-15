package com.erpagua.api.repository;

import com.erpagua.api.entity.FechamentoMensal;
import com.erpagua.api.entity.StatusPagamento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/**
 * Repositório de acesso a dados para {@link FechamentoMensal}.
 */
public interface FechamentoMensalRepository extends JpaRepository<FechamentoMensal, UUID> {

    boolean existsByClienteIdAndMesReferenciaAndAnoReferencia(UUID clienteId, int mesReferencia, int anoReferencia);

    List<FechamentoMensal> findByClienteId(UUID clienteId);

    /**
     * Base da visão de contas a receber: fechamentos filtrados por
     * status de pagamento, de todos os clientes.
     */
    List<FechamentoMensal> findByStatusPagamento(StatusPagamento statusPagamento);
}
