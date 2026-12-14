package aluguelCarros.enums;

public enum Status {
    PENDENTE("Pendente", "badge-warning"),
    EM_ANALISE("Em Análise", "badge-info"),
    APROVADO("Aprovado", "badge-success"),
    REJEITADO("Rejeitado", "badge-danger"),
    ATIVO("Em Andamento", "badge-primary"),
    FINALIZADO("Finalizado", "badge-neutral"),
    CANCELADO("Cancelado", "badge-muted");

    private final String descricao;
    private final String cssClass;

    Status(String descricao, String cssClass) {
        this.descricao = descricao;
        this.cssClass = cssClass;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getCssClass() {
        return cssClass;
    }
}
