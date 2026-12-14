package aluguelCarros.service;

import aluguelCarros.enums.CategoriaAutomovel;
import aluguelCarros.model.Automovel;
import aluguelCarros.model.Avaliacao;
import aluguelCarros.model.Cliente;
import aluguelCarros.repository.AutomovelRepository;
import aluguelCarros.repository.AvaliacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AutomovelService {

    private final AutomovelRepository automovelRepository;
    private final AvaliacaoRepository avaliacaoRepository;

    public AutomovelService(AutomovelRepository automovelRepository, AvaliacaoRepository avaliacaoRepository) {
        this.automovelRepository = automovelRepository;
        this.avaliacaoRepository = avaliacaoRepository;
    }

    public List<Automovel> listarComFiltros(String busca, CategoriaAutomovel categoria, Boolean apenasDisponiveis, Double precoMax) {
        List<Automovel> todos = automovelRepository.findAll();
        return todos.stream()
                .filter(a -> busca == null || busca.isBlank()
                        || a.getMarca().toLowerCase().contains(busca.toLowerCase())
                        || a.getModelo().toLowerCase().contains(busca.toLowerCase())
                        || a.getPlaca().toLowerCase().contains(busca.toLowerCase()))
                .filter(a -> categoria == null || a.getCategoria() == categoria)
                .filter(a -> apenasDisponiveis == null || !apenasDisponiveis || a.isDisponivel())
                .filter(a -> precoMax == null || precoMax <= 0 || a.getValorDiaria() <= precoMax)
                .collect(Collectors.toList());
    }

    @Transactional
    public Automovel salvar(Automovel automovel) {
        if (automovel.getMatricula() == null || automovel.getMatricula().isBlank()) {
            automovel.setMatricula("MAT-" + automovel.getPlaca().toUpperCase().replaceAll("[^A-Z0-9]", ""));
        }
        return automovelRepository.save(automovel);
    }

    @Transactional
    public Automovel alternarDisponibilidade(Long id) {
        Automovel auto = automovelRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Automóvel não encontrado."));
        auto.setDisponivel(!auto.isDisponivel());
        return automovelRepository.save(auto);
    }

    @Transactional
    public Avaliacao adicionarAvaliacao(Long automovelId, Cliente cliente, int nota, String comentario) {
        Automovel auto = automovelRepository.findById(automovelId)
                .orElseThrow(() -> new IllegalArgumentException("Automóvel não encontrado."));
        Avaliacao avaliacao = new Avaliacao(auto, cliente, nota, comentario);
        return avaliacaoRepository.save(avaliacao);
    }
}
