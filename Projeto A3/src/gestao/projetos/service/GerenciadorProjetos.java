package gestao.projetos.service;

import gestao.projetos.enums.StatusProjeto;
import gestao.projetos.model.Equipe;
import gestao.projetos.model.Projeto;
import gestao.projetos.model.Usuario;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class GerenciadorProjetos {

    private final List<Projeto> projetos;
    private int proximoId;

    // inicia com a lista vazia, os projetos serao adicionados pelo cadastrar
    public GerenciadorProjetos() {
        this.projetos = new ArrayList<>();
        this.proximoId = 1;
    }

    // valida se a data de termino e realmente depois do inicio antes de criar o projeto
    // se as datas estiverem erradas lanca uma excecao com mensagem de erro
    public Projeto cadastrar(String nome, String descricao, LocalDate dataInicio,
                             LocalDate dataTerminoPrevista, Usuario gerente) {
        if (!dataTerminoPrevista.isAfter(dataInicio)) {
            throw new IllegalArgumentException("Data de termino deve ser posterior a data de inicio.");
        }
        Projeto projeto = new Projeto(proximoId++, nome, descricao, dataInicio, dataTerminoPrevista, gerente);
        projetos.add(projeto);
        return projeto;
    }

    // devolve uma copia da lista para proteger os dados originais
    public List<Projeto> listarTodos() {
        return new ArrayList<>(projetos);
    }

    // filtra os projetos pelo id do gerente, util para o gerente ver so os seus projetos
    public List<Projeto> listarPorGerente(int gerenteId) {
        List<Projeto> resultado = new ArrayList<>();
        for (Projeto p : projetos) {
            if (p.getGerente().getId() == gerenteId) {
                resultado.add(p);
            }
        }
        return resultado;
    }

    // filtra os projetos pelo status atual
    public List<Projeto> listarPorStatus(StatusProjeto status) {
        List<Projeto> resultado = new ArrayList<>();
        for (Projeto p : projetos) {
            if (p.getStatus() == status) {
                resultado.add(p);
            }
        }
        return resultado;
    }

    // usa stream para encontrar o projeto pelo id
    public Optional<Projeto> buscarPorId(int id) {
        return projetos.stream().filter(p -> p.getId() == id).findFirst();
    }

    // atualiza os dados do projeto, mas so altera a data de termino se ela for valida
    public boolean atualizar(int id, String nome, String descricao,
                             LocalDate dataTerminoPrevista, StatusProjeto status, Usuario gerente) {
        Optional<Projeto> opt = buscarPorId(id);
        if (opt.isPresent()) {
            Projeto p = opt.get();
            p.setNome(nome);
            p.setDescricao(descricao);
            // so muda a data se a nova data for depois do inicio do projeto
            if (dataTerminoPrevista.isAfter(p.getDataInicio())) {
                p.setDataTerminoPrevista(dataTerminoPrevista);
            }
            p.setStatus(status);
            if (gerente != null) {
                p.setGerente(gerente);
            }
            return true;
        }
        return false;
    }

    // remove o projeto da lista usando o id
    public boolean remover(int id) {
        return projetos.removeIf(p -> p.getId() == id);
    }

    // verifica se a equipe ja esta no projeto antes de adicionar para nao repetir
    public boolean alocarEquipe(int projetoId, Equipe equipe) {
        Optional<Projeto> opt = buscarPorId(projetoId);
        if (opt.isPresent()) {
            Projeto p = opt.get();
            if (!p.getEquipes().contains(equipe)) {
                p.adicionarEquipe(equipe);
                return true;
            }
        }
        return false;
    }

    // remove a equipe da lista de equipes do projeto
    public boolean desalocarEquipe(int projetoId, Equipe equipe) {
        Optional<Projeto> opt = buscarPorId(projetoId);
        if (opt.isPresent()) {
            opt.get().removerEquipe(equipe);
            return true;
        }
        return false;
    }
}
