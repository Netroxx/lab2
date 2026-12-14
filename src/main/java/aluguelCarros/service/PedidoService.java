package aluguelCarros.service;

import aluguelCarros.enums.Status;
import aluguelCarros.enums.TipoContrato;
import aluguelCarros.model.*;
import aluguelCarros.repository.AutomovelRepository;
import aluguelCarros.repository.ContratoRepository;
import aluguelCarros.repository.HistoricoPedidoRepository;
import aluguelCarros.repository.PedidoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class PedidoService {

    private static final double SEGURO_DIARIO = 35.0;

    private final PedidoRepository pedidoRepository;
    private final AutomovelRepository automovelRepository;
    private final ContratoRepository contratoRepository;
    private final HistoricoPedidoRepository historicoPedidoRepository;

    public PedidoService(PedidoRepository pedidoRepository,
                         AutomovelRepository automovelRepository,
                         ContratoRepository contratoRepository,
                         HistoricoPedidoRepository historicoPedidoRepository) {
        this.pedidoRepository = pedidoRepository;
        this.automovelRepository = automovelRepository;
        this.contratoRepository = contratoRepository;
        this.historicoPedidoRepository = historicoPedidoRepository;
    }

    public Map<String, Object> simularValor(double valorDiaria, LocalDate inicio, LocalDate fim,
                                            boolean incluirSeguro, boolean solicitarCredito,
                                            int parcelas, double taxaJurosMensal) {
        long dias = (inicio != null && fim != null) ? Math.max(ChronoUnit.DAYS.between(inicio, fim), 1) : 1;
        int numParcelas = solicitarCredito ? Math.max(2, Math.min(parcelas, 24)) : 1;
        double taxa = solicitarCredito ? Math.max(0.0, taxaJurosMensal) : 0.0;

        double valorDiarias = round2(valorDiaria * dias);
        double valorSeguro = incluirSeguro ? round2(SEGURO_DIARIO * dias) : 0.0;
        double valorBase = round2(valorDiarias + valorSeguro);

        double valorTotal;
        double valorParcela;
        if (solicitarCredito && taxa > 0) {
            double i = taxa / 100.0;
            double fator = Math.pow(1 + i, numParcelas);
            valorParcela = round2(valorBase * (i * fator) / (fator - 1));
            valorTotal = round2(valorParcela * numParcelas);
        } else {
            valorTotal = valorBase;
            valorParcela = round2(valorTotal / numParcelas);
        }

        Map<String, Object> resultado = new LinkedHashMap<>();
        resultado.put("dias", dias);
        resultado.put("valorDiarias", valorDiarias);
        resultado.put("valorSeguro", valorSeguro);
        resultado.put("valorBase", valorBase);
        resultado.put("taxaJuros", taxa);
        resultado.put("parcelas", numParcelas);
        resultado.put("valorTotal", valorTotal);
        resultado.put("valorParcela", valorParcela);
        return resultado;
    }

    @Transactional
    public Pedido criarPedido(Cliente cliente, Long automovelId, LocalDate dataInicio, LocalDate dataFim,
                              boolean incluirSeguro, boolean solicitarCredito, int parcelasDesejadas,
                              String observacoes) {
        Automovel automovel = automovelRepository.findById(automovelId)
                .orElseThrow(() -> new IllegalArgumentException("Automóvel não encontrado."));

        if (!automovel.isDisponivel()) {
            throw new IllegalStateException("Este automóvel não está disponível no momento.");
        }
        if (dataInicio == null || dataFim == null || dataFim.isBefore(dataInicio)) {
            throw new IllegalArgumentException("Período de locação inválido.");
        }

        int parcelas = solicitarCredito ? Math.max(2, Math.min(parcelasDesejadas, 24)) : 1;
        Map<String, Object> sim = simularValor(
                automovel.getValorDiaria(), dataInicio, dataFim, incluirSeguro, solicitarCredito, parcelas, 1.99
        );

        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setAutomovel(automovel);
        pedido.setData(LocalDate.now());
        pedido.setDataInicio(dataInicio);
        pedido.setDataFim(dataFim);
        pedido.setIncluirSeguro(incluirSeguro);
        pedido.setSolicitarCredito(solicitarCredito);
        pedido.setParcelasDesejadas(parcelas);
        pedido.setValorEstimado((Double) sim.get("valorTotal"));
        pedido.setObservacoes(observacoes);
        pedido.setStatus(Status.PENDENTE);

        pedido = pedidoRepository.save(pedido);
        registrarHistorico(pedido, null, Status.PENDENTE,
                "Pedido de aluguel criado para " + automovel.getNomeCompleto() +
                        (solicitarCredito ? " com solicitação de crédito em " + parcelas + "x." : "."),
                cliente.getNome());
        return pedido;
    }

    @Transactional
    public Pedido modificarPedido(Long pedidoId, Usuario usuario, LocalDate dataInicio, LocalDate dataFim,
                                  boolean incluirSeguro, boolean solicitarCredito, int parcelasDesejadas,
                                  String observacoes) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new IllegalArgumentException("Pedido não encontrado."));

        if (!pedido.isEditavel()) {
            throw new IllegalStateException("Apenas pedidos Pendentes ou Em Análise podem ser modificados.");
        }
        if (dataInicio == null || dataFim == null || dataFim.isBefore(dataInicio)) {
            throw new IllegalArgumentException("Período de locação inválido.");
        }

        int parcelas = solicitarCredito ? Math.max(2, Math.min(parcelasDesejadas, 24)) : 1;
        Map<String, Object> sim = simularValor(
                pedido.getAutomovel().getValorDiaria(), dataInicio, dataFim, incluirSeguro, solicitarCredito, parcelas, 1.99
        );

        pedido.setDataInicio(dataInicio);
        pedido.setDataFim(dataFim);
        pedido.setIncluirSeguro(incluirSeguro);
        pedido.setSolicitarCredito(solicitarCredito);
        pedido.setParcelasDesejadas(parcelas);
        pedido.setValorEstimado((Double) sim.get("valorTotal"));
        pedido.setObservacoes(observacoes);
        pedido.setAtualizadoEm(LocalDateTime.now());

        pedido = pedidoRepository.save(pedido);
        registrarHistorico(pedido, pedido.getStatus(), pedido.getStatus(),
                "Pedido modificado: período " + dataInicio + " a " + dataFim +
                        " | Novo valor estimado: R$ " + String.format("%.2f", pedido.getValorEstimado()),
                usuario.getNome());
        return pedido;
    }

    @Transactional
    public Pedido iniciarAnalise(Long pedidoId, Agente agente) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new IllegalArgumentException("Pedido não encontrado."));
        Status anterior = pedido.getStatus();
        pedido.setStatus(Status.EM_ANALISE);
        pedido.setAgenteAvaliador(agente);
        pedido = pedidoRepository.save(pedido);

        registrarHistorico(pedido, anterior, Status.EM_ANALISE,
                "Análise financeira iniciada por " + agente.getRazaoSocial() + ".",
                agente.getNome());
        return pedido;
    }

    @Transactional
    public Contrato aprovarPedido(Long pedidoId, Agente agente, String parecerFinanceiro,
                                  Double taxaJurosCustom, Integer parcelasCustom) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new IllegalArgumentException("Pedido não encontrado."));

        if (pedido.getStatus() == Status.CANCELADO || pedido.getStatus() == Status.FINALIZADO) {
            throw new IllegalStateException("Não é possível aprovar um pedido cancelado ou finalizado.");
        }

        Status anterior = pedido.getStatus();
        boolean comCredito = pedido.isSolicitarCredito();
        int parcelas = (parcelasCustom != null && parcelasCustom > 0)
                ? parcelasCustom
                : (pedido.getParcelasDesejadas() != null ? pedido.getParcelasDesejadas() : 1);
        double taxa = comCredito
                ? (taxaJurosCustom != null ? taxaJurosCustom : (agente.getTaxaJurosPadrao() != null ? agente.getTaxaJurosPadrao() : 1.99))
                : 0.0;

        Map<String, Object> sim = simularValor(
                pedido.getAutomovel().getValorDiaria(),
                pedido.getDataInicio(),
                pedido.getDataFim(),
                pedido.isIncluirSeguro(),
                comCredito,
                parcelas,
                taxa
        );

        double valorFinal = (Double) sim.get("valorTotal");
        double valorParcela = (Double) sim.get("valorParcela");

        pedido.setStatus(Status.APROVADO);
        pedido.setAgenteAvaliador(agente);
        pedido.setParecerFinanceiro(parecerFinanceiro != null && !parecerFinanceiro.isBlank()
                ? parecerFinanceiro : "Aprovado após análise cadastral e financeira.");
        pedido.setValorEstimado(valorFinal);
        pedido.setParcelasDesejadas(parcelas);
        pedidoRepository.save(pedido);

        Contrato contrato = pedido.getContrato() != null ? pedido.getContrato() : new Contrato();
        contrato.setPedido(pedido);
        contrato.setAgente(agente);
        contrato.setNumeroContrato("CTR-" + LocalDate.now().getYear() + "-" + String.format("%04d", pedido.getId()));
        contrato.setTipoContrato(comCredito ? TipoContrato.CONTRATO_CREDITO : TipoContrato.LOCACAO_SIMPLES);
        contrato.setValor(valorFinal);
        contrato.setTaxaJuros(taxa);
        contrato.setParcelas(parcelas);
        contrato.setValorParcela(valorParcela);
        contrato.setDataEmissao(LocalDate.now());
        contrato.setDataVencimento(pedido.getDataFim().plusDays(5));
        contrato.setTermo(gerarTermoContrato(pedido, agente, contrato));

        contrato = contratoRepository.save(contrato);

        registrarHistorico(pedido, anterior, Status.APROVADO,
                "Pedido aprovado por " + agente.getRazaoSocial() + ". Contrato " + contrato.getNumeroContrato() + " emitido.",
                agente.getNome());
        return contrato;
    }

    @Transactional
    public Pedido rejeitarPedido(Long pedidoId, Agente agente, String motivo) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new IllegalArgumentException("Pedido não encontrado."));
        Status anterior = pedido.getStatus();
        pedido.setStatus(Status.REJEITADO);
        pedido.setAgenteAvaliador(agente);
        pedido.setMotivoRejeicao(motivo != null && !motivo.isBlank() ? motivo : "Critérios financeiros não atendidos.");
        pedido.setParecerFinanceiro(pedido.getMotivoRejeicao());
        pedido = pedidoRepository.save(pedido);

        registrarHistorico(pedido, anterior, Status.REJEITADO,
                "Pedido rejeitado: " + pedido.getMotivoRejeicao(),
                agente.getNome());
        return pedido;
    }

    @Transactional
    public Pedido cancelarPedido(Long pedidoId, Usuario usuario, String motivo) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new IllegalArgumentException("Pedido não encontrado."));
        if (!pedido.isCancelavel()) {
            throw new IllegalStateException("Este pedido não pode mais ser cancelado.");
        }
        Status anterior = pedido.getStatus();
        pedido.setStatus(Status.CANCELADO);
        if (pedido.getAutomovel() != null) {
            pedido.getAutomovel().setDisponivel(true);
            automovelRepository.save(pedido.getAutomovel());
        }
        pedido = pedidoRepository.save(pedido);

        registrarHistorico(pedido, anterior, Status.CANCELADO,
                "Pedido cancelado" + (motivo != null && !motivo.isBlank() ? ": " + motivo : "."),
                usuario.getNome());
        return pedido;
    }

    @Transactional
    public Contrato assinarContrato(Long contratoId, Cliente cliente) {
        Contrato contrato = contratoRepository.findById(contratoId)
                .orElseThrow(() -> new IllegalArgumentException("Contrato não encontrado."));

        if (contrato.getPedido().getCliente().getId() != cliente.getId()) {
            throw new SecurityException("Você não tem permissão para assinar este contrato.");
        }

        contrato.setAssinado(true);
        contrato.setAssinadoEm(LocalDateTime.now());
        contratoRepository.save(contrato);

        Pedido pedido = contrato.getPedido();
        Status anterior = pedido.getStatus();
        pedido.setStatus(Status.ATIVO);
        pedidoRepository.save(pedido);

        Automovel auto = pedido.getAutomovel();
        auto.setDisponivel(false);
        automovelRepository.save(auto);

        registrarHistorico(pedido, anterior, Status.ATIVO,
                "Contrato " + contrato.getNumeroContrato() + " assinado digitalmente pelo cliente. Veículo liberado.",
                cliente.getNome());
        return contrato;
    }

    @Transactional
    public Pedido finalizarPedido(Long pedidoId, Agente agente) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new IllegalArgumentException("Pedido não encontrado."));
        Status anterior = pedido.getStatus();
        pedido.setStatus(Status.FINALIZADO);
        pedidoRepository.save(pedido);

        Automovel auto = pedido.getAutomovel();
        if (auto != null) {
            auto.setDisponivel(true);
            automovelRepository.save(auto);
        }

        registrarHistorico(pedido, anterior, Status.FINALIZADO,
                "Locação encerrada e veículo devolvido à frota disponível.",
                agente.getNome());
        return pedido;
    }

    public void registrarHistorico(Pedido pedido, Status anterior, Status novo, String descricao, String responsavel) {
        HistoricoPedido hist = new HistoricoPedido(pedido, anterior, novo, descricao, responsavel);
        historicoPedidoRepository.save(hist);
    }

    private String gerarTermoContrato(Pedido pedido, Agente agente, Contrato contrato) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        Cliente c = pedido.getCliente();
        Automovel a = pedido.getAutomovel();
        StringBuilder sb = new StringBuilder();
        sb.append("INSTRUMENTO PARTICULAR DE ").append(contrato.getTipoContrato().getDescricao().toUpperCase()).append("\n\n");
        sb.append("LOCATÁRIO: ").append(c.getNome())
          .append(", CPF nº ").append(c.getCpf() != null ? c.getCpf() : "não informado")
          .append(", RG nº ").append(c.getRg() != null ? c.getRg() : "não informado")
          .append(", residente em ").append(c.getEndereco() != null ? c.getEndereco() : "endereço cadastrado").append(".\n");
        sb.append("AGENTE RESPONSÁVEL: ").append(agente.getRazaoSocial())
          .append(" (").append(agente.getTipoAgente().getDescricao()).append("), CNPJ nº ").append(agente.getCnpj()).append(".\n\n");
        sb.append("CLÁUSULA 1ª - DO OBJETO: Locação do veículo ")
          .append(a.getMarca()).append(" ").append(a.getModelo()).append(" ").append(a.getAno())
          .append(", placa ").append(a.getPlaca()).append(", matrícula ").append(a.getMatricula()).append(".\n");
        sb.append("CLÁUSULA 2ª - DO PRAZO: Vigência de ")
          .append(pedido.getDataInicio().format(fmt)).append(" até ").append(pedido.getDataFim().format(fmt))
          .append(" (").append(pedido.getQuantidadeDias()).append(" diária(s)).\n");
        sb.append("CLÁUSULA 3ª - DO VALOR E CONDIÇÕES FINANCEIRAS: Valor total de R$ ")
          .append(String.format("%.2f", contrato.getValor()))
          .append(", dividido em ").append(contrato.getParcelas()).append("x de R$ ")
          .append(String.format("%.2f", contrato.getValorParcela()));
        if (contrato.getTipoContrato() == TipoContrato.CONTRATO_CREDITO) {
            sb.append(" (taxa de juros de ").append(String.format("%.2f", contrato.getTaxaJuros())).append("% a.m. sob contrato de crédito vinculado)");
        }
        sb.append(".\n");
        sb.append("CLÁUSULA 4ª - PROTEÇÃO E DEVOLUÇÃO: ")
          .append(pedido.isIncluirSeguro() ? "Cobertura de seguro total inclusa. " : "Sem seguro adicional contratado. ")
          .append("O veículo deverá ser devolvido nas mesmas condições de conservação na data estipulada.");
        return sb.toString();
    }

    private double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
