package com.erpagua.api.repository;

import com.erpagua.api.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repositório de acesso a dados para {@link Cliente}.
 *
 * Além dos métodos padrão herdados de {@code JpaRepository}
 * (save, findById, findAll, deleteById, existsById), declara Query
 * Methods - métodos cuja implementação é gerada automaticamente pelo
 * Spring Data JPA a partir da convenção de nomes (ex: {@code findByCpf}
 * gera {@code SELECT * FROM cliente WHERE cpf = ?}), sem necessidade
 * de escrever SQL manualmente.
 */
public interface ClienteRepository extends JpaRepository<Cliente, UUID> {

    Optional<Cliente> findByCpf(String cpf);

    Optional<Cliente> findByCnpj(String cnpj);

    boolean existsByCpf(String cpf);

    boolean existsByCnpj(String cnpj);

    List<Cliente> findByAtivoTrue();
}
