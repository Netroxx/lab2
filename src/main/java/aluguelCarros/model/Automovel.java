package aluguelCarros.model;

import aluguelCarros.enums.CategoriaAutomovel;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "automovel")
public class Automovel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(unique = true)
    private String matricula;

    private int ano;

    @Column(nullable = false)
    private String marca;

    @Column(nullable = false)
    private String modelo;

    @Column(nullable = false, unique = true)
    private String placa;

    @Enumerated(EnumType.STRING)
    private CategoriaAutomovel categoria = CategoriaAutomovel.SEDAN;

    private String cor = "Prata";
    private String cambio = "Automático";
    private String combustivel = "Flex";
    private Double valorDiaria = 189.90;
    private boolean disponivel = true;
    private Integer quilometragem = 15000;
    private String imagemUrl;

    @Column(length = 1000)
    private String descricao;

    @OneToMany(mappedBy = "automovel", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<Avaliacao> avaliacoes = new ArrayList<>();

    public Automovel() {
    }

    public Automovel(int ano, String marca, String modelo, String placa) {
        this.ano = ano;
        this.marca = marca;
        this.modelo = modelo;
        this.placa = placa;
        this.matricula = "MAT-" + placa;
    }

    public double getMediaAvaliacoes() {
        if (avaliacoes == null || avaliacoes.isEmpty()) {
            return 4.8;
        }
        return Math.round(avaliacoes.stream().mapToInt(Avaliacao::getNota).average().orElse(4.8) * 10.0) / 10.0;
    }

    public int getTotalAvaliacoes() {
        return avaliacoes == null ? 0 : avaliacoes.size();
    }

    public String getNomeCompleto() {
        return marca + " " + modelo + " (" + ano + ")";
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public int getAno() {
        return ano;
    }

    public void setAno(int ano) {
        this.ano = ano;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String placa) {
        this.placa = placa;
    }

    public CategoriaAutomovel getCategoria() {
        return categoria;
    }

    public void setCategoria(CategoriaAutomovel categoria) {
        this.categoria = categoria;
    }

    public String getCor() {
        return cor;
    }

    public void setCor(String cor) {
        this.cor = cor;
    }

    public String getCambio() {
        return cambio;
    }

    public void setCambio(String cambio) {
        this.cambio = cambio;
    }

    public String getCombustivel() {
        return combustivel;
    }

    public void setCombustivel(String combustivel) {
        this.combustivel = combustivel;
    }

    public Double getValorDiaria() {
        return valorDiaria;
    }

    public void setValorDiaria(Double valorDiaria) {
        this.valorDiaria = valorDiaria;
    }

    public boolean isDisponivel() {
        return disponivel;
    }

    public void setDisponivel(boolean disponivel) {
        this.disponivel = disponivel;
    }

    public Integer getQuilometragem() {
        return quilometragem;
    }

    public void setQuilometragem(Integer quilometragem) {
        this.quilometragem = quilometragem;
    }

    public String getImagemUrl() {
        return imagemUrl;
    }

    public void setImagemUrl(String imagemUrl) {
        this.imagemUrl = imagemUrl;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public List<Avaliacao> getAvaliacoes() {
        return avaliacoes;
    }

    public void setAvaliacoes(List<Avaliacao> avaliacoes) {
        this.avaliacoes = avaliacoes;
    }
}
