package gestao.projetos.enums;

public enum StatusProjeto {
    PLANEJADO("Planejado"),
    EM_ANDAMENTO("Em Andamento"),
    CONCLUIDO("Concluido"),
    CANCELADO("Cancelado");

    private final String descricao;

    // o construtor guarda o texto que vai ser exibido para cada status
    StatusProjeto(String descricao) {
        this.descricao = descricao;
    }

    // retorna o nome do status de forma legivel, util para exibir no relatorio
    public String getDescricao() {
        return descricao;
    }

    // sobrescrevo o toString para exibir "Em Andamento" em vez de "EM_ANDAMENTO"
    @Override
    public String toString() {
        return descricao;
    }
}
