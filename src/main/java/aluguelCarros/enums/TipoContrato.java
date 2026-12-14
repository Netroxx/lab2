package aluguelCarros.enums;

public enum TipoContrato {
    LOCACAO_SIMPLES("Locação Direta"),
    CONTRATO_CREDITO("Contrato com Crédito Bancário");

    private final String descricao;

    TipoContrato(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
