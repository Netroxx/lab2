package aluguelCarros.controller;

import aluguelCarros.enums.CategoriaAutomovel;
import aluguelCarros.model.Automovel;
import aluguelCarros.repository.AutomovelRepository;
import aluguelCarros.service.AutomovelService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/frota")
public class FrotaController {

    private final AutomovelRepository automovelRepository;
    private final AutomovelService automovelService;

    public FrotaController(AutomovelRepository automovelRepository, AutomovelService automovelService) {
        this.automovelRepository = automovelRepository;
        this.automovelService = automovelService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("automoveis", automovelRepository.findAll());
        model.addAttribute("categorias", CategoriaAutomovel.values());
        return "frota";
    }

    @PostMapping("/salvar")
    public String salvar(@RequestParam(required = false) Long id,
                         @RequestParam String marca,
                         @RequestParam String modelo,
                         @RequestParam int ano,
                         @RequestParam String placa,
                         @RequestParam(required = false) String matricula,
                         @RequestParam CategoriaAutomovel categoria,
                         @RequestParam String cor,
                         @RequestParam String cambio,
                         @RequestParam String combustivel,
                         @RequestParam Double valorDiaria,
                         @RequestParam(defaultValue = "0") Integer quilometragem,
                         @RequestParam(required = false) String descricao,
                         RedirectAttributes ra) {
        try {
            Automovel auto = (id != null)
                    ? automovelRepository.findById(id).orElse(new Automovel())
                    : new Automovel();
            auto.setMarca(marca);
            auto.setModelo(modelo);
            auto.setAno(ano);
            auto.setPlaca(placa.toUpperCase());
            auto.setMatricula(matricula);
            auto.setCategoria(categoria);
            auto.setCor(cor);
            auto.setCambio(cambio);
            auto.setCombustivel(combustivel);
            auto.setValorDiaria(valorDiaria);
            auto.setQuilometragem(quilometragem);
            auto.setDescricao(descricao);
            automovelService.salvar(auto);
            ra.addFlashAttribute("sucesso", "Veículo " + marca + " " + modelo + " salvo com sucesso!");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", "Erro ao salvar veículo: " + e.getMessage());
        }
        return "redirect:/frota";
    }

    @PostMapping("/{id}/disponibilidade")
    public String alternarDisponibilidade(@PathVariable Long id, RedirectAttributes ra) {
        try {
            Automovel auto = automovelService.alternarDisponibilidade(id);
            ra.addFlashAttribute("sucesso", auto.getNomeCompleto() + " agora está "
                    + (auto.isDisponivel() ? "Disponível" : "Indisponível") + ".");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/frota";
    }
}
