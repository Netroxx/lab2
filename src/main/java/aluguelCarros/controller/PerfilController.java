package aluguelCarros.controller;

import aluguelCarros.enums.Role;
import aluguelCarros.model.Agente;
import aluguelCarros.model.Cliente;
import aluguelCarros.model.Usuario;
import aluguelCarros.repository.AgenteRepository;
import aluguelCarros.repository.ClienteRepository;
import aluguelCarros.repository.UsuarioRepository;
import aluguelCarros.service.ClienteService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/perfil")
public class PerfilController {

    private final UsuarioRepository usuarioRepository;
    private final ClienteRepository clienteRepository;
    private final AgenteRepository agenteRepository;
    private final ClienteService clienteService;

    public PerfilController(UsuarioRepository usuarioRepository,
                            ClienteRepository clienteRepository,
                            AgenteRepository agenteRepository,
                            ClienteService clienteService) {
        this.usuarioRepository = usuarioRepository;
        this.clienteRepository = clienteRepository;
        this.agenteRepository = agenteRepository;
        this.clienteService = clienteService;
    }

    @GetMapping
    public String perfil(Authentication authentication, Model model) {
        Usuario usuario = usuarioRepository.findByEmail(authentication.getName()).orElseThrow();
        if (usuario.getRole() == Role.CLIENTE) {
            Cliente cliente = clienteRepository.findByEmail(usuario.getEmail()).orElseThrow();
            model.addAttribute("cliente", cliente);
            model.addAttribute("maxRendimentos", ClienteService.MAX_RENDIMENTOS);
        } else {
            Agente agente = agenteRepository.findByEmail(usuario.getEmail()).orElseThrow();
            model.addAttribute("agente", agente);
        }
        return "perfil";
    }

    @PostMapping("/atualizar")
    public String atualizar(@RequestParam String nome,
                            @RequestParam(required = false) String telefone,
                            @RequestParam(required = false) String rg,
                            @RequestParam(required = false) String endereco,
                            @RequestParam(required = false) String profissao,
                            @RequestParam(required = false) String cnh,
                            Authentication authentication,
                            RedirectAttributes ra) {
        try {
            Cliente cliente = clienteRepository.findByEmail(authentication.getName())
                    .orElseThrow(() -> new IllegalStateException("Perfil de cliente não encontrado."));
            clienteService.atualizarPerfil(cliente, nome, telefone, rg, endereco, profissao, cnh);
            ra.addFlashAttribute("sucesso", "Dados cadastrais atualizados com sucesso!");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/perfil";
    }

    @PostMapping("/rendimentos/adicionar")
    public String adicionarRendimento(@RequestParam String entidadeEmpregadora,
                                      @RequestParam(required = false) String cargo,
                                      @RequestParam double valor,
                                      Authentication authentication,
                                      RedirectAttributes ra) {
        try {
            Cliente cliente = clienteRepository.findByEmail(authentication.getName()).orElseThrow();
            clienteService.adicionarRendimento(cliente, entidadeEmpregadora, cargo, valor);
            ra.addFlashAttribute("sucesso", "Fonte de renda adicionada! Seu score de crédito foi recalculado.");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/perfil";
    }

    @PostMapping("/rendimentos/{id}/remover")
    public String removerRendimento(@PathVariable Long id, Authentication authentication, RedirectAttributes ra) {
        try {
            Cliente cliente = clienteRepository.findByEmail(authentication.getName()).orElseThrow();
            clienteService.removerRendimento(cliente, id);
            ra.addFlashAttribute("sucesso", "Fonte de renda removida.");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/perfil";
    }
}
