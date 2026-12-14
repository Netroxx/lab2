package aluguelCarros.repository;

import aluguelCarros.model.Automovel;
import aluguelCarros.model.Avaliacao;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AvaliacaoRepository extends JpaRepository<Avaliacao, Long> {
    List<Avaliacao> findByAutomovelOrderByDataAvaliacaoDesc(Automovel automovel);
}
