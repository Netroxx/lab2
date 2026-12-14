package aluguelCarros;

import aluguelCarros.enums.Status;
import aluguelCarros.enums.TipoContrato;
import aluguelCarros.model.*;
import aluguelCarros.repository.*;
import aluguelCarros.service.ClienteService;
import aluguelCarros.service.PedidoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ApplicationTests {

    @Autowired
    private AutomovelRepository automovelRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private AgenteRepository agenteRepository;

    @Autowired
    private PedidoService pedidoService;

    @Autowired
    private ClienteService clienteService;

    @Test
    void contextLoadsAndSeedsInitialData() {
        assertTrue(automovelRepository.count() >= 8);
        assertTrue(clienteRepository.findByEmail("cliente@autoflow.com").isPresent());
        assertTrue(agenteRepository.findByEmail("banco@autoflow.com").isPresent());
    }

    @Test
    void simulatorCalculatesDailyAndCreditInstallments() {
        Map<String, Object> sim = pedidoService.simularValor(
                200.0, LocalDate.now(), LocalDate.now().plusDays(5),
                true, true, 6, 1.99
        );
        assertEquals(5L, sim.get("dias"));
        assertEquals(1000.0, sim.get("valorDiarias"));
        assertEquals(175.0, sim.get("valorSeguro"));
        assertTrue((Double) sim.get("valorTotal") > 1175.0);
        assertEquals(6, sim.get("parcelas"));
    }

    @Test
    void fullOrderToSignedCreditContractLifecycle() {
        Cliente cliente = clienteRepository.findByEmail("cliente@autoflow.com").orElseThrow();
        Agente banco = agenteRepository.findByEmail("banco@autoflow.com").orElseThrow();
        Automovel auto = automovelRepository.findByDisponivelTrueOrderByValorDiariaAsc().get(0);

        Pedido pedido = pedidoService.criarPedido(
                cliente, auto.getId(),
                LocalDate.now().plusDays(2), LocalDate.now().plusDays(6),
                true, true, 4, "Teste automatizado"
        );
        assertEquals(Status.PENDENTE, pedido.getStatus());

        Contrato contrato = pedidoService.aprovarPedido(pedido.getId(), banco, "Aprovado no teste", 1.79, 4);
        assertNotNull(contrato.getNumeroContrato());
        assertEquals(TipoContrato.CONTRATO_CREDITO, contrato.getTipoContrato());
        assertFalse(contrato.isAssinado());

        Contrato assinado = pedidoService.assinarContrato(contrato.getId(), cliente);
        assertTrue(assinado.isAssinado());

        Pedido finalizado = pedidoService.finalizarPedido(pedido.getId(), banco);
        assertEquals(Status.FINALIZADO, finalizado.getStatus());
    }

    @Test
    void enforcesMaximumOfThreeIncomeSourcesPerClient() {
        Cliente novo = clienteService.cadastrarCliente(
                "Teste Renda", "renda.teste@autoflow.com", "123456",
                "(31) 90000-0000", "MG-111", "111.222.333-44",
                "Rua Teste, 100", "Analista", "123456789"
        );

        clienteService.adicionarRendimento(novo, "Empresa 1", "Dev", 3000);
        clienteService.adicionarRendimento(novo, "Empresa 2", "Consultor", 2000);
        clienteService.adicionarRendimento(novo, "Empresa 3", "Professor", 1500);

        assertThrows(IllegalStateException.class, () ->
                clienteService.adicionarRendimento(novo, "Empresa 4", "Extra", 1000)
        );
    }
}
