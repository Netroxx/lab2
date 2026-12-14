package aluguelCarros.controller;

import aluguelCarros.enums.CategoriaAutomovel;
import aluguelCarros.enums.Status;
import aluguelCarros.model.Automovel;
import aluguelCarros.repository.AutomovelRepository;
import aluguelCarros.repository.PedidoRepository;
import aluguelCarros.service.PedidoService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api")
public class ApiRestController {

    private final AutomovelRepository automovelRepository;
    private final PedidoRepository pedidoRepository;
    private final PedidoService pedidoService;

    public ApiRestController(AutomovelRepository automovelRepository,
                             PedidoRepository pedidoRepository,
                             PedidoService pedidoService) {
        this.automovelRepository = automovelRepository;
        this.pedidoRepository = pedidoRepository;
        this.pedidoService = pedidoService;
    }

    @GetMapping("/automoveis")
    public List<Map<String, Object>> listarAutomoveis() {
        return automovelRepository.findAll().stream().map(a -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", a.getId());
            map.put("matricula", a.getMatricula());
            map.put("marca", a.getMarca());
            map.put("modelo", a.getModelo());
            map.put("ano", a.getAno());
            map.put("placa", a.getPlaca());
            map.put("categoria", a.getCategoria().getDescricao());
            map.put("valorDiaria", a.getValorDiaria());
            map.put("disponivel", a.isDisponivel());
            map.put("mediaAvaliacoes", a.getMediaAvaliacoes());
            return map;
        }).toList();
    }

    @GetMapping("/simular")
    public Map<String, Object> simular(@RequestParam double diaria,
                                       @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
                                       @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
                                       @RequestParam(defaultValue = "true") boolean seguro,
                                       @RequestParam(defaultValue = "false") boolean credito,
                                       @RequestParam(defaultValue = "1") int parcelas,
                                       @RequestParam(defaultValue = "1.99") double taxa) {
        return pedidoService.simularValor(diaria, inicio, fim, seguro, credito, parcelas, taxa);
    }

    @GetMapping("/dashboard/stats")
    public Map<String, Object> dashboardStats() {
        Map<String, Long> porStatus = new LinkedHashMap<>();
        for (Status s : Status.values()) {
            porStatus.put(s.getDescricao(), pedidoRepository.countByStatus(s));
        }

        Map<String, Long> porCategoria = new LinkedHashMap<>();
        List<Automovel> frota = automovelRepository.findAll();
        for (CategoriaAutomovel c : CategoriaAutomovel.values()) {
            long count = frota.stream().filter(a -> a.getCategoria() == c).count();
            if (count > 0) {
                porCategoria.put(c.getDescricao(), count);
            }
        }

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("pedidosPorStatus", porStatus);
        stats.put("frotaPorCategoria", porCategoria);
        return stats;
    }
}
