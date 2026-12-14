package aluguelCarros.controller;

import aluguelCarros.enums.Role;
import aluguelCarros.model.Cliente;
import aluguelCarros.model.Contrato;
import aluguelCarros.model.Usuario;
import aluguelCarros.repository.ClienteRepository;
import aluguelCarros.repository.ContratoRepository;
import aluguelCarros.repository.UsuarioRepository;
import aluguelCarros.service.PedidoService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/contratos")
public class ContratoController {

    private final ContratoRepository contratoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ClienteRepository clienteRepository;
    private final PedidoService pedidoService;

    public ContratoController(ContratoRepository contratoRepository,
                              UsuarioRepository usuarioRepository,
                              ClienteRepository clienteRepository,
                              PedidoService pedidoService) {
        this.contratoRepository = contratoRepository;
        this.usuarioRepository = usuarioRepository;
        this.clienteRepository = clienteRepository;
        this.pedidoService = pedidoService;
    }

    @GetMapping
    public String listar(Authentication authentication, Model model) {
        Usuario usuario = usuarioRepository.findByEmail(authentication.getName()).orElseThrow();
        List<Contrato> contratos;
        if (usuario.getRole() == Role.CLIENTE) {
            Cliente cliente = clienteRepository.findByEmail(usuario.getEmail()).orElseThrow();
            contratos = contratoRepository.findByPedidoClienteOrderByDataEmissaoDescIdDesc(cliente);
        } else {
            contratos = contratoRepository.findAllByOrderByDataEmissaoDescIdDesc();
        }
        model.addAttribute("contratos", contratos);
        return "contratos";
    }

    @GetMapping("/{id}")
    public String detalhes(@PathVariable Long id, Authentication authentication, Model model) {
        Contrato contrato = contratoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Contrato não encontrado."));
        Usuario usuario = usuarioRepository.findByEmail(authentication.getName()).orElseThrow();
        if (usuario.getRole() == Role.CLIENTE && contrato.getPedido().getCliente().getId() != usuario.getId()) {
            return "redirect:/contratos";
        }
        model.addAttribute("contrato", contrato);
        return "contrato-detalhe";
    }

    @PostMapping("/{id}/assinar")
    public String assinar(@PathVariable Long id, Authentication authentication, RedirectAttributes ra) {
        try {
            Cliente cliente = clienteRepository.findByEmail(authentication.getName())
                    .orElseThrow(() -> new IllegalStateException("Apenas o cliente titular pode assinar."));
            pedidoService.assinarContrato(id, cliente);
            ra.addFlashAttribute("sucesso", "Contrato assinado digitalmente! Seu veículo está liberado para retirada.");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/contratos/" + id;
    }
}
