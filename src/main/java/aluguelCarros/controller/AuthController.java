package aluguelCarros.controller;

import aluguelCarros.enums.TipoAgente;
import aluguelCarros.service.ClienteService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final ClienteService clienteService;

    public AuthController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/cadastro")
    public String cadastro(Model model) {
        model.addAttribute("tiposAgente", TipoAgente.values());
        return "cadastro";
    }

    @PostMapping("/cadastro/cliente")
    public String cadastrarCliente(@RequestParam String nome,
                                   @RequestParam String email,
                                   @RequestParam String senha,
                                   @RequestParam(required = false) String telefone,
                                   @RequestParam String rg,
                                   @RequestParam String cpf,
                                   @RequestParam String endereco,
                                   @RequestParam String profissao,
                                   @RequestParam(required = false) String cnh,
                                   RedirectAttributes redirectAttributes) {
        try {
            clienteService.cadastrarCliente(nome, email, senha, telefone, rg, cpf, endereco, profissao, cnh);
            redirectAttributes.addFlashAttribute("sucesso", "Cadastro realizado com sucesso! Faça login para continuar.");
            return "redirect:/login";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
            return "redirect:/cadastro";
        }
    }

    @PostMapping("/cadastro/agente")
    public String cadastrarAgente(@RequestParam String nome,
                                  @RequestParam String email,
                                  @RequestParam String senha,
                                  @RequestParam(required = false) String telefone,
                                  @RequestParam String cnpj,
                                  @RequestParam String razaoSocial,
                                  @RequestParam TipoAgente tipoAgente,
                                  @RequestParam(required = false, defaultValue = "1.99") Double taxaJuros,
                                  RedirectAttributes redirectAttributes) {
        try {
            clienteService.cadastrarAgente(nome, email, senha, telefone, cnpj, razaoSocial, tipoAgente, taxaJuros);
            redirectAttributes.addFlashAttribute("sucesso", "Conta de agente criada com sucesso! Faça login para acessar o painel.");
            return "redirect:/login";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
            return "redirect:/cadastro?tipo=agente";
        }
    }
}
