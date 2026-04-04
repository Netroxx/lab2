package aluguelCarros.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "rendimento")
public class Rendimento {

    private String entidadeEmpregadora;
    private double valor;
    private Cliente cliente; // essa variavel representa que cada rendimento tem seu proprio cliente

    public Rendimento(String entidadeEmpregadora, double valor, Cliente cliente) {
        this.entidadeEmpregadora = entidadeEmpregadora;
        this.valor = valor;
        this.cliente = cliente;
    }

    public String getEntidadeEmpregadora() {
        return entidadeEmpregadora;
    }

    public void setEntidadeEmpregadora(String entidadeEmpregadora) {
        this.entidadeEmpregadora = entidadeEmpregadora;
    }

    public double getValor() {
        return valor;
    }

    public void setValor(double valor) {
        this.valor = valor;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    



    
}
