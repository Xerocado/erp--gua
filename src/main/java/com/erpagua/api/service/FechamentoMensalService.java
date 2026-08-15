package com.erpagua.api.service;

import com.erpagua.api.dto.FechamentoMensalRequestDTO;
import com.erpagua.api.dto.FechamentoMensalResponseDTO;
import com.erpagua.api.dto.RegistrarPagamentoRequestDTO;
import com.erpagua.api.entity.Cliente;
import com.erpagua.api.entity.Entrega;
import com.erpagua.api.entity.FechamentoMensal;
import com.erpagua.api.entity.StatusPagamento;
import com.erpagua.api.exception.ClienteNaoEncontradoException;
import com.erpagua.api.exception.FechamentoMensalNaoEncontradoException;
import com.erpagua.api.exception.RegraNegocioException;
import com.erpagua.api.repository.ClienteRepository;
import com.erpagua.api.repository.EntregaRepository;
import com.erpagua.api.repository.FechamentoMensalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Camada de regras de negócio para consolidação mensal de entregas
 * (fechamento) e controle de pagamento (contas a receber).
 */
@Service
public class FechamentoMensalService {

    private final FechamentoMensalRepository fechamentoMensalRepository;
    private final EntregaRepository entregaRepository;
    private final ClienteRepository clienteRepository;

    public FechamentoMensalService(
            FechamentoMensalRepository fechamentoMensalRepository,
            EntregaRepository entregaRepository,
            ClienteRepository clienteRepository
    ) {
        this.fechamentoMensalRepository = fechamentoMensalRepository;
        this.entregaRepository = entregaRepository;
        this.clienteRepository = clienteRepository;
    }

    /**
     * Consolida as entregas pendentes de um cliente em um período de
     * referência, gerando um {@link FechamentoMensal}.
     *
     * A operação envolve múltiplas escritas (um insert de fechamento
     * seguido de N updates de entrega) e por isso é anotada com
     * {@code @Transactional}: qualquer falha durante o processo
     * provoca rollback de todas as alterações já realizadas na
     * transação, evitando um fechamento parcialmente consolidado.
     */
    @Transactional
    public FechamentoMensalResponseDTO fechar(FechamentoMensalRequestDTO dto) {
        Cliente cliente = clienteRepository.findById(dto.getClienteId())
                .orElseThrow(() -> new ClienteNaoEncontradoException(dto.getClienteId()));

        boolean jaFechado = fechamentoMensalRepository.existsByClienteIdAndMesReferenciaAndAnoReferencia(
                dto.getClienteId(), dto.getMesReferencia(), dto.getAnoReferencia()
        );
        if (jaFechado) {
            throw new RegraNegocioException(
                    "Já existe um fechamento para este cliente no período " + dto.getMesReferencia() + "/" + dto.getAnoReferencia()
            );
        }

        List<Entrega> pendentesDoPeriodo = entregaRepository
                .findByClienteIdAndFechamentoMensalIsNull(dto.getClienteId())
                .stream()
                .filter(e -> pertenceAoPeriodo(e.getDataEntrega(), dto.getMesReferencia(), dto.getAnoReferencia()))
                .toList();

        if (pendentesDoPeriodo.isEmpty()) {
            throw new RegraNegocioException(
                    "Nenhuma entrega pendente encontrada para o período " + dto.getMesReferencia() + "/" + dto.getAnoReferencia()
            );
        }

        BigDecimal valorTotal = pendentesDoPeriodo.stream()
                .map(Entrega::getValorUnitario)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        FechamentoMensal fechamento = FechamentoMensal.builder()
                .cliente(cliente)
                .mesReferencia(dto.getMesReferencia())
                .anoReferencia(dto.getAnoReferencia())
                .quantidadeEntregas(pendentesDoPeriodo.size())
                .valorTotal(valorTotal)
                .build();

        FechamentoMensal fechamentoSalvo = fechamentoMensalRepository.save(fechamento);

        // Vincula cada entrega pendente ao fechamento recém-criado.
        // Caso uma entrega viole alguma constraint inesperada aqui,
        // o @Transactional garante o rollback do insert do fechamento
        // realizado acima.
        for (Entrega entrega : pendentesDoPeriodo) {
            entrega.setFechamentoMensal(fechamentoSalvo);
            entregaRepository.save(entrega);
        }

        return paraResponseDTO(fechamentoSalvo, pendentesDoPeriodo);
    }

    @Transactional(readOnly = true)
    public List<FechamentoMensalResponseDTO> listarPorCliente(UUID clienteId) {
        if (!clienteRepository.existsById(clienteId)) {
            throw new ClienteNaoEncontradoException(clienteId);
        }

        return fechamentoMensalRepository.findByClienteId(clienteId)
                .stream()
                .map(f -> paraResponseDTO(f, f.getEntregas()))
                .toList();
    }

    /**
     * Marca um fechamento como pago. Fechamentos já pagos não podem
     * ser pagos novamente, evitando o registro duplicado do mesmo
     * recebimento.
     */
    @Transactional
    public FechamentoMensalResponseDTO registrarPagamento(UUID fechamentoId, RegistrarPagamentoRequestDTO dto) {
        FechamentoMensal fechamento = fechamentoMensalRepository.findById(fechamentoId)
                .orElseThrow(() -> new FechamentoMensalNaoEncontradoException(fechamentoId));

        if (fechamento.getStatusPagamento() == StatusPagamento.PAGO) {
            throw new RegraNegocioException("Este fechamento já está marcado como pago.");
        }

        fechamento.setStatusPagamento(StatusPagamento.PAGO);
        fechamento.setDataPagamento(LocalDateTime.now());
        fechamento.setFormaPagamento(dto.getFormaPagamento());

        FechamentoMensal salvo = fechamentoMensalRepository.save(fechamento);
        return paraResponseDTO(salvo, salvo.getEntregas());
    }

    /**
     * Retorna a visão consolidada de contas a receber: todos os
     * fechamentos com pagamento pendente, de todos os clientes.
     * Diferencia-se de {@link #listarPorCliente} por não filtrar por
     * um cliente específico.
     */
    @Transactional(readOnly = true)
    public List<FechamentoMensalResponseDTO> listarContasAReceber() {
        return fechamentoMensalRepository.findByStatusPagamento(StatusPagamento.PENDENTE)
                .stream()
                .map(f -> paraResponseDTO(f, f.getEntregas()))
                .toList();
    }

    private boolean pertenceAoPeriodo(LocalDate data, int mes, int ano) {
        return data.getMonthValue() == mes && data.getYear() == ano;
    }

    private FechamentoMensalResponseDTO paraResponseDTO(FechamentoMensal fechamento, List<Entrega> entregas) {
        List<LocalDate> datas = entregas.stream()
                .map(Entrega::getDataEntrega)
                .sorted()
                .toList();

        return FechamentoMensalResponseDTO.builder()
                .id(fechamento.getId())
                .clienteId(fechamento.getCliente().getId())
                .clienteNome(fechamento.getCliente().getNomeOuRazaoSocial())
                .mesReferencia(fechamento.getMesReferencia())
                .anoReferencia(fechamento.getAnoReferencia())
                .quantidadeEntregas(fechamento.getQuantidadeEntregas())
                .valorTotal(fechamento.getValorTotal())
                .dataFechamento(fechamento.getDataFechamento())
                .statusPagamento(fechamento.getStatusPagamento())
                .dataPagamento(fechamento.getDataPagamento())
                .formaPagamento(fechamento.getFormaPagamento())
                .datasEntregas(datas)
                .build();
    }
}
