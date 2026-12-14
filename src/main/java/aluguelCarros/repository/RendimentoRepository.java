package aluguelCarros.repository;

import aluguelCarros.model.Cliente;
import aluguelCarros.model.Rendimento;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RendimentoRepository extends JpaRepository<Rendimento, Long> {
    List<Rendimento> findByCliente(Cliente cliente);
    long countByCliente(Cliente cliente);
}
