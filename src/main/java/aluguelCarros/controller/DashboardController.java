package aluguelCarros.controller;

import aluguelCarros.enums.Role;
import aluguelCarros.enums.Status;
import aluguelCarros.model.Cliente;
import aluguelCarros.model.Contrato;
import aluguelCarros.model.Pedido;
import aluguelCarros.model.Usuario;
import aluguelCarros.repository.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class DashboardController {

    private final UsuarioRepository usuarioRepository;
    private final ClienteRepository clienteRepository;
    private final PedidoRepository pedidoRepository;
    private final ContratoRepository contratoRepository;
    private final AutomovelRepository automovelRepository;

    public DashboardController(UsuarioRepository usuarioRepository,
                               ClienteRepository clienteRepository,
                               PedidoRepository pedidoRepository,
                               ContratoRepository contratoRepository,
                               AutomovelRepository automovelRepository) {
        this.usuarioRepository = usuarioRepository;
        this.clienteRepository = clienteRepository;
        this.pedidoRepository = pedidoRepository;
        this.contratoRepository = contratoRepository;
        this.automovelRepository = automovelRepository;
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        Usuario usuario = usuarioRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("Usuário não encontrado."));

        if (usuario.getRole() == Role.CLIENTE) {
            Cliente cliente = clienteRepository.findByEmail(usuario.getEmail()).orElseThrow();
            List<Pedido> pedidos = pedidoRepository.findByClienteOrderByDataDescIdDesc(cliente);
            List<Contrato> contratos = contratoRepository.findByPedidoClienteOrderByDataEmissaoDescIdDesc(cliente);

            long pendentes = pedidos.stream().filter(p -> p.getStatus() == Status.PENDENTE || p.getStatus() == Status.EM_ANALISE).count();
            long aprovados = pedidos.stream().filter(p -> p.getStatus() == Status.APROVADO || p.getStatus() == Status.ATIVO).count();
            double totalGasto = contratos.stream().mapToDouble(c -> c.getValor() != null ? c.getValor() : 0.0).sum();

            model.addAttribute("cliente", cliente);
            model.addAttribute("pedidosRecentes", pedidos.stream().limit(5).toList());
            model.addAttribute("contratosRecentes", contratos.stream().limit(4).toList());
            model.addAttribute("kpiTotalPedidos", pedidos.size());
            model.addAttribute("kpiPendentes", pendentes);
            model.addAttribute("kpiAprovados", aprovados);
            model.addAttribute("kpiVolumeFinanceiro", totalGasto);
        } else {
            List<Pedido> todosPedidos = pedidoRepository.findAllByOrderByDataDescIdDesc();
            List<Contrato> todosContratos = contratoRepository.findAllByOrderByDataEmissaoDescIdDesc();

            long pendentes = pedidoRepository.countByStatus(Status.PENDENTE) + pedidoRepository.countByStatus(Status.EM_ANALISE);
            long ativos = pedidoRepository.countByStatus(Status.APROVADO) + pedidoRepository.countByStatus(Status.ATIVO);
            double receitaTotal = todosContratos.stream().mapToDouble(c -> c.getValor() != null ? c.getValor() : 0.0).sum();

            model.addAttribute("pedidosRecentes", todosPedidos.stream().limit(6).toList());
            model.addAttribute("contratosRecentes", todosContratos.stream().limit(5).toList());
            model.addAttribute("kpiTotalPedidos", todosPedidos.size());
            model.addAttribute("kpiPendentes", pendentes);
            model.addAttribute("kpiAprovados", ativos);
            model.addAttribute("kpiVolumeFinanceiro", receitaTotal);
        }

        model.addAttribute("frotaDisponivel", automovelRepository.countByDisponivelTrue());
        model.addAttribute("frotaTotal", automovelRepository.count());
        return "dashboard";
    }
}
