package gestao.projetos.service;

import gestao.projetos.enums.StatusTarefa;
import gestao.projetos.model.Equipe;
import gestao.projetos.model.Projeto;
import gestao.projetos.model.Tarefa;

import java.util.List;

public class RelatorioService {

    private final GerenciadorProjetos gerenciadorProjetos;
    private final GerenciadorTarefas gerenciadorTarefas;

    // o servico de relatorios depende dos outros dois gerenciadores para buscar os dados
    // por isso recebe eles pelo construtor em vez de criar novos
    public RelatorioService(GerenciadorProjetos gerenciadorProjetos,
                            GerenciadorTarefas gerenciadorTarefas) {
        this.gerenciadorProjetos = gerenciadorProjetos;
        this.gerenciadorTarefas = gerenciadorTarefas;
    }

    // gera um relatorio detalhado de um projeto especifico
    // conta as tarefas por status e calcula o percentual de conclusao
    public String gerarRelatorioProjeto(int projetoId) {
        Projeto projeto = gerenciadorProjetos.buscarPorId(projetoId).orElse(null);
        if (projeto == null) {
            return "Projeto nao encontrado.";
        }

        List<Tarefa> tarefas = gerenciadorTarefas.listarPorProjeto(projetoId);

        // uso stream com filter para contar as tarefas de cada status
        long concluidas = tarefas.stream().filter(t -> t.getStatus() == StatusTarefa.CONCLUIDA).count();
        long emAndamento = tarefas.stream().filter(t -> t.getStatus() == StatusTarefa.EM_ANDAMENTO).count();
        long pendentes = tarefas.stream().filter(t -> t.getStatus() == StatusTarefa.PENDENTE).count();
        long canceladas = tarefas.stream().filter(t -> t.getStatus() == StatusTarefa.CANCELADA).count();

        // evita divisao por zero quando nao ha tarefas cadastradas
        double percentual = tarefas.isEmpty() ? 0.0 : (double) concluidas / tarefas.size() * 100.0;

        // uso StringBuilder para montar o texto do relatorio parte por parte
        StringBuilder sb = new StringBuilder();
        sb.append("\n================================================\n");
        sb.append("            RELATORIO DO PROJETO\n");
        sb.append("================================================\n");
        sb.append(String.format("Projeto     : %s\n", projeto.getNome()));
        sb.append(String.format("Status      : %s\n", projeto.getStatus()));
        sb.append(String.format("Gerente     : %s\n", projeto.getGerente().getNomeCompleto()));
        sb.append(String.format("Inicio      : %s\n", projeto.getDataInicio()));
        sb.append(String.format("Termino     : %s\n", projeto.getDataTerminoPrevista()));
        sb.append(String.format("Descricao   : %s\n", projeto.getDescricao()));
        sb.append("\n--- Equipes Alocadas ---\n");
        if (projeto.getEquipes().isEmpty()) {
            sb.append("  Nenhuma equipe alocada.\n");
        } else {
            for (Equipe e : projeto.getEquipes()) {
                sb.append(String.format("  * %s (%d membros)\n", e.getNome(), e.getMembros().size()));
            }
        }
        sb.append("\n--- Desempenho das Tarefas ---\n");
        sb.append(String.format("  Total       : %d\n", tarefas.size()));
        sb.append(String.format("  Concluidas  : %d\n", concluidas));
        sb.append(String.format("  Em andamento: %d\n", emAndamento));
        sb.append(String.format("  Pendentes   : %d\n", pendentes));
        sb.append(String.format("  Canceladas  : %d\n", canceladas));
        sb.append(String.format("  Progresso   : %.1f%%\n", percentual));
        sb.append("\n--- Lista de Tarefas ---\n");
        if (tarefas.isEmpty()) {
            sb.append("  Nenhuma tarefa cadastrada.\n");
        } else {
            for (Tarefa t : tarefas) {
                String resp = t.getResponsavel() != null ? t.getResponsavel().getNomeCompleto() : "Nao atribuido";
                sb.append(String.format("  [%-12s] %-25s | Prazo: %s | %s\n",
                        t.getStatus(), t.getNome(), t.getDataTermino(), resp));
            }
        }
        sb.append("================================================\n");
        return sb.toString();
    }

    // gera um resumo de todos os projetos com o progresso de cada um
    public String gerarRelatorioGeral() {
        List<Projeto> projetos = gerenciadorProjetos.listarTodos();
        StringBuilder sb = new StringBuilder();
        sb.append("\n================================================\n");
        sb.append("         RELATORIO GERAL DE PROJETOS\n");
        sb.append("================================================\n");
        sb.append(String.format("Total de projetos cadastrados: %d\n", projetos.size()));
        sb.append("\n");
        for (Projeto p : projetos) {
            // para cada projeto busca as tarefas e calcula o progresso individualmente
            List<Tarefa> tarefas = gerenciadorTarefas.listarPorProjeto(p.getId());
            long concluidas = tarefas.stream().filter(t -> t.getStatus() == StatusTarefa.CONCLUIDA).count();
            double pct = tarefas.isEmpty() ? 0.0 : (double) concluidas / tarefas.size() * 100.0;
            sb.append(String.format("  [%-12s] %-25s | Gerente: %-20s | Progresso: %.1f%%\n",
                    p.getStatus(), p.getNome(), p.getGerente().getNomeCompleto(), pct));
        }
        sb.append("================================================\n");
        return sb.toString();
    }

    // gera o relatorio individual de um colaborador mostrando todas as tarefas dele
    public String gerarRelatorioColaborador(int usuarioId, String nomeUsuario) {
        List<Tarefa> tarefas = gerenciadorTarefas.listarPorResponsavel(usuarioId);

        // conta as tarefas por status para mostrar o desempenho do colaborador
        long concluidas = tarefas.stream().filter(t -> t.getStatus() == StatusTarefa.CONCLUIDA).count();
        long emAndamento = tarefas.stream().filter(t -> t.getStatus() == StatusTarefa.EM_ANDAMENTO).count();
        long pendentes = tarefas.stream().filter(t -> t.getStatus() == StatusTarefa.PENDENTE).count();

        StringBuilder sb = new StringBuilder();
        sb.append("\n================================================\n");
        sb.append("         RELATORIO DO COLABORADOR\n");
        sb.append("================================================\n");
        sb.append(String.format("Colaborador  : %s\n", nomeUsuario));
        sb.append(String.format("Total tarefas: %d\n", tarefas.size()));
        sb.append(String.format("Concluidas   : %d\n", concluidas));
        sb.append(String.format("Em andamento : %d\n", emAndamento));
        sb.append(String.format("Pendentes    : %d\n", pendentes));
        sb.append("\n--- Tarefas Atribuidas ---\n");
        if (tarefas.isEmpty()) {
            sb.append("  Nenhuma tarefa atribuida.\n");
        } else {
            for (Tarefa t : tarefas) {
                sb.append(String.format("  [%-12s] %-25s | Projeto: %-20s | Prazo: %s\n",
                        t.getStatus(), t.getNome(), t.getProjeto().getNome(), t.getDataTermino()));
            }
        }
        sb.append("================================================\n");
        return sb.toString();
    }
}
