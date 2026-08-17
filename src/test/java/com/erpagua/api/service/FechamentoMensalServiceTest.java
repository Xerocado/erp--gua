package com.erpagua.api.service;

import com.erpagua.api.dto.FechamentoMensalRequestDTO;
import com.erpagua.api.dto.FechamentoMensalResponseDTO;
import com.erpagua.api.dto.RegistrarPagamentoRequestDTO;
import com.erpagua.api.entity.Cliente;
import com.erpagua.api.entity.Endereco;
import com.erpagua.api.entity.Entrega;
import com.erpagua.api.entity.FechamentoMensal;
import com.erpagua.api.entity.StatusPagamento;
import com.erpagua.api.entity.TipoPessoa;
import com.erpagua.api.exception.ClienteNaoEncontradoException;
import com.erpagua.api.exception.FechamentoMensalNaoEncontradoException;
import com.erpagua.api.exception.RegraNegocioException;
import com.erpagua.api.repository.ClienteRepository;
import com.erpagua.api.repository.EntregaRepository;
import com.erpagua.api.repository.FechamentoMensalRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FechamentoMensalServiceTest {

    private static final UUID CLIENTE_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID FECHAMENTO_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private static final int MES_REFERENCIA = 7;
    private static final int ANO_REFERENCIA = 2026;

    @Mock
    private FechamentoMensalRepository fechamentoMensalRepository;

    @Mock
    private EntregaRepository entregaRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @InjectMocks
    private FechamentoMensalService fechamentoMensalService;

    @Test
    void deveFecharPeriodoComValorTotalEQuantidadeCorretos_quandoExistemEntregasPendentes() {
        Cliente cliente = cliente();
        Entrega primeira = entrega(UUID.fromString("33333333-3333-3333-3333-333333333333"), cliente, LocalDate.of(2026, 7, 3), "10.00");
        Entrega segunda = entrega(UUID.fromString("44444444-4444-4444-4444-444444444444"), cliente, LocalDate.of(2026, 7, 17), "15.50");
        FechamentoMensalRequestDTO dto = requestFechamento();

        when(clienteRepository.findById(CLIENTE_ID)).thenReturn(Optional.of(cliente));
        when(fechamentoMensalRepository.existsByClienteIdAndMesReferenciaAndAnoReferencia(CLIENTE_ID, MES_REFERENCIA, ANO_REFERENCIA))
                .thenReturn(false);
        when(entregaRepository.findByClienteIdAndFechamentoMensalIsNull(CLIENTE_ID)).thenReturn(List.of(primeira, segunda));
        when(fechamentoMensalRepository.save(any(FechamentoMensal.class))).thenAnswer(invocation -> salvarFechamento(invocation.getArgument(0)));
        when(entregaRepository.save(any(Entrega.class))).thenAnswer(invocation -> invocation.getArgument(0));

        FechamentoMensalResponseDTO response = fechamentoMensalService.fechar(dto);

        assertThat(response.getId()).isEqualTo(FECHAMENTO_ID);
        assertThat(response.getClienteId()).isEqualTo(CLIENTE_ID);
        assertThat(response.getQuantidadeEntregas()).isEqualTo(2);
        assertThat(response.getValorTotal()).isEqualByComparingTo("25.50");
        assertThat(response.getStatusPagamento()).isEqualTo(StatusPagamento.PENDENTE);
        assertThat(response.getDatasEntregas()).containsExactly(LocalDate.of(2026, 7, 3), LocalDate.of(2026, 7, 17));
        assertThat(primeira.getFechamentoMensal()).isNotNull();
        assertThat(segunda.getFechamentoMensal()).isNotNull();
    }

    @Test
    void deveLancarExcecao_quandoPeriodoJaEstaFechadoParaMesmoCliente() {
        Cliente cliente = cliente();
        FechamentoMensalRequestDTO dto = requestFechamento();

        when(clienteRepository.findById(CLIENTE_ID)).thenReturn(Optional.of(cliente));
        when(fechamentoMensalRepository.existsByClienteIdAndMesReferenciaAndAnoReferencia(CLIENTE_ID, MES_REFERENCIA, ANO_REFERENCIA))
                .thenReturn(true);

        assertThatThrownBy(() -> fechamentoMensalService.fechar(dto))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessage("Já existe um fechamento para este cliente no período 7/2026");

        verify(entregaRepository, never()).findByClienteIdAndFechamentoMensalIsNull(CLIENTE_ID);
        verify(fechamentoMensalRepository, never()).save(any(FechamentoMensal.class));
    }

    @Test
    void deveLancarExcecao_quandoNaoExisteEntregaPendenteNoPeriodo() {
        Cliente cliente = cliente();
        FechamentoMensalRequestDTO dto = requestFechamento();

        when(clienteRepository.findById(CLIENTE_ID)).thenReturn(Optional.of(cliente));
        when(fechamentoMensalRepository.existsByClienteIdAndMesReferenciaAndAnoReferencia(CLIENTE_ID, MES_REFERENCIA, ANO_REFERENCIA))
                .thenReturn(false);
        when(entregaRepository.findByClienteIdAndFechamentoMensalIsNull(CLIENTE_ID)).thenReturn(List.of());

        assertThatThrownBy(() -> fechamentoMensalService.fechar(dto))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessage("Nenhuma entrega pendente encontrada para o período 7/2026");

        verify(fechamentoMensalRepository, never()).save(any(FechamentoMensal.class));
    }

    @Test
    void deveLancarExcecao_quandoClienteInexistenteAoFechar() {
        FechamentoMensalRequestDTO dto = requestFechamento();

        when(clienteRepository.findById(CLIENTE_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> fechamentoMensalService.fechar(dto))
                .isInstanceOf(ClienteNaoEncontradoException.class)
                .hasMessage("Cliente não encontrado com id: " + CLIENTE_ID);

        verify(fechamentoMensalRepository, never()).save(any(FechamentoMensal.class));
    }

    @Test
    void deveRegistrarPagamento_quandoFechamentoEstaPendente() {
        FechamentoMensal fechamento = fechamento(StatusPagamento.PENDENTE);
        RegistrarPagamentoRequestDTO dto = new RegistrarPagamentoRequestDTO("Pix");

        when(fechamentoMensalRepository.findById(FECHAMENTO_ID)).thenReturn(Optional.of(fechamento));
        when(fechamentoMensalRepository.save(fechamento)).thenReturn(fechamento);

        FechamentoMensalResponseDTO response = fechamentoMensalService.registrarPagamento(FECHAMENTO_ID, dto);

        assertThat(response.getStatusPagamento()).isEqualTo(StatusPagamento.PAGO);
        assertThat(response.getFormaPagamento()).isEqualTo("Pix");
        assertThat(response.getDataPagamento()).isNotNull();
        verify(fechamentoMensalRepository).save(fechamento);
    }

    @Test
    void deveLancarExcecao_quandoFechamentoJaEstaPago() {
        FechamentoMensal fechamento = fechamento(StatusPagamento.PAGO);
        RegistrarPagamentoRequestDTO dto = new RegistrarPagamentoRequestDTO("Pix");

        when(fechamentoMensalRepository.findById(FECHAMENTO_ID)).thenReturn(Optional.of(fechamento));

        assertThatThrownBy(() -> fechamentoMensalService.registrarPagamento(FECHAMENTO_ID, dto))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessage("Este fechamento já está marcado como pago.");

        verify(fechamentoMensalRepository, never()).save(any(FechamentoMensal.class));
    }

    @Test
    void deveLancarExcecao_quandoFechamentoInexistenteAoRegistrarPagamento() {
        RegistrarPagamentoRequestDTO dto = new RegistrarPagamentoRequestDTO("Pix");

        when(fechamentoMensalRepository.findById(FECHAMENTO_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> fechamentoMensalService.registrarPagamento(FECHAMENTO_ID, dto))
                .isInstanceOf(FechamentoMensalNaoEncontradoException.class)
                .hasMessage("Fechamento mensal não encontrado com id: " + FECHAMENTO_ID);

        verify(fechamentoMensalRepository, never()).save(any(FechamentoMensal.class));
    }

    @Test
    void deveListarContasAReceber_quandoExistemFechamentosPendentes() {
        FechamentoMensal primeiro = fechamento(StatusPagamento.PENDENTE);
        FechamentoMensal segundo = fechamento(
                UUID.fromString("55555555-5555-5555-5555-555555555555"),
                StatusPagamento.PENDENTE
        );

        when(fechamentoMensalRepository.findByStatusPagamento(StatusPagamento.PENDENTE)).thenReturn(List.of(primeiro, segundo));

        List<FechamentoMensalResponseDTO> response = fechamentoMensalService.listarContasAReceber();

        assertThat(response).hasSize(2);
        assertThat(response)
                .extracting(FechamentoMensalResponseDTO::getStatusPagamento)
                .containsOnly(StatusPagamento.PENDENTE);
    }

    private FechamentoMensalRequestDTO requestFechamento() {
        return new FechamentoMensalRequestDTO(CLIENTE_ID, MES_REFERENCIA, ANO_REFERENCIA);
    }

    private Cliente cliente() {
        return Cliente.builder()
                .id(CLIENTE_ID)
                .tipoPessoa(TipoPessoa.FISICA)
                .nomeOuRazaoSocial("Cliente Pessoa Fisica")
                .cpf("12345678901")
                .email("cliente@example.com")
                .telefone("21999999999")
                .endereco(new Endereco("Rua Central", "100", "Centro", "Rio de Janeiro", "RJ", "20000000"))
                .valorPadraoEntrega(new BigDecimal("15.00"))
                .ativo(true)
                .dataCadastro(LocalDateTime.of(2026, 1, 10, 9, 0))
                .build();
    }

    private Entrega entrega(UUID id, Cliente cliente, LocalDate dataEntrega, String valorUnitario) {
        return Entrega.builder()
                .id(id)
                .cliente(cliente)
                .dataEntrega(dataEntrega)
                .valorUnitario(new BigDecimal(valorUnitario))
                .observacao("Entrega regular")
                .dataRegistro(LocalDateTime.of(2026, 7, dataEntrega.getDayOfMonth(), 8, 30))
                .build();
    }

    private FechamentoMensal fechamento(StatusPagamento statusPagamento) {
        return fechamento(FECHAMENTO_ID, statusPagamento);
    }

    private FechamentoMensal fechamento(UUID id, StatusPagamento statusPagamento) {
        Cliente cliente = cliente();
        Entrega primeira = entrega(UUID.fromString("66666666-6666-6666-6666-666666666666"), cliente, LocalDate.of(2026, 7, 3), "10.00");
        Entrega segunda = entrega(UUID.fromString("77777777-7777-7777-7777-777777777777"), cliente, LocalDate.of(2026, 7, 17), "15.50");

        return FechamentoMensal.builder()
                .id(id)
                .cliente(cliente)
                .mesReferencia(MES_REFERENCIA)
                .anoReferencia(ANO_REFERENCIA)
                .quantidadeEntregas(2)
                .valorTotal(new BigDecimal("25.50"))
                .dataFechamento(LocalDateTime.of(2026, 8, 1, 10, 0))
                .statusPagamento(statusPagamento)
                .entregas(List.of(primeira, segunda))
                .build();
    }

    private FechamentoMensal salvarFechamento(FechamentoMensal fechamento) {
        fechamento.setId(FECHAMENTO_ID);
        fechamento.setDataFechamento(LocalDateTime.of(2026, 8, 1, 10, 0));
        if (fechamento.getStatusPagamento() == null) {
            fechamento.setStatusPagamento(StatusPagamento.PENDENTE);
        }
        return fechamento;
    }
}
