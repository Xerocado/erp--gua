package com.erpagua.api.service;

import com.erpagua.api.dto.EntregaRequestDTO;
import com.erpagua.api.dto.EntregaResponseDTO;
import com.erpagua.api.entity.Cliente;
import com.erpagua.api.entity.Entrega;
import com.erpagua.api.exception.ClienteNaoEncontradoException;
import com.erpagua.api.exception.RegraNegocioException;
import com.erpagua.api.repository.ClienteRepository;
import com.erpagua.api.repository.EntregaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Camada de regras de negócio para o registro de entregas de água.
 */
@Service
public class EntregaService {

    private final EntregaRepository entregaRepository;
    private final ClienteRepository clienteRepository;

    public EntregaService(EntregaRepository entregaRepository, ClienteRepository clienteRepository) {
        this.entregaRepository = entregaRepository;
        this.clienteRepository = clienteRepository;
    }

    public EntregaResponseDTO registrar(EntregaRequestDTO dto) {
        Cliente cliente = clienteRepository.findById(dto.getClienteId())
                .orElseThrow(() -> new ClienteNaoEncontradoException(dto.getClienteId()));

        BigDecimal valor = definirValorUnitario(dto, cliente);

        Entrega entrega = Entrega.builder()
                .cliente(cliente)
                .dataEntrega(dto.getDataEntrega())
                .valorUnitario(valor)
                .observacao(dto.getObservacao())
                .build();

        Entrega salva = entregaRepository.save(entrega);

        return paraResponseDTO(salva);
    }

    /**
     * {@code @Transactional(readOnly = true)} mantém a sessão do
     * Hibernate aberta durante todo o método, permitindo o acesso à
     * associação {@code Entrega.cliente} (carregada via
     * {@code FetchType.LAZY}) na conversão para DTO, sem lançar
     * {@code LazyInitializationException}.
     */
    @Transactional(readOnly = true)
    public List<EntregaResponseDTO> listarPendentes(UUID clienteId) {
        if (!clienteRepository.existsById(clienteId)) {
            throw new ClienteNaoEncontradoException(clienteId);
        }

        return entregaRepository.findByClienteIdAndFechamentoMensalIsNull(clienteId)
                .stream()
                .map(this::paraResponseDTO)
                .toList();
    }

    /**
     * Resolve o valor unitário da entrega: usa o valor informado na
     * requisição quando presente, ou o valor padrão cadastrado no
     * cliente como alternativa. A ausência de ambos é tratada como
     * violação de regra de negócio, impedindo o registro de uma
     * entrega sem preço definido.
     */
    private BigDecimal definirValorUnitario(EntregaRequestDTO dto, Cliente cliente) {
        if (dto.getValorUnitario() != null) {
            return dto.getValorUnitario();
        }
        if (cliente.getValorPadraoEntrega() != null) {
            return cliente.getValorPadraoEntrega();
        }
        throw new RegraNegocioException(
                "Nenhum valor informado para a entrega, e o cliente não possui valor padrão cadastrado."
        );
    }

    private EntregaResponseDTO paraResponseDTO(Entrega entrega) {
        return EntregaResponseDTO.builder()
                .id(entrega.getId())
                .clienteId(entrega.getCliente().getId())
                .clienteNome(entrega.getCliente().getNomeOuRazaoSocial())
                .dataEntrega(entrega.getDataEntrega())
                .valorUnitario(entrega.getValorUnitario())
                .observacao(entrega.getObservacao())
                .fechada(entrega.getFechamentoMensal() != null)
                .dataRegistro(entrega.getDataRegistro())
                .build();
    }
}
