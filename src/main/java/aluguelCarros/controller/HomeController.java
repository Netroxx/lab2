package aluguelCarros.controller;

import aluguelCarros.enums.CategoriaAutomovel;
import aluguelCarros.model.Automovel;
import aluguelCarros.model.Cliente;
import aluguelCarros.repository.AutomovelRepository;
import aluguelCarros.repository.ClienteRepository;
import aluguelCarros.repository.PedidoRepository;
import aluguelCarros.service.AutomovelService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
public class HomeController {

    private final AutomovelService automovelService;
    private final AutomovelRepository automovelRepository;
    private final ClienteRepository clienteRepository;
    private final PedidoRepository pedidoRepository;

    public HomeController(AutomovelService automovelService,
                          AutomovelRepository automovelRepository,
                          ClienteRepository clienteRepository,
                          PedidoRepository pedidoRepository) {
        this.automovelService = automovelService;
        this.automovelRepository = automovelRepository;
        this.clienteRepository = clienteRepository;
        this.pedidoRepository = pedidoRepository;
    }

    @GetMapping({"/", "/catalogo"})
    public String index(@RequestParam(required = false) String busca,
                        @RequestParam(required = false) CategoriaAutomovel categoria,
                        @RequestParam(required = false) Boolean disponiveis,
                        @RequestParam(required = false) Double precoMax,
                        Model model) {
        List<Automovel> automoveis = automovelService.listarComFiltros(busca, categoria, disponiveis, precoMax);
        model.addAttribute("automoveis", automoveis);
        model.addAttribute("categorias", CategoriaAutomovel.values());
        model.addAttribute("busca", busca);
        model.addAttribute("categoriaSelecionada", categoria);
        model.addAttribute("apenasDisponiveis", disponiveis);
        model.addAttribute("precoMax", precoMax);

        model.addAttribute("totalVeiculos", automovelRepository.count());
        model.addAttribute("veiculosDisponiveis", automovelRepository.countByDisponivelTrue());
        model.addAttribute("totalPedidos", pedidoRepository.count());
        model.addAttribute("totalClientes", clienteRepository.count());
        return "index";
    }

    @GetMapping("/automoveis/{id}")
    public String detalhesAutomovel(@PathVariable Long id, Model model) {
        Automovel auto = automovelRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Automóvel não encontrado."));
        model.addAttribute("automovel", auto);
        model.addAttribute("hoje", LocalDate.now());
        model.addAttribute("padraoFim", LocalDate.now().plusDays(4));
        return "automovel-detalhe";
    }

    @PostMapping("/automoveis/{id}/avaliar")
    public String avaliarAutomovel(@PathVariable Long id,
                                   @RequestParam int nota,
                                   @RequestParam String comentario,
                                   Authentication authentication,
                                   RedirectAttributes redirectAttributes) {
        try {
            Cliente cliente = clienteRepository.findByEmail(authentication.getName())
                    .orElseThrow(() -> new IllegalStateException("Apenas clientes podem avaliar veículos."));
            automovelService.adicionarAvaliacao(id, cliente, nota, comentario);
            redirectAttributes.addFlashAttribute("sucesso", "Avaliação registrada com sucesso! Obrigado pelo feedback.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/automoveis/" + id;
    }
}
