package com.erpagua.api.repository;

import com.erpagua.api.entity.Entrega;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/**
 * Repositório de acesso a dados para {@link Entrega}.
 */
public interface EntregaRepository extends JpaRepository<Entrega, UUID> {

    /**
     * Busca as entregas de um cliente ainda não vinculadas a nenhum
     * fechamento mensal ({@code fechamentoMensal IS NULL}) - a base
     * para o cálculo do fechamento do período.
     */
    List<Entrega> findByClienteIdAndFechamentoMensalIsNull(UUID clienteId);
}
