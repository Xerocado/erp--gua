package com.erpagua.api.service;

import com.erpagua.api.dto.ClienteRequestDTO;
import com.erpagua.api.dto.ClienteResponseDTO;
import com.erpagua.api.dto.EnderecoDTO;
import com.erpagua.api.entity.Cliente;
import com.erpagua.api.entity.Endereco;
import com.erpagua.api.entity.TipoPessoa;
import com.erpagua.api.exception.ClienteNaoEncontradoException;
import com.erpagua.api.exception.RegraNegocioException;
import com.erpagua.api.repository.ClienteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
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
class ClienteServiceTest {

    private static final UUID CLIENTE_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final String CPF = "12345678901";
    private static final String CNPJ = "12345678000199";
    private static final BigDecimal VALOR_PADRAO = new BigDecimal("15.50");

    @Mock
    private ClienteRepository clienteRepository;

    @InjectMocks
    private ClienteService clienteService;

    @Test
    void deveCriarClientePessoaFisica_quandoDadosValidos() {
        ClienteRequestDTO dto = requestPessoaFisica(CPF);

        when(clienteRepository.findByCpf(CPF)).thenReturn(Optional.empty());
        when(clienteRepository.save(any(Cliente.class))).thenAnswer(invocation -> salvarComPrePersist(invocation.getArgument(0)));

        ClienteResponseDTO response = clienteService.criar(dto);

        assertThat(response.getId()).isNotNull();
        assertThat(response.getTipoPessoa()).isEqualTo(TipoPessoa.FISICA);
        assertThat(response.getCpf()).isEqualTo(CPF);
        assertThat(response.isAtivo()).isTrue();
        assertThat(response.getValorPadraoEntrega()).isEqualByComparingTo(VALOR_PADRAO);
    }

    @Test
    void deveCriarClientePessoaJuridica_quandoDadosValidos() {
        ClienteRequestDTO dto = requestPessoaJuridica(CNPJ);

        when(clienteRepository.findByCnpj(CNPJ)).thenReturn(Optional.empty());
        when(clienteRepository.save(any(Cliente.class))).thenAnswer(invocation -> salvarComPrePersist(invocation.getArgument(0)));

        ClienteResponseDTO response = clienteService.criar(dto);

        assertThat(response.getId()).isNotNull();
        assertThat(response.getTipoPessoa()).isEqualTo(TipoPessoa.JURIDICA);
        assertThat(response.getCnpj()).isEqualTo(CNPJ);
        assertThat(response.isAtivo()).isTrue();
    }

    @Test
    void deveLancarExcecao_quandoCpfAusenteParaPessoaFisica() {
        ClienteRequestDTO dto = requestPessoaFisica(null);

        assertThatThrownBy(() -> clienteService.criar(dto))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessage("CPF é obrigatório para Pessoa Física.");

        verify(clienteRepository, never()).save(any(Cliente.class));
    }

    @Test
    void deveLancarExcecao_quandoCnpjAusenteParaPessoaJuridica() {
        ClienteRequestDTO dto = requestPessoaJuridica(null);

        assertThatThrownBy(() -> clienteService.criar(dto))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessage("CNPJ é obrigatório para Pessoa Jurídica.");

        verify(clienteRepository, never()).save(any(Cliente.class));
    }

    @Test
    void deveLancarExcecao_quandoCpfJaCadastradoNaCriacao() {
        ClienteRequestDTO dto = requestPessoaFisica(CPF);
        Cliente duplicado = clientePessoaFisica(UUID.fromString("22222222-2222-2222-2222-222222222222"), CPF);

        when(clienteRepository.findByCpf(CPF)).thenReturn(Optional.of(duplicado));

        assertThatThrownBy(() -> clienteService.criar(dto))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessage("Já existe um cliente cadastrado com este CPF.");

        verify(clienteRepository, never()).save(any(Cliente.class));
    }

