package com.erpagua.api.service;

import com.erpagua.api.dto.EntregaRequestDTO;
import com.erpagua.api.dto.EntregaResponseDTO;
import com.erpagua.api.entity.Cliente;
import com.erpagua.api.entity.Endereco;
import com.erpagua.api.entity.Entrega;
import com.erpagua.api.entity.TipoPessoa;
import com.erpagua.api.exception.ClienteNaoEncontradoException;
import com.erpagua.api.exception.RegraNegocioException;
import com.erpagua.api.repository.ClienteRepository;
import com.erpagua.api.repository.EntregaRepository;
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
class EntregaServiceTest {

    private static final UUID CLIENTE_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID ENTREGA_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private static final BigDecimal VALOR_PADRAO = new BigDecimal("15.00");
    private static final LocalDate DATA_ENTREGA = LocalDate.of(2026, 7, 10);

    @Mock
    private EntregaRepository entregaRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @InjectMocks
    private EntregaService entregaService;

    @Test
    void deveRegistrarEntregaComValorInformado_quandoRequestPossuiValorUnitario() {
        Cliente cliente = cliente(VALOR_PADRAO);
        EntregaRequestDTO dto = request(new BigDecimal("20.00"));

        when(clienteRepository.findById(CLIENTE_ID)).thenReturn(Optional.of(cliente));
        when(entregaRepository.save(any(Entrega.class))).thenAnswer(invocation -> salvarEntrega(invocation.getArgument(0)));

        EntregaResponseDTO response = entregaService.registrar(dto);

        assertThat(response.getId()).isNotNull();
        assertThat(response.getClienteId()).isEqualTo(CLIENTE_ID);
        assertThat(response.getClienteNome()).isEqualTo(cliente.getNomeOuRazaoSocial());
        assertThat(response.getValorUnitario()).isEqualByComparingTo("20.00");
        assertThat(response.isFechada()).isFalse();
    }

    @Test
    void deveRegistrarEntregaComValorPadrao_quandoRequestNaoInformaValorUnitario() {
        Cliente cliente = cliente(VALOR_PADRAO);
        EntregaRequestDTO dto = request(null);

        when(clienteRepository.findById(CLIENTE_ID)).thenReturn(Optional.of(cliente));
        when(entregaRepository.save(any(Entrega.class))).thenAnswer(invocation -> salvarEntrega(invocation.getArgument(0)));

        EntregaResponseDTO response = entregaService.registrar(dto);

        assertThat(response.getValorUnitario()).isEqualByComparingTo(VALOR_PADRAO);
        assertThat(response.getDataEntrega()).isEqualTo(DATA_ENTREGA);
    }

    @Test
    void deveLancarExcecao_quandoRequestEClienteNaoPossuemValorDefinido() {
        Cliente cliente = cliente(null);
        EntregaRequestDTO dto = request(null);

        when(clienteRepository.findById(CLIENTE_ID)).thenReturn(Optional.of(cliente));

        assertThatThrownBy(() -> entregaService.registrar(dto))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessage("Nenhum valor informado para a entrega, e o cliente não possui valor padrão cadastrado.");

        verify(entregaRepository, never()).save(any(Entrega.class));
    }

    @Test
    void deveLancarExcecao_quandoClienteNaoExisteAoRegistrarEntrega() {
        EntregaRequestDTO dto = request(new BigDecimal("20.00"));

        when(clienteRepository.findById(CLIENTE_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> entregaService.registrar(dto))
                .isInstanceOf(ClienteNaoEncontradoException.class)
                .hasMessage("Cliente não encontrado com id: " + CLIENTE_ID);

        verify(entregaRepository, never()).save(any(Entrega.class));
    }

    @Test
    void deveListarPendentes_quandoClienteExiste() {
        Cliente cliente = cliente(VALOR_PADRAO);
        Entrega primeira = entrega(UUID.fromString("33333333-3333-3333-3333-333333333333"), cliente, new BigDecimal("15.00"));
        Entrega segunda = entrega(UUID.fromString("44444444-4444-4444-4444-444444444444"), cliente, new BigDecimal("18.00"));

        when(clienteRepository.existsById(CLIENTE_ID)).thenReturn(true);
        when(entregaRepository.findByClienteIdAndFechamentoMensalIsNull(CLIENTE_ID)).thenReturn(List.of(primeira, segunda));

        List<EntregaResponseDTO> response = entregaService.listarPendentes(CLIENTE_ID);

        assertThat(response).hasSize(2);
        assertThat(response)
                .extracting(EntregaResponseDTO::isFechada)
                .containsOnly(false);
        assertThat(response)
                .extracting(EntregaResponseDTO::getClienteId)
                .containsOnly(CLIENTE_ID);
    }

    @Test
    void deveLancarExcecao_quandoListarPendentesParaClienteInexistente() {
        when(clienteRepository.existsById(CLIENTE_ID)).thenReturn(false);

        assertThatThrownBy(() -> entregaService.listarPendentes(CLIENTE_ID))
                .isInstanceOf(ClienteNaoEncontradoException.class)
                .hasMessage("Cliente não encontrado com id: " + CLIENTE_ID);

        verify(entregaRepository, never()).findByClienteIdAndFechamentoMensalIsNull(CLIENTE_ID);
    }

    private EntregaRequestDTO request(BigDecimal valorUnitario) {
        return new EntregaRequestDTO(CLIENTE_ID, DATA_ENTREGA, valorUnitario, "Entrega regular");
    }

    private Cliente cliente(BigDecimal valorPadraoEntrega) {
        return Cliente.builder()
                .id(CLIENTE_ID)
                .tipoPessoa(TipoPessoa.FISICA)
                .nomeOuRazaoSocial("Cliente Pessoa Fisica")
                .cpf("12345678901")
                .email("cliente@example.com")
                .telefone("21999999999")
                .endereco(new Endereco("Rua Central", "100", "Centro", "Rio de Janeiro", "RJ", "20000000"))
                .valorPadraoEntrega(valorPadraoEntrega)
                .ativo(true)
                .dataCadastro(LocalDateTime.of(2026, 1, 10, 9, 0))
                .build();
    }

    private Entrega entrega(UUID id, Cliente cliente, BigDecimal valorUnitario) {
        return Entrega.builder()
                .id(id)
                .cliente(cliente)
                .dataEntrega(DATA_ENTREGA)
                .valorUnitario(valorUnitario)
                .observacao("Entrega regular")
                .dataRegistro(LocalDateTime.of(2026, 7, 10, 8, 30))
                .build();
    }

    private Entrega salvarEntrega(Entrega entrega) {
        if (entrega.getId() == null) {
            entrega.setId(ENTREGA_ID);
        }
        if (entrega.getDataRegistro() == null) {
            entrega.setDataRegistro(LocalDateTime.of(2026, 7, 10, 8, 30));
        }
        return entrega;
    }
}
