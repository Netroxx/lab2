package aluguelCarros.model;

import aluguelCarros.enums.Role;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@PrimaryKeyJoinColumn(name = "id")
public class Cliente extends Usuario {

    private String rg;

    @Column(unique = true)
    private String cpf;

    private String endereco;
    private String profissao;
    private String cnh;

    @OneToMany(mappedBy = "cliente", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<Rendimento> rendimentos = new ArrayList<>();

    @OneToMany(mappedBy = "cliente")
    private List<Pedido> pedidos = new ArrayList<>();

    public Cliente() {
        super();
        setRole(Role.CLIENTE);
    }

    public Cliente(String nome, String email, String senha, String rg, String cpf, String endereco, String profissao) {
        super(nome, email, senha);
        setRole(Role.CLIENTE);
        this.rg = rg;
        this.cpf = cpf;
        this.endereco = endereco;
        this.profissao = profissao;
    }

    public double getRendaTotal() {
        if (rendimentos == null || rendimentos.isEmpty()) {
            return 0.0;
        }
        return rendimentos.stream().mapToDouble(Rendimento::getValor).sum();
    }

    public int getScoreCredito() {
        double renda = getRendaTotal();
        int fontes = rendimentos == null ? 0 : rendimentos.size();
        int base = 350;
        if (renda >= 15000) base += 450;
        else if (renda >= 10000) base += 380;
        else if (renda >= 6000) base += 300;
        else if (renda >= 3500) base += 200;
        else if (renda > 0) base += 100;

        base += Math.min(fontes * 40, 120);
        if (cnh != null && !cnh.isBlank()) base += 30;
        return Math.min(base, 950);
    }

    public String getFaixaRisco() {
        int score = getScoreCredito();
        if (score >= 750) return "BAIXO";
        if (score >= 550) return "MÉDIO";
        return "ALTO";
    }

    public String getRg() {
        return rg;
    }

    public void setRg(String rg) {
        this.rg = rg;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    public String getProfissao() {
        return profissao;
    }

    public void setProfissao(String profissao) {
        this.profissao = profissao;
    }

    public String getCnh() {
        return cnh;
    }

    public void setCnh(String cnh) {
        this.cnh = cnh;
    }

    public List<Rendimento> getRendimentos() {
        return rendimentos;
    }

    public void setRendimentos(List<Rendimento> rendimentos) {
        this.rendimentos = rendimentos;
    }

    public List<Pedido> getPedidos() {
        return pedidos;
    }

    public void setPedidos(List<Pedido> pedidos) {
        this.pedidos = pedidos;
    }
}
