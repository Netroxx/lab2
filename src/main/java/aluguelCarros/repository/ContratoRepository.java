package aluguelCarros.repository;

import aluguelCarros.model.Cliente;
import aluguelCarros.model.Contrato;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ContratoRepository extends JpaRepository<Contrato, Long> {
    List<Contrato> findByPedidoClienteOrderByDataEmissaoDescIdDesc(Cliente cliente);
    List<Contrato> findAllByOrderByDataEmissaoDescIdDesc();
    long countByAssinadoTrue();
}
