package aluguelCarros.repository;

import aluguelCarros.enums.CategoriaAutomovel;
import aluguelCarros.model.Automovel;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AutomovelRepository extends JpaRepository<Automovel, Long> {
    List<Automovel> findByDisponivelTrueOrderByValorDiariaAsc();
    List<Automovel> findByCategoria(CategoriaAutomovel categoria);
    List<Automovel> findByMarcaContainingIgnoreCaseOrModeloContainingIgnoreCase(String marca, String modelo);
    long countByDisponivelTrue();
    boolean existsByPlaca(String placa);
}
