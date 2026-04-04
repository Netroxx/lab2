package aluguelCarros.model;


import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;

@Entity
@PrimaryKeyJoinColumn(name="id")
public class Agente extends Usuario {

    private String CNPJ;

    public Agente(String nome, String email, String senha, String cNPJ) {
        super(nome, email, senha);
        CNPJ = cNPJ;
    }

    public String getCNPJ() {
        return CNPJ;
    }
 
}
