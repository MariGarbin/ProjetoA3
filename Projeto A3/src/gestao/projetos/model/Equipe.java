package gestao.projetos.model;

import java.util.ArrayList;
import java.util.List;

public class Equipe {

    private int id;
    private String nome;
    private String descricao;
    private List<Usuario> membros;

    // ao criar a equipe a lista de membros comeca vazia
    // os membros vao ser adicionados depois pelo metodo adicionarMembro
    public Equipe(int id, String nome, String descricao) {
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.membros = new ArrayList<>();
    }

    // getters e setters dos atributos basicos da equipe
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    // retorna a lista de membros para poder percorrer ela de fora
    public List<Usuario> getMembros() { return membros; }

    // adiciona um usuario na lista de membros da equipe
    public void adicionarMembro(Usuario usuario) {
        membros.add(usuario);
    }

    // remove um usuario da lista de membros
    // o Java compara pelo objeto entao precisa passar o mesmo objeto que foi adicionado
    public void removerMembro(Usuario usuario) {
        membros.remove(usuario);
    }

    // formata as informacoes da equipe para mostrar no console
    public String toString() {
        return String.format("[%d] %-20s | Membros: %d | Descricao: %s",
                id, nome, membros.size(), descricao);
    }
}
