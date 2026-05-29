package gestao.projetos.model;

import gestao.projetos.enums.StatusTarefa;
import java.time.LocalDate;

public class Tarefa {

    private int id;
    private String nome;
    private String descricao;
    private LocalDate dataInicio;
    private LocalDate dataTermino;
    private StatusTarefa status;
    private Usuario responsavel;
    private Projeto projeto;

    // toda tarefa comeca com status PENDENTE quando e criada
    // o responsavel pode ser null se ninguem for atribuido ainda
    public Tarefa(int id, String nome, String descricao, LocalDate dataInicio,
                  LocalDate dataTermino, Usuario responsavel, Projeto projeto) {
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.dataInicio = dataInicio;
        this.dataTermino = dataTermino;
        this.status = StatusTarefa.PENDENTE;
        this.responsavel = responsavel;
        this.projeto = projeto;
    }

    // getters e setters para acessar e alterar os dados da tarefa
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public LocalDate getDataInicio() { return dataInicio; }
    public void setDataInicio(LocalDate dataInicio) { this.dataInicio = dataInicio; }

    public LocalDate getDataTermino() { return dataTermino; }
    public void setDataTermino(LocalDate dataTermino) { this.dataTermino = dataTermino; }

    public StatusTarefa getStatus() { return status; }
    public void setStatus(StatusTarefa status) { this.status = status; }

    public Usuario getResponsavel() { return responsavel; }
    public void setResponsavel(Usuario responsavel) { this.responsavel = responsavel; }

    public Projeto getProjeto() { return projeto; }
    public void setProjeto(Projeto projeto) { this.projeto = projeto; }

    // formata a tarefa para exibicao numa linha
    // verifica se tem responsavel antes de tentar pegar o nome, para evitar erro de null
    @Override
    public String toString() {
        String nomeResponsavel = responsavel != null ? responsavel.getNomeCompleto() : "Nao atribuido";
        return String.format("[%d] %-25s | Status: %-12s | Prazo: %s | Responsavel: %s",
                id, nome, status, dataTermino, nomeResponsavel);
    }
}
