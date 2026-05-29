package gestao.projetos.enums;

public enum StatusTarefa {
    PENDENTE("Pendente"),
    EM_ANDAMENTO("Em Andamento"),
    CONCLUIDA("Concluida"),
    CANCELADA("Cancelada");

    private final String descricao;

    // o construtor recebe o texto amigavel de cada status
    StatusTarefa(String descricao) {
        this.descricao = descricao;
    }

    // devolve o texto do status para poder exibir na tela
    public String getDescricao() {
        return descricao;
    }

    // assim quando imprimir o status aparece "Concluida" e nao "CONCLUIDA"
    @Override
    public String toString() {
        return descricao;
    }
}
