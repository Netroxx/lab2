package aluguelCarros.service;

import aluguelCarros.enums.TipoAgente;
import aluguelCarros.model.Agente;
import aluguelCarros.model.Cliente;
import aluguelCarros.model.Rendimento;
import aluguelCarros.repository.AgenteRepository;
import aluguelCarros.repository.ClienteRepository;
import aluguelCarros.repository.RendimentoRepository;
import aluguelCarros.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClienteService {

    public static final int MAX_RENDIMENTOS = 3;

    private final UsuarioRepository usuarioRepository;
    private final ClienteRepository clienteRepository;
    private final AgenteRepository agenteRepository;
    private final RendimentoRepository rendimentoRepository;
    private final PasswordEncoder passwordEncoder;

    public ClienteService(UsuarioRepository usuarioRepository,
                          ClienteRepository clienteRepository,
                          AgenteRepository agenteRepository,
                          RendimentoRepository rendimentoRepository,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.clienteRepository = clienteRepository;
        this.agenteRepository = agenteRepository;
        this.rendimentoRepository = rendimentoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Cliente cadastrarCliente(String nome, String email, String senha, String telefone,
                                    String rg, String cpf, String endereco, String profissao, String cnh) {
        if (usuarioRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Já existe uma conta cadastrada com este e-mail.");
        }
        if (cpf != null && !cpf.isBlank() && clienteRepository.existsByCpf(cpf)) {
            throw new IllegalArgumentException("Já existe um cliente cadastrado com este CPF.");
        }

        Cliente cliente = new Cliente(nome, email, passwordEncoder.encode(senha), rg, cpf, endereco, profissao);
        cliente.setTelefone(telefone);
        cliente.setCnh(cnh);
        return clienteRepository.save(cliente);
    }

    @Transactional
    public Agente cadastrarAgente(String nome, String email, String senha, String telefone,
                                  String cnpj, String razaoSocial, TipoAgente tipoAgente, Double taxaJuros) {
        if (usuarioRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Já existe uma conta cadastrada com este e-mail.");
        }
        if (cnpj != null && !cnpj.isBlank() && agenteRepository.existsByCnpj(cnpj)) {
            throw new IllegalArgumentException("Já existe um agente cadastrado com este CNPJ.");
        }

        Agente agente = new Agente(
                nome,
                email,
                passwordEncoder.encode(senha),
                cnpj,
                razaoSocial != null && !razaoSocial.isBlank() ? razaoSocial : nome,
                tipoAgente != null ? tipoAgente : TipoAgente.EMPRESA,
                taxaJuros != null ? taxaJuros : 1.99
        );
        agente.setTelefone(telefone);
        return agenteRepository.save(agente);
    }

    @Transactional
    public Cliente atualizarPerfil(Cliente cliente, String nome, String telefone, String rg,
                                   String endereco, String profissao, String cnh) {
        cliente.setNome(nome);
        cliente.setTelefone(telefone);
        cliente.setRg(rg);
        cliente.setEndereco(endereco);
        cliente.setProfissao(profissao);
        cliente.setCnh(cnh);
        return clienteRepository.save(cliente);
    }

    @Transactional
    public Rendimento adicionarRendimento(Cliente cliente, String entidadeEmpregadora, String cargo, double valor) {
        long atual = rendimentoRepository.countByCliente(cliente);
        if (atual >= MAX_RENDIMENTOS) {
            throw new IllegalStateException("Limite máximo de " + MAX_RENDIMENTOS + " fontes de renda atingido.");
        }
        if (valor <= 0) {
            throw new IllegalArgumentException("O valor da renda deve ser maior que zero.");
        }
        Rendimento rendimento = new Rendimento(entidadeEmpregadora, cargo, valor, cliente);
        return rendimentoRepository.save(rendimento);
    }

    @Transactional
    public void removerRendimento(Cliente cliente, Long rendimentoId) {
        Rendimento rendimento = rendimentoRepository.findById(rendimentoId)
                .orElseThrow(() -> new IllegalArgumentException("Rendimento não encontrado."));
        if (rendimento.getCliente().getId() != cliente.getId()) {
            throw new SecurityException("Permissão negada para remover este rendimento.");
        }
        cliente.getRendimentos().removeIf(r -> r.getId() == rendimentoId);
        rendimentoRepository.delete(rendimento);
    }
}
