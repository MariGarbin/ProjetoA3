package gestao.projetos.service;

import gestao.projetos.model.Equipe;
import gestao.projetos.model.Usuario;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class GerenciadorEquipes {

    private final List<Equipe> equipes;
    private int proximoId;

    // inicia com lista vazia, as equipes serao criadas pelo cadastrar
    public GerenciadorEquipes() {
        this.equipes = new ArrayList<>();
        this.proximoId = 1;
    }

    // cria uma nova equipe com nome e descricao, a lista de membros comeca vazia
    public Equipe cadastrar(String nome, String descricao) {
        Equipe equipe = new Equipe(proximoId++, nome, descricao);
        equipes.add(equipe);
        return equipe;
    }

    // retorna copia da lista de equipes
    public List<Equipe> listarTodas() {
        return new ArrayList<>(equipes);
    }

    // busca a equipe pelo id usando stream
    public Optional<Equipe> buscarPorId(int id) {
        return equipes.stream().filter(e -> e.getId() == id).findFirst();
    }

    // atualiza nome e descricao da equipe encontrada pelo id
    public boolean atualizar(int id, String nome, String descricao) {
        Optional<Equipe> opt = buscarPorId(id);
        if (opt.isPresent()) {
            Equipe e = opt.get();
            e.setNome(nome);
            e.setDescricao(descricao);
            return true;
        }
        return false;
    }

    // adiciona um usuario como membro da equipe
    // checa se ele ja esta na equipe para nao adicionar duas vezes
    public boolean adicionarMembro(int equipeId, Usuario usuario) {
        Optional<Equipe> opt = buscarPorId(equipeId);
        if (opt.isPresent()) {
            Equipe equipe = opt.get();
            if (!equipe.getMembros().contains(usuario)) {
                equipe.adicionarMembro(usuario);
                return true;
            }
            return false;
        }
        return false;
    }

    // remove um usuario da lista de membros da equipe
    public boolean removerMembro(int equipeId, Usuario usuario) {
        Optional<Equipe> opt = buscarPorId(equipeId);
        if (opt.isPresent()) {
            opt.get().removerMembro(usuario);
            return true;
        }
        return false;
    }

    // deleta a equipe da lista pelo id
    public boolean remover(int id) {
        return equipes.removeIf(e -> e.getId() == id);
    }
}
