package gestao.projetos.service;

import gestao.projetos.enums.StatusTarefa;
import gestao.projetos.model.Projeto;
import gestao.projetos.model.Tarefa;
import gestao.projetos.model.Usuario;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class GerenciadorTarefas {

    private final List<Tarefa> tarefas;
    private int proximoId;

    // inicia com a lista de tarefas vazia
    public GerenciadorTarefas() {
        this.tarefas = new ArrayList<>();
        this.proximoId = 1;
    }

    // cria a tarefa e ja adiciona na lista do projeto tambem
    // assim os dados ficam sincronizados nos dois lugares
    public Tarefa cadastrar(String nome, String descricao, LocalDate dataInicio,
                            LocalDate dataTermino, Usuario responsavel, Projeto projeto) {
        Tarefa tarefa = new Tarefa(proximoId++, nome, descricao, dataInicio, dataTermino, responsavel, projeto);
        tarefas.add(tarefa);
        projeto.adicionarTarefa(tarefa);
        return tarefa;
    }

    // retorna todas as tarefas cadastradas no sistema
    public List<Tarefa> listarTodas() {
        return new ArrayList<>(tarefas);
    }

    // filtra as tarefas pelo id do projeto ao qual pertencem
    public List<Tarefa> listarPorProjeto(int projetoId) {
        List<Tarefa> resultado = new ArrayList<>();
        for (Tarefa t : tarefas) {
            if (t.getProjeto().getId() == projetoId) {
                resultado.add(t);
            }
        }
        return resultado;
    }

    // busca todas as tarefas de um colaborador especifico
    // verifica se o responsavel nao e null antes de comparar para evitar erro
    public List<Tarefa> listarPorResponsavel(int usuarioId) {
        List<Tarefa> resultado = new ArrayList<>();
        for (Tarefa t : tarefas) {
            if (t.getResponsavel() != null && t.getResponsavel().getId() == usuarioId) {
                resultado.add(t);
            }
        }
        return resultado;
    }

    // encontra uma tarefa pelo id
    public Optional<Tarefa> buscarPorId(int id) {
        return tarefas.stream().filter(t -> t.getId() == id).findFirst();
    }

    // atualiza todos os campos da tarefa de uma vez
    public boolean atualizar(int id, String nome, String descricao,
                             LocalDate dataTermino, StatusTarefa status, Usuario responsavel) {
        Optional<Tarefa> opt = buscarPorId(id);
        if (opt.isPresent()) {
            Tarefa t = opt.get();
            t.setNome(nome);
            t.setDescricao(descricao);
            t.setDataTermino(dataTermino);
            t.setStatus(status);
            t.setResponsavel(responsavel);
            return true;
        }
        return false;
    }

    // muda apenas o status da tarefa sem mexer nos outros campos
    // esse metodo e util para o colaborador que so precisa atualizar o andamento
    public boolean atualizarStatus(int id, StatusTarefa status) {
        Optional<Tarefa> opt = buscarPorId(id);
        if (opt.isPresent()) {
            opt.get().setStatus(status);
            return true;
        }
        return false;
    }

    // remove a tarefa da lista geral e tambem da lista do projeto
    // precisa remover dos dois lugares para nao deixar referencia quebrada
    public boolean remover(int id) {
        Optional<Tarefa> opt = buscarPorId(id);
        if (opt.isPresent()) {
            Tarefa t = opt.get();
            t.getProjeto().removerTarefa(t);
            tarefas.removeIf(tarefa -> tarefa.getId() == id);
            return true;
        }
        return false;
    }
}
