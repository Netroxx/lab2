package aluguelCarros.model;

import aluguelCarros.enums.Status;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pedido")
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private LocalDate data = LocalDate.now();
    private LocalDate dataInicio;
    private LocalDate dataFim;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.PENDENTE;

    private Double valorEstimado = 0.0;
    private boolean solicitarCredito = false;
    private Integer parcelasDesejadas = 1;
    private boolean incluirSeguro = true;

    @Column(length = 1000)
    private String observacoes;

    @Column(length = 1000)
    private String parecerFinanceiro;

    @Column(length = 500)
    private String motivoRejeicao;

    private LocalDateTime atualizadoEm = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "automovel_id")
    private Automovel automovel;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "agente_id")
    private Agente agenteAvaliador;

    @OneToOne(mappedBy = "pedido", cascade = CascadeType.ALL)
    private Contrato contrato;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("dataHora DESC")
    private List<HistoricoPedido> historico = new ArrayList<>();

    public Pedido() {
    }

    public Pedido(LocalDate data, Status status) {
        this.data = data;
        this.status = status;
    }

    public long getQuantidadeDias() {
        if (dataInicio == null || dataFim == null) {
            return 1;
        }
        long dias = ChronoUnit.DAYS.between(dataInicio, dataFim);
        return Math.max(dias, 1);
    }

    public double getComprometimentoRenda() {
        if (cliente == null || cliente.getRendaTotal() <= 0 || valorEstimado == null) {
            return 100.0;
        }
        int parcelas = (parcelasDesejadas != null && parcelasDesejadas > 0) ? parcelasDesejadas : 1;
        double valorMensal = valorEstimado / parcelas;
        return Math.min(Math.round((valorMensal / cliente.getRendaTotal()) * 1000.0) / 10.0, 100.0);
    }

    public boolean isEditavel() {
        return status == Status.PENDENTE || status == Status.EM_ANALISE;
    }

    public boolean isCancelavel() {
        return status == Status.PENDENTE || status == Status.EM_ANALISE || status == Status.APROVADO;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public LocalDate getDataInicio() {
        return dataInicio;
    }

    public void setDataInicio(LocalDate dataInicio) {
        this.dataInicio = dataInicio;
    }

    public LocalDate getDataFim() {
        return dataFim;
    }

    public void setDataFim(LocalDate dataFim) {
        this.dataFim = dataFim;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
        this.atualizadoEm = LocalDateTime.now();
    }

    public Double getValorEstimado() {
        return valorEstimado;
    }

    public void setValorEstimado(Double valorEstimado) {
        this.valorEstimado = valorEstimado;
    }

    public boolean isSolicitarCredito() {
        return solicitarCredito;
    }

    public void setSolicitarCredito(boolean solicitarCredito) {
        this.solicitarCredito = solicitarCredito;
    }

    public Integer getParcelasDesejadas() {
        return parcelasDesejadas;
    }

    public void setParcelasDesejadas(Integer parcelasDesejadas) {
        this.parcelasDesejadas = parcelasDesejadas;
    }

    public boolean isIncluirSeguro() {
        return incluirSeguro;
    }

    public void setIncluirSeguro(boolean incluirSeguro) {
        this.incluirSeguro = incluirSeguro;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    public String getParecerFinanceiro() {
        return parecerFinanceiro;
    }

    public void setParecerFinanceiro(String parecerFinanceiro) {
        this.parecerFinanceiro = parecerFinanceiro;
    }

    public String getMotivoRejeicao() {
        return motivoRejeicao;
    }

    public void setMotivoRejeicao(String motivoRejeicao) {
        this.motivoRejeicao = motivoRejeicao;
    }

    public LocalDateTime getAtualizadoEm() {
        return atualizadoEm;
    }

    public void setAtualizadoEm(LocalDateTime atualizadoEm) {
        this.atualizadoEm = atualizadoEm;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Automovel getAutomovel() {
        return automovel;
    }

    public void setAutomovel(Automovel automovel) {
        this.automovel = automovel;
    }

    public Agente getAgenteAvaliador() {
        return agenteAvaliador;
    }

    public void setAgenteAvaliador(Agente agenteAvaliador) {
        this.agenteAvaliador = agenteAvaliador;
    }

    public Contrato getContrato() {
        return contrato;
    }

    public void setContrato(Contrato contrato) {
        this.contrato = contrato;
    }

    public List<HistoricoPedido> getHistorico() {
        return historico;
    }

    public void setHistorico(List<HistoricoPedido> historico) {
        this.historico = historico;
    }
}
