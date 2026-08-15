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
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

/**
 * Camada de regras de negócio para o cadastro de clientes: validação
 * de documento por tipo de pessoa, checagem de duplicidade e
 * conversão entre entidade e DTOs.
 */
@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;

    /**
     * Injeção de dependência via construtor, em vez de {@code @Autowired}
     * em campo: torna explícitas as dependências da classe, facilita a
     * criação de testes unitários com mocks e permite que o campo seja
     * declarado {@code final}.
     */
    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    public ClienteResponseDTO criar(ClienteRequestDTO dto) {
        validarDocumentoPorTipoPessoa(dto);
        validarDuplicidade(dto.getCpf(), dto.getCnpj(), null);

        Cliente cliente = paraEntity(dto);
        Cliente salvo = clienteRepository.save(cliente);

        return paraResponseDTO(salvo);
    }

    public ClienteResponseDTO buscarPorId(UUID id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new ClienteNaoEncontradoException(id));
        return paraResponseDTO(cliente);
    }

    public List<ClienteResponseDTO> listarAtivos() {
        return clienteRepository.findByAtivoTrue()
                .stream()
                .map(this::paraResponseDTO)
                .toList();
    }

    public ClienteResponseDTO atualizar(UUID id, ClienteRequestDTO dto) {
        Cliente existente = clienteRepository.findById(id)
                .orElseThrow(() -> new ClienteNaoEncontradoException(id));

        validarDocumentoPorTipoPessoa(dto);
        validarDuplicidade(dto.getCpf(), dto.getCnpj(), id);

        atualizarCamposDaEntity(existente, dto);
        Cliente atualizado = clienteRepository.save(existente);

        return paraResponseDTO(atualizado);
    }

    public void inativar(UUID id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new ClienteNaoEncontradoException(id));
        cliente.setAtivo(false);
        clienteRepository.save(cliente);
    }

    public void ativar(UUID id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new ClienteNaoEncontradoException(id));
        cliente.setAtivo(true);
        clienteRepository.save(cliente);
    }

    // ---------- Regras de negócio ----------

    private void validarDocumentoPorTipoPessoa(ClienteRequestDTO dto) {
        if (dto.getTipoPessoa() == TipoPessoa.FISICA) {
            if (dto.getCpf() == null || dto.getCpf().isBlank()) {
                throw new RegraNegocioException("CPF é obrigatório para Pessoa Física.");
            }
        }

        if (dto.getTipoPessoa() == TipoPessoa.JURIDICA) {
            if (dto.getCnpj() == null || dto.getCnpj().isBlank()) {
                throw new RegraNegocioException("CNPJ é obrigatório para Pessoa Jurídica.");
            }
        }
        // Esta validação verifica apenas presença/ausência do
        // documento. Validação de formato e dígito verificador de
        // CPF/CNPJ é uma melhoria futura, a ser unificada com as
        // regras exigidas pela integração fiscal.
    }

    private void validarDuplicidade(String cpf, String cnpj, UUID idAtual) {
        if (cpf != null && !cpf.isBlank()) {
            clienteRepository.findByCpf(cpf)
                    .filter(c -> !c.getId().equals(idAtual))
                    .ifPresent(c -> {
                        throw new RegraNegocioException("Já existe um cliente cadastrado com este CPF.");
                    });
        }

        if (cnpj != null && !cnpj.isBlank()) {
            clienteRepository.findByCnpj(cnpj)
                    .filter(c -> !c.getId().equals(idAtual))
                    .ifPresent(c -> {
                        throw new RegraNegocioException("Já existe um cliente cadastrado com este CNPJ.");
                    });
        }
    }

    // ---------- Conversões manuais Entity <-> DTO ----------

    private Cliente paraEntity(ClienteRequestDTO dto) {
        Endereco endereco = new Endereco(
                dto.getEndereco().getLogradouro(),
                dto.getEndereco().getNumero(),
                dto.getEndereco().getBairro(),
                dto.getEndereco().getCidade(),
                dto.getEndereco().getEstado(),
                dto.getEndereco().getCep()
        );

        return Cliente.builder()
                .tipoPessoa(dto.getTipoPessoa())
                .nomeOuRazaoSocial(dto.getNomeOuRazaoSocial())
                .nomeFantasia(dto.getNomeFantasia())
                .cpf(dto.getCpf())
                .cnpj(dto.getCnpj())
                .email(dto.getEmail())
                .telefone(dto.getTelefone())
                .endereco(endereco)
                .observacoes(dto.getObservacoes())
                .valorPadraoEntrega(dto.getValorPadraoEntrega())
                .build();
    }

    private void atualizarCamposDaEntity(Cliente cliente, ClienteRequestDTO dto) {
        cliente.setTipoPessoa(dto.getTipoPessoa());
        cliente.setNomeOuRazaoSocial(dto.getNomeOuRazaoSocial());
        cliente.setNomeFantasia(dto.getNomeFantasia());
        cliente.setCpf(dto.getCpf());
        cliente.setCnpj(dto.getCnpj());
        cliente.setEmail(dto.getEmail());
        cliente.setTelefone(dto.getTelefone());
        cliente.setObservacoes(dto.getObservacoes());
        cliente.setValorPadraoEntrega(dto.getValorPadraoEntrega());
        cliente.setEndereco(new Endereco(
                dto.getEndereco().getLogradouro(),
                dto.getEndereco().getNumero(),
                dto.getEndereco().getBairro(),
                dto.getEndereco().getCidade(),
                dto.getEndereco().getEstado(),
                dto.getEndereco().getCep()
        ));
    }

    private ClienteResponseDTO paraResponseDTO(Cliente cliente) {
        EnderecoDTO enderecoDTO = new EnderecoDTO(
                cliente.getEndereco().getLogradouro(),
                cliente.getEndereco().getNumero(),
                cliente.getEndereco().getBairro(),
                cliente.getEndereco().getCidade(),
                cliente.getEndereco().getEstado(),
                cliente.getEndereco().getCep()
        );

        return ClienteResponseDTO.builder()
                .id(cliente.getId())
                .tipoPessoa(cliente.getTipoPessoa())
                .nomeOuRazaoSocial(cliente.getNomeOuRazaoSocial())
                .nomeFantasia(cliente.getNomeFantasia())
                .cpf(cliente.getCpf())
                .cnpj(cliente.getCnpj())
                .email(cliente.getEmail())
                .telefone(cliente.getTelefone())
                .endereco(enderecoDTO)
                .observacoes(cliente.getObservacoes())
                .valorPadraoEntrega(cliente.getValorPadraoEntrega())
                .ativo(cliente.isAtivo())
                .dataCadastro(cliente.getDataCadastro())
                .build();
    }
}
