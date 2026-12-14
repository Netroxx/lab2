package aluguelCarros.enums;

public enum CategoriaAutomovel {
    ECONOMICO("Econômico"),
    SEDAN("Sedan"),
    SUV("SUV"),
    LUXO("Luxo"),
    ELETRICO("Elétrico"),
    UTILITARIO("Utilitário");

    private final String descricao;

    CategoriaAutomovel(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
