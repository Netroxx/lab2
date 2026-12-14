package aluguelCarros.repository;

import aluguelCarros.enums.Status;
import aluguelCarros.model.Cliente;
import aluguelCarros.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    List<Pedido> findByClienteOrderByDataDescIdDesc(Cliente cliente);
    List<Pedido> findAllByOrderByDataDescIdDesc();
    List<Pedido> findByStatusOrderByDataDescIdDesc(Status status);
    List<Pedido> findByStatusInOrderByDataDescIdDesc(List<Status> statuses);
    long countByStatus(Status status);
    long countByCliente(Cliente cliente);
}
