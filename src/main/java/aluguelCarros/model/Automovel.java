package aluguelCarros.model;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity // marca como uma entidade JPA
@Table(name = "automovel") // nome da tabela no banco de dados
public class Automovel {

    private int ano;
    private String marca;
    private String modelo;
    private String placa;


    public Automovel(int ano, String marca, String modelo, String placa) {
        this.ano = ano;
        this.marca = marca;
        this.modelo = modelo;
        this.placa = placa;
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

}