    @Test
    void deveLancarExcecao_quandoCnpjJaCadastradoNaCriacao() {
        ClienteRequestDTO dto = requestPessoaJuridica(CNPJ);
        Cliente duplicado = clientePessoaJuridica(UUID.fromString("33333333-3333-3333-3333-333333333333"), CNPJ);

        when(clienteRepository.findByCnpj(CNPJ)).thenReturn(Optional.of(duplicado));

        assertThatThrownBy(() -> clienteService.criar(dto))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessage("Já existe um cliente cadastrado com este CNPJ.");

        verify(clienteRepository, never()).save(any(Cliente.class));
    }

    @Test
    void deveBuscarClientePorId_quandoClienteExiste() {
        Cliente cliente = clientePessoaFisica(CLIENTE_ID, CPF);

        when(clienteRepository.findById(CLIENTE_ID)).thenReturn(Optional.of(cliente));

        ClienteResponseDTO response = clienteService.buscarPorId(CLIENTE_ID);

        assertThat(response.getId()).isEqualTo(CLIENTE_ID);
        assertThat(response.getNomeOuRazaoSocial()).isEqualTo(cliente.getNomeOuRazaoSocial());
        assertThat(response.getEndereco().getCidade()).isEqualTo(cliente.getEndereco().getCidade());
    }

