package aluguelCarros.controller;

import aluguelCarros.enums.Role;
import aluguelCarros.enums.Status;
import aluguelCarros.model.Usuario;
import aluguelCarros.repository.PedidoRepository;
import aluguelCarros.repository.UsuarioRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalModelAttributes {

    private final UsuarioRepository usuarioRepository;
    private final PedidoRepository pedidoRepository;

    public GlobalModelAttributes(UsuarioRepository usuarioRepository, PedidoRepository pedidoRepository) {
        this.usuarioRepository = usuarioRepository;
        this.pedidoRepository = pedidoRepository;
    }

    @ModelAttribute
    public void addGlobalAttributes(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean authenticated = auth != null && auth.isAuthenticated()
                && !"anonymousUser".equals(auth.getPrincipal());

        model.addAttribute("isAuthenticated", authenticated);
        model.addAttribute("isCliente", false);
        model.addAttribute("isAgente", false);
        model.addAttribute("usuarioLogado", null);

        if (authenticated) {
            usuarioRepository.findByEmail(auth.getName()).ifPresent(usuario -> {
                model.addAttribute("usuarioLogado", usuario);
                model.addAttribute("isCliente", usuario.getRole() == Role.CLIENTE);
                model.addAttribute("isAgente", usuario.getRole() == Role.AGENTE || usuario.getRole() == Role.ADMIN);
            });
        }

        long pendentesCount = pedidoRepository.countByStatus(Status.PENDENTE)
                + pedidoRepository.countByStatus(Status.EM_ANALISE);
        model.addAttribute("pendentesCount", pendentesCount);
    }
}
