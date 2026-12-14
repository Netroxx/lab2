package aluguelCarros.model;

import aluguelCarros.enums.Role;
import aluguelCarros.enums.TipoAgente;
import jakarta.persistence.*;

@Entity
@PrimaryKeyJoinColumn(name = "id")
public class Agente extends Usuario {

    @Column(name = "cnpj", unique = true)
    private String cnpj;

    private String razaoSocial;

    @Enumerated(EnumType.STRING)
    private TipoAgente tipoAgente = TipoAgente.EMPRESA;

    private Double taxaJurosPadrao = 1.99;

    public Agente() {
        super();
        setRole(Role.AGENTE);
    }

    public Agente(String nome, String email, String senha, String cnpj) {
        super(nome, email, senha);
        setRole(Role.AGENTE);
        this.cnpj = cnpj;
        this.razaoSocial = nome;
    }

    public Agente(String nome, String email, String senha, String cnpj, String razaoSocial, TipoAgente tipoAgente, Double taxaJurosPadrao) {
        super(nome, email, senha);
        setRole(Role.AGENTE);
        this.cnpj = cnpj;
        this.razaoSocial = razaoSocial;
        this.tipoAgente = tipoAgente;
        this.taxaJurosPadrao = taxaJurosPadrao;
    }

    public String getCNPJ() {
        return cnpj;
    }

    public String getCnpj() {
        return cnpj;
    }

    public void setCnpj(String cnpj) {
        this.cnpj = cnpj;
    }

    public String getRazaoSocial() {
        return razaoSocial;
    }

    public void setRazaoSocial(String razaoSocial) {
        this.razaoSocial = razaoSocial;
    }

    public TipoAgente getTipoAgente() {
        return tipoAgente;
    }

    public void setTipoAgente(TipoAgente tipoAgente) {
        this.tipoAgente = tipoAgente;
    }

    public Double getTaxaJurosPadrao() {
        return taxaJurosPadrao;
    }

    public void setTaxaJurosPadrao(Double taxaJurosPadrao) {
        this.taxaJurosPadrao = taxaJurosPadrao;
    }
}
