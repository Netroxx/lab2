package aluguelCarros.repository;

import aluguelCarros.model.HistoricoPedido;
import aluguelCarros.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface HistoricoPedidoRepository extends JpaRepository<HistoricoPedido, Long> {
    List<HistoricoPedido> findByPedidoOrderByDataHoraDesc(Pedido pedido);
}