    @Test
    void deveLancarExcecao_quandoBuscarClienteInexistente() {
        when(clienteRepository.findById(CLIENTE_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clienteService.buscarPorId(CLIENTE_ID))
                .isInstanceOf(ClienteNaoEncontradoException.class)
                .hasMessage("Cliente não encontrado com id: " + CLIENTE_ID);
    }

    @Test
    void deveListarClientesAtivos_quandoExistiremClientesAtivos() {
        Cliente primeiro = clientePessoaFisica(CLIENTE_ID, CPF);
        Cliente segundo = clientePessoaJuridica(UUID.fromString("44444444-4444-4444-4444-444444444444"), CNPJ);

        when(clienteRepository.findByAtivoTrue()).thenReturn(List.of(primeiro, segundo));

        List<ClienteResponseDTO> response = clienteService.listarAtivos();

        assertThat(response)
                .hasSize(2)
                .extracting(ClienteResponseDTO::isAtivo)
                .containsOnly(true);
    }

    @Test
    void deveAtualizarCliente_quandoClienteExisteEDocumentoPertenceAoProprioCliente() {
        Cliente existente = clientePessoaFisica(CLIENTE_ID, CPF);
        ClienteRequestDTO dto = requestPessoaFisica(CPF);
        dto.setNomeOuRazaoSocial("Cliente Atualizado");
        dto.setValorPadraoEntrega(new BigDecimal("22.00"));

        when(clienteRepository.findById(CLIENTE_ID)).thenReturn(Optional.of(existente));
        when(clienteRepository.findByCpf(CPF)).thenReturn(Optional.of(existente));
        when(clienteRepository.save(existente)).thenReturn(existente);

        ClienteResponseDTO response = clienteService.atualizar(CLIENTE_ID, dto);

        assertThat(response.getId()).isEqualTo(CLIENTE_ID);
        assertThat(response.getNomeOuRazaoSocial()).isEqualTo("Cliente Atualizado");
        assertThat(response.getValorPadraoEntrega()).isEqualByComparingTo("22.00");
        verify(clienteRepository).save(existente);
    }

    @Test
    void deveLancarExcecao_quandoAtualizarClienteInexistente() {
        ClienteRequestDTO dto = requestPessoaFisica(CPF);

        when(clienteRepository.findById(CLIENTE_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clienteService.atualizar(CLIENTE_ID, dto))
                .isInstanceOf(ClienteNaoEncontradoException.class)
                .hasMessage("Cliente não encontrado com id: " + CLIENTE_ID);

        verify(clienteRepository, never()).save(any(Cliente.class));
    }

    @Test
    void deveInativarCliente_quandoClienteExiste() {
        Cliente cliente = clientePessoaFisica(CLIENTE_ID, CPF);

        when(clienteRepository.findById(CLIENTE_ID)).thenReturn(Optional.of(cliente));
        when(clienteRepository.save(cliente)).thenReturn(cliente);

        clienteService.inativar(CLIENTE_ID);

        assertThat(cliente.isAtivo()).isFalse();
        verify(clienteRepository).save(cliente);
    }

    @Test
    void deveLancarExcecao_quandoInativarClienteInexistente() {
        when(clienteRepository.findById(CLIENTE_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clienteService.inativar(CLIENTE_ID))
                .isInstanceOf(ClienteNaoEncontradoException.class)
                .hasMessage("Cliente não encontrado com id: " + CLIENTE_ID);

        verify(clienteRepository, never()).save(any(Cliente.class));
    }

    @Test
    void deveAtivarCliente_quandoClienteExiste() {
        Cliente cliente = clientePessoaFisica(CLIENTE_ID, CPF);
        cliente.setAtivo(false);

        when(clienteRepository.findById(CLIENTE_ID)).thenReturn(Optional.of(cliente));
        when(clienteRepository.save(cliente)).thenReturn(cliente);

        clienteService.ativar(CLIENTE_ID);

        assertThat(cliente.isAtivo()).isTrue();
        verify(clienteRepository).save(cliente);
    }

    @Test
    void deveLancarExcecao_quandoAtivarClienteInexistente() {
        when(clienteRepository.findById(CLIENTE_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clienteService.ativar(CLIENTE_ID))
                .isInstanceOf(ClienteNaoEncontradoException.class)
                .hasMessage("Cliente não encontrado com id: " + CLIENTE_ID);

        verify(clienteRepository, never()).save(any(Cliente.class));
    }

    private ClienteRequestDTO requestPessoaFisica(String cpf) {
        return new ClienteRequestDTO(
                TipoPessoa.FISICA,
                "Cliente Pessoa Fisica",
                null,
                cpf,
                null,
                "cliente.pf@example.com",
                "21999999999",
                enderecoDTO(),
                "Observacao",
                VALOR_PADRAO
        );
    }

    private ClienteRequestDTO requestPessoaJuridica(String cnpj) {
        return new ClienteRequestDTO(
                TipoPessoa.JURIDICA,
                "Cliente Pessoa Juridica LTDA",
                "Cliente PJ",
                null,
                cnpj,
                "cliente.pj@example.com",
                "21888888888",
                enderecoDTO(),
                "Observacao",
                VALOR_PADRAO
        );
    }

    private EnderecoDTO enderecoDTO() {
        return new EnderecoDTO("Rua Central", "100", "Centro", "Rio de Janeiro", "RJ", "20000000");
    }

    private Endereco enderecoEntity() {
        return new Endereco("Rua Central", "100", "Centro", "Rio de Janeiro", "RJ", "20000000");
    }

    private Cliente clientePessoaFisica(UUID id, String cpf) {
        return Cliente.builder()
                .id(id)
                .tipoPessoa(TipoPessoa.FISICA)
                .nomeOuRazaoSocial("Cliente Pessoa Fisica")
                .cpf(cpf)
                .email("cliente.pf@example.com")
                .telefone("21999999999")
                .endereco(enderecoEntity())
                .observacoes("Observacao")
                .valorPadraoEntrega(VALOR_PADRAO)
                .ativo(true)
                .dataCadastro(LocalDateTime.of(2026, 1, 10, 9, 0))
                .build();
    }

    private Cliente clientePessoaJuridica(UUID id, String cnpj) {
        return Cliente.builder()
                .id(id)
                .tipoPessoa(TipoPessoa.JURIDICA)
                .nomeOuRazaoSocial("Cliente Pessoa Juridica LTDA")
                .nomeFantasia("Cliente PJ")
                .cnpj(cnpj)
                .email("cliente.pj@example.com")
                .telefone("21888888888")
                .endereco(enderecoEntity())
                .observacoes("Observacao")
                .valorPadraoEntrega(VALOR_PADRAO)
                .ativo(true)
                .dataCadastro(LocalDateTime.of(2026, 1, 11, 9, 0))
                .build();
    }

    private Cliente salvarComPrePersist(Cliente cliente) {
        cliente.prePersist();
        return cliente;
    }
}
