package aluguelCarros.controller;

import aluguelCarros.enums.Role;
import aluguelCarros.enums.Status;
import aluguelCarros.model.Cliente;
import aluguelCarros.model.Pedido;
import aluguelCarros.model.Usuario;
import aluguelCarros.repository.*;
import aluguelCarros.service.PedidoService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/pedidos")
public class PedidoController {

    private final PedidoRepository pedidoRepository;
    private final AutomovelRepository automovelRepository;
    private final UsuarioRepository usuarioRepository;
    private final ClienteRepository clienteRepository;
    private final HistoricoPedidoRepository historicoPedidoRepository;
    private final PedidoService pedidoService;

    public PedidoController(PedidoRepository pedidoRepository,
                            AutomovelRepository automovelRepository,
                            UsuarioRepository usuarioRepository,
                            ClienteRepository clienteRepository,
                            HistoricoPedidoRepository historicoPedidoRepository,
                            PedidoService pedidoService) {
        this.pedidoRepository = pedidoRepository;
        this.automovelRepository = automovelRepository;
        this.usuarioRepository = usuarioRepository;
        this.clienteRepository = clienteRepository;
        this.historicoPedidoRepository = historicoPedidoRepository;
        this.pedidoService = pedidoService;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) Status status,
                         Authentication authentication,
                         Model model) {
        Usuario usuario = usuarioRepository.findByEmail(authentication.getName()).orElseThrow();
        List<Pedido> pedidos;

        if (usuario.getRole() == Role.CLIENTE) {
            Cliente cliente = clienteRepository.findByEmail(usuario.getEmail()).orElseThrow();
            pedidos = pedidoRepository.findByClienteOrderByDataDescIdDesc(cliente);
        } else {
            pedidos = pedidoRepository.findAllByOrderByDataDescIdDesc();
        }

        if (status != null) {
            pedidos = pedidos.stream().filter(p -> p.getStatus() == status).toList();
        }

        model.addAttribute("pedidos", pedidos);
        model.addAttribute("statuses", Status.values());
        model.addAttribute("statusSelecionado", status);
        return "pedidos";
    }

    @GetMapping("/novo")
    public String novoPedidoForm(@RequestParam(required = false) Long automovelId, Model model) {
        model.addAttribute("automoveis", automovelRepository.findByDisponivelTrueOrderByValorDiariaAsc());
        model.addAttribute("automovelSelecionadoId", automovelId);
        model.addAttribute("hoje", LocalDate.now());
        model.addAttribute("padraoFim", LocalDate.now().plusDays(4));
        return "pedido-novo";
    }

    @PostMapping("/novo")
    public String criarPedido(@RequestParam Long automovelId,
                              @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
                              @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
                              @RequestParam(defaultValue = "false") boolean incluirSeguro,
                              @RequestParam(defaultValue = "false") boolean solicitarCredito,
                              @RequestParam(defaultValue = "1") int parcelasDesejadas,
                              @RequestParam(required = false) String observacoes,
                              Authentication authentication,
                              RedirectAttributes redirectAttributes) {
        try {
            Cliente cliente = clienteRepository.findByEmail(authentication.getName())
                    .orElseThrow(() -> new IllegalStateException("Apenas contas de Cliente podem criar pedidos."));
            Pedido pedido = pedidoService.criarPedido(
                    cliente, automovelId, dataInicio, dataFim,
                    incluirSeguro, solicitarCredito, parcelasDesejadas, observacoes
            );
            redirectAttributes.addFlashAttribute("sucesso", "Pedido #" + pedido.getId() + " criado e enviado para avaliação!");
            return "redirect:/pedidos/" + pedido.getId();
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
            return "redirect:/pedidos/novo?automovelId=" + automovelId;
        }
    }

    @GetMapping("/{id}")
    public String detalhes(@PathVariable Long id, Authentication authentication, Model model) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pedido não encontrado."));
        Usuario usuario = usuarioRepository.findByEmail(authentication.getName()).orElseThrow();

        if (usuario.getRole() == Role.CLIENTE && pedido.getCliente().getId() != usuario.getId()) {
            return "redirect:/pedidos";
        }

        model.addAttribute("pedido", pedido);
        model.addAttribute("historico", historicoPedidoRepository.findByPedidoOrderByDataHoraDesc(pedido));
        return "pedido-detalhe";
    }

    @GetMapping("/{id}/editar")
    public String editarForm(@PathVariable Long id, Authentication authentication, Model model, RedirectAttributes ra) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pedido não encontrado."));
        if (!pedido.isEditavel()) {
            ra.addFlashAttribute("erro", "Este pedido não pode mais ser editado.");
            return "redirect:/pedidos/" + id;
        }
        model.addAttribute("pedido", pedido);
        return "pedido-editar";
    }

    @PostMapping("/{id}/editar")
    public String salvarEdicao(@PathVariable Long id,
                               @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
                               @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
                               @RequestParam(defaultValue = "false") boolean incluirSeguro,
                               @RequestParam(defaultValue = "false") boolean solicitarCredito,
                               @RequestParam(defaultValue = "1") int parcelasDesejadas,
                               @RequestParam(required = false) String observacoes,
                               Authentication authentication,
                               RedirectAttributes redirectAttributes) {
        try {
            Usuario usuario = usuarioRepository.findByEmail(authentication.getName()).orElseThrow();
            pedidoService.modificarPedido(id, usuario, dataInicio, dataFim, incluirSeguro, solicitarCredito, parcelasDesejadas, observacoes);
            redirectAttributes.addFlashAttribute("sucesso", "Pedido #" + id + " atualizado com sucesso!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/pedidos/" + id;
    }

    @PostMapping("/{id}/cancelar")
    public String cancelar(@PathVariable Long id,
                           @RequestParam(required = false) String motivo,
                           Authentication authentication,
                           RedirectAttributes redirectAttributes) {
        try {
            Usuario usuario = usuarioRepository.findByEmail(authentication.getName()).orElseThrow();
            pedidoService.cancelarPedido(id, usuario, motivo);
            redirectAttributes.addFlashAttribute("sucesso", "Pedido #" + id + " cancelado.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/pedidos/" + id;
    }
}
