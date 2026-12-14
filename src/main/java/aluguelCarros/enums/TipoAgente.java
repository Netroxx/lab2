package aluguelCarros.enums;

public enum TipoAgente {
    EMPRESA("Empresa Locadora"),
    BANCO("Instituição Bancária");

    private final String descricao;

    TipoAgente(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
