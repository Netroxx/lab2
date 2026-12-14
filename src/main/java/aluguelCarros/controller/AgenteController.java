package aluguelCarros.controller;

import aluguelCarros.enums.Status;
import aluguelCarros.model.Agente;
import aluguelCarros.model.Contrato;
import aluguelCarros.model.Pedido;
import aluguelCarros.repository.AgenteRepository;
import aluguelCarros.repository.PedidoRepository;
import aluguelCarros.service.PedidoService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/agente")
public class AgenteController {

    private final PedidoRepository pedidoRepository;
    private final AgenteRepository agenteRepository;
    private final PedidoService pedidoService;

    public AgenteController(PedidoRepository pedidoRepository,
                            AgenteRepository agenteRepository,
                            PedidoService pedidoService) {
        this.pedidoRepository = pedidoRepository;
        this.agenteRepository = agenteRepository;
        this.pedidoService = pedidoService;
    }

    @GetMapping("/avaliacoes")
    public String painelAvaliacoes(Authentication authentication, Model model) {
        Agente agente = agenteRepository.findByEmail(authentication.getName()).orElseThrow();
        List<Pedido> pendentes = pedidoRepository.findByStatusInOrderByDataDescIdDesc(
                List.of(Status.PENDENTE, Status.EM_ANALISE)
        );
        List<Pedido> ativos = pedidoRepository.findByStatusInOrderByDataDescIdDesc(
                List.of(Status.APROVADO, Status.ATIVO)
        );

        model.addAttribute("agente", agente);
        model.addAttribute("pedidosPendentes", pendentes);
        model.addAttribute("pedidosAtivos", ativos);
        return "agente-avaliacoes";
    }

    @PostMapping("/pedidos/{id}/analisar")
    public String iniciarAnalise(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        try {
            Agente agente = agenteRepository.findByEmail(auth.getName()).orElseThrow();
            pedidoService.iniciarAnalise(id, agente);
            ra.addFlashAttribute("sucesso", "Pedido #" + id + " colocado Em Análise.");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/agente/avaliacoes";
    }

    @PostMapping("/pedidos/{id}/aprovar")
    public String aprovar(@PathVariable Long id,
                          @RequestParam(required = false) String parecerFinanceiro,
                          @RequestParam(required = false) Double taxaJuros,
                          @RequestParam(required = false) Integer parcelas,
                          Authentication auth,
                          RedirectAttributes ra) {
        try {
            Agente agente = agenteRepository.findByEmail(auth.getName()).orElseThrow();
            Contrato contrato = pedidoService.aprovarPedido(id, agente, parecerFinanceiro, taxaJuros, parcelas);
            ra.addFlashAttribute("sucesso", "Pedido #" + id + " aprovado! Contrato " + contrato.getNumeroContrato() + " gerado.");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/agente/avaliacoes";
    }

    @PostMapping("/pedidos/{id}/rejeitar")
    public String rejeitar(@PathVariable Long id,
                           @RequestParam String motivo,
                           Authentication auth,
                           RedirectAttributes ra) {
        try {
            Agente agente = agenteRepository.findByEmail(auth.getName()).orElseThrow();
            pedidoService.rejeitarPedido(id, agente, motivo);
            ra.addFlashAttribute("sucesso", "Pedido #" + id + " rejeitado com parecer registrado.");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/agente/avaliacoes";
    }

    @PostMapping("/pedidos/{id}/finalizar")
    public String finalizar(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        try {
            Agente agente = agenteRepository.findByEmail(auth.getName()).orElseThrow();
            pedidoService.finalizarPedido(id, agente);
            ra.addFlashAttribute("sucesso", "Pedido #" + id + " finalizado e veículo devolvido à frota.");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/agente/avaliacoes";
    }
}
