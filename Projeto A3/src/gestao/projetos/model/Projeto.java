package gestao.projetos.model;

import gestao.projetos.enums.StatusProjeto;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Projeto {

    private int id;
    private String nome;
    private String descricao;
    private LocalDate dataInicio;
    private LocalDate dataTerminoPrevista;
    private StatusProjeto status;
    private Usuario gerente;
    private List<Equipe> equipes;
    private List<Tarefa> tarefas;

    // todo projeto comeca com status PLANEJADO e com as listas de equipes e tarefas vazias
    // o gerente e um objeto Usuario, essa e a associacao que o professor pediu
    public Projeto(int id, String nome, String descricao, LocalDate dataInicio,
                   LocalDate dataTerminoPrevista, Usuario gerente) {
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.dataInicio = dataInicio;
        this.dataTerminoPrevista = dataTerminoPrevista;
        this.status = StatusProjeto.PLANEJADO;
        this.gerente = gerente;
        this.equipes = new ArrayList<>();
        this.tarefas = new ArrayList<>();
    }

    // getters e setters dos atributos basicos
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public LocalDate getDataInicio() { return dataInicio; }
    public void setDataInicio(LocalDate dataInicio) { this.dataInicio = dataInicio; }

    public LocalDate getDataTerminoPrevista() { return dataTerminoPrevista; }

    // esse setter tem uma validacao especial para garantir que a data de termino
    // seja sempre depois da data de inicio, se nao for lanca uma excecao
    public void setDataTerminoPrevista(LocalDate dataTerminoPrevista) {
        if (!dataTerminoPrevista.isAfter(this.dataInicio)) {
            throw new IllegalArgumentException("Data de termino deve ser posterior a data de inicio.");
        }
        this.dataTerminoPrevista = dataTerminoPrevista;
    }

    public StatusProjeto getStatus() { return status; }
    public void setStatus(StatusProjeto status) { this.status = status; }

    public Usuario getGerente() { return gerente; }
    public void setGerente(Usuario gerente) { this.gerente = gerente; }

    // retorna a lista de equipes alocadas no projeto
    public List<Equipe> getEquipes() { return equipes; }

    // adiciona uma equipe na lista do projeto
    public void adicionarEquipe(Equipe equipe) { this.equipes.add(equipe); }

    // remove uma equipe da lista do projeto
    public void removerEquipe(Equipe equipe) { this.equipes.remove(equipe); }

    // retorna a lista de tarefas do projeto
    public List<Tarefa> getTarefas() { return tarefas; }

    // adiciona uma tarefa na lista do projeto
    public void adicionarTarefa(Tarefa tarefa) { this.tarefas.add(tarefa); }

    // remove uma tarefa da lista do projeto
    public void removerTarefa(Tarefa tarefa) { this.tarefas.remove(tarefa); }

    // formata os dados principais do projeto numa linha para exibir no console
    @Override
    public String toString() {
        return String.format("[%d] %-25s | Status: %-12s | Inicio: %s | Termino: %s | Gerente: %s",
                id, nome, status, dataInicio, dataTerminoPrevista, gerente.getNomeCompleto());
    }
}
