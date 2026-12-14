package aluguelCarros.config;

import aluguelCarros.enums.CategoriaAutomovel;
import aluguelCarros.enums.Status;
import aluguelCarros.enums.TipoAgente;
import aluguelCarros.model.*;
import aluguelCarros.repository.*;
import aluguelCarros.service.PedidoService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final ClienteRepository clienteRepository;
    private final AgenteRepository agenteRepository;
    private final RendimentoRepository rendimentoRepository;
    private final AutomovelRepository automovelRepository;
    private final AvaliacaoRepository avaliacaoRepository;
    private final PedidoService pedidoService;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UsuarioRepository usuarioRepository,
                      ClienteRepository clienteRepository,
                      AgenteRepository agenteRepository,
                      RendimentoRepository rendimentoRepository,
                      AutomovelRepository automovelRepository,
                      AvaliacaoRepository avaliacaoRepository,
                      PedidoService pedidoService,
                      PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.clienteRepository = clienteRepository;
        this.agenteRepository = agenteRepository;
        this.rendimentoRepository = rendimentoRepository;
        this.automovelRepository = automovelRepository;
        this.avaliacaoRepository = avaliacaoRepository;
        this.pedidoService = pedidoService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepository.count() > 0) {
            return;
        }

        String senhaPadrao = passwordEncoder.encode("123456");

        // Demo Cliente 1
        Cliente cliente1 = new Cliente(
                "Lucas Almeida",
                "cliente@autoflow.com",
                senhaPadrao,
                "MG-18.492.310",
                "123.456.789-00",
                "Av. Afonso Pena, 1500 - Centro, Belo Horizonte - MG",
                "Engenheiro de Software"
        );
        cliente1.setTelefone("(31) 99812-4401");
        cliente1.setCnh("04829173620");
        cliente1 = clienteRepository.save(cliente1);

        rendimentoRepository.save(new Rendimento("TechNova Soluções Ltda", "Engenheiro Sênior", 8500.0, cliente1));
        rendimentoRepository.save(new Rendimento("Consultoria Cloud BR", "Consultor Independente", 3200.0, cliente1));

        // Demo Cliente 2
        Cliente cliente2 = new Cliente(
                "Mariana Costa",
                "mariana@autoflow.com",
                senhaPadrao,
                "SP-41.203.981",
                "987.654.321-11",
                "Rua Augusta, 890 - Consolação, São Paulo - SP",
                "Arquiteta"
        );
        cliente2.setTelefone("(11) 98765-2210");
        cliente2.setCnh("09182736451");
        cliente2 = clienteRepository.save(cliente2);
        rendimentoRepository.save(new Rendimento("Estúdio Forma & Luz", "Sócia-Diretora", 11400.0, cliente2));

        // Demo Agente Banco
        Agente banco = new Agente(
                "Carlos Mendes (Banco CredAuto)",
                "banco@autoflow.com",
                senhaPadrao,
                "12.345.678/0001-99",
                "Banco CredAuto S.A.",
                TipoAgente.BANCO,
                1.79
        );
        banco.setTelefone("(11) 3003-8800");
        banco = agenteRepository.save(banco);

        // Demo Agente Empresa
        Agente empresa = new Agente(
                "Fernanda Rocha (AutoFlow Locadora)",
                "empresa@autoflow.com",
                senhaPadrao,
                "98.765.432/0001-10",
                "AutoFlow Mobilidade Urbana Ltda",
                TipoAgente.EMPRESA,
                2.15
        );
        empresa.setTelefone("(31) 3344-9000");
        empresa = agenteRepository.save(empresa);

        // Frota de Automóveis
        Automovel a1 = criarAuto("MAT-2026-001", 2025, "Toyota", "Corolla Altis Hybrid", "RTA4E21",
                CategoriaAutomovel.SEDAN, "Branco Pérola", "Automático CVT", "Híbrido", 249.90, 12400,
                "Sedan executivo híbrido com consumo excepcional, pacote Toyota Safety Sense e acabamento premium.");
        Automovel a2 = criarAuto("MAT-2026-002", 2025, "Jeep", "Compass Limited T270", "BHD8G90",
                CategoriaAutomovel.SUV, "Cinza Granite", "Automático 6M", "Flex Turbo", 319.00, 18200,
                "SUV médio completo com teto solar panorâmico, central multimídia 10.1\" e controle de cruzeiro adaptativo.");
        Automovel a3 = criarAuto("MAT-2026-003", 2026, "BYD", "Dolphin Plus EV", "ELC9A77",
                CategoriaAutomovel.ELETRICO, "Azul Surf", "Automático EV", "100% Elétrico", 279.00, 5100,
                "Hatch elétrico com 427 km de autonomia, recarga rápida DC e tela rotativa de 12.8 polegadas.");
        Automovel a4 = criarAuto("MAT-2026-004", 2025, "BMW", "320i M Sport", "LUX1M20",
                CategoriaAutomovel.LUXO, "Preto Safira", "Automático 8M", "Gasolina Turbo", 549.00, 9800,
                "Sedan esportivo de luxo com tração traseira, painel curvo BMW Live Cockpit e pacote aerodinâmico M.");
        Automovel a5 = criarAuto("MAT-2026-005", 2024, "Volkswagen", "Polo Highline TSI", "ECO3C45",
                CategoriaAutomovel.ECONOMICO, "Prata Sirius", "Automático 6M", "Flex Turbo", 149.90, 24600,
                "Compacto ágil e econômico com motor 1.0 TSI, painel digital Active Info Display e ar-condicionado digital.");
        Automovel a6 = criarAuto("MAT-2026-006", 2025, "Honda", "HR-V Touring", "SUV7H12",
                CategoriaAutomovel.SUV, "Vermelho Mercúrio", "Automático CVT", "Flex Turbo", 295.00, 14900,
                "SUV versátil com sistema Magic Seat, Honda Sensing completo e porta-malas com abertura elétrica.");
        Automovel a7 = criarAuto("MAT-2026-007", 2025, "Fiat", "Toro Ultra Diesel 4x4", "UTL5T88",
                CategoriaAutomovel.UTILITARIO, "Azul Jazz", "Automático 9M", "Diesel 4x4", 339.00, 21300,
                "Picape robusta com capota rígida de série, tração integral 4x4 e capacidade ideal para viagens ou trabalho.");
        Automovel a8 = criarAuto("MAT-2026-008", 2026, "Volvo", "EX30 Ultra", "VLV2E60",
                CategoriaAutomovel.ELETRICO, "Cinza Vapour", "Automático EV", "100% Elétrico", 429.00, 3200,
                "SUV compacto elétrico escandinavo com 0-100 km/h em 5.3s, Google integrado e som Harman Kardon.");

        // Avaliações iniciais
        avaliacaoRepository.save(new Avaliacao(a1, cliente1, 5, "Carro impecável, super econômico na estrada e retirada muito rápida!"));
        avaliacaoRepository.save(new Avaliacao(a1, cliente2, 5, "Silencioso, confortável e processo de contrato totalmente digital."));
        avaliacaoRepository.save(new Avaliacao(a2, cliente2, 4, "Excelente SUV para viagem em família, muito espaço interno."));
        avaliacaoRepository.save(new Avaliacao(a3, cliente1, 5, "Primeira experiência com carro elétrico e surpreendeu muito!"));
        avaliacaoRepository.save(new Avaliacao(a4, cliente2, 5, "Desempenho incrível e acabamento impecável para evento corporativo."));

        // Pedidos de demonstração
        Pedido p1 = pedidoService.criarPedido(
                cliente1, a2.getId(),
                LocalDate.now().plusDays(3), LocalDate.now().plusDays(10),
                true, true, 6,
                "Viagem corporativa para o interior de MG. Gostaria de financiar em 6x pelo banco parceiro."
        );

        Pedido p2 = pedidoService.criarPedido(
                cliente1, a1.getId(),
                LocalDate.now().plusDays(1), LocalDate.now().plusDays(5),
                true, false, 1,
                "Locação para uso urbano durante a semana."
        );
        pedidoService.aprovarPedido(p2.getId(), empresa,
                "Score de crédito excelente (baixa relação parcela/renda). Aprovado imediatamente.", 0.0, 1);

        Pedido p3 = pedidoService.criarPedido(
                cliente2, a4.getId(),
                LocalDate.now().plusDays(5), LocalDate.now().plusDays(12),
                true, true, 10,
                "Solicitação de crédito bancário para locação executiva de 7 dias."
        );
        pedidoService.iniciarAnalise(p3.getId(), banco);

        Pedido p4 = pedidoService.criarPedido(
                cliente2, a5.getId(),
                LocalDate.now().minusDays(10), LocalDate.now().minusDays(6),
                false, false, 1,
                "Locação concluída com sucesso."
        );
        Contrato c4 = pedidoService.aprovarPedido(p4.getId(), empresa, "Aprovado sem ressalvas.", 0.0, 1);
        pedidoService.assinarContrato(c4.getId(), cliente2);
        pedidoService.finalizarPedido(p4.getId(), empresa);
    }

    private Automovel criarAuto(String matricula, int ano, String marca, String modelo, String placa,
                                CategoriaAutomovel categoria, String cor, String cambio, String combustivel,
                                double diaria, int km, String descricao) {
        Automovel auto = new Automovel(ano, marca, modelo, placa);
        auto.setMatricula(matricula);
        auto.setCategoria(categoria);
        auto.setCor(cor);
        auto.setCambio(cambio);
        auto.setCombustivel(combustivel);
        auto.setValorDiaria(diaria);
        auto.setQuilometragem(km);
        auto.setDescricao(descricao);
        auto.setDisponivel(true);
        return automovelRepository.save(auto);
    }
}
