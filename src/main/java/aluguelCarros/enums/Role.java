package aluguelCarros.enums;

public enum Role {
    CLIENTE("Cliente"),
    AGENTE("Agente Financeiro / Empresa"),
    ADMIN("Administrador");

    private final String descricao;

    Role(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
