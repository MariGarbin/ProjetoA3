package gestao.projetos.model;

import gestao.projetos.enums.PerfilUsuario;

public class Colaborador extends Usuario {

    // chama o construtor da classe pai e define o perfil como COLABORADOR
    public Colaborador(int id, String nomeCompleto, String cpf, String email,
                       String cargo, String login, String senha) {
        super(id, nomeCompleto, cpf, email, cargo, login, senha, PerfilUsuario.COLABORADOR);
    }

    // o colaborador tem acesso mais limitado, so pode ver e atualizar as proprias tarefas
    @Override
    public String getTipoAcesso() {
        return "Visualizacao e atualizacao de tarefas";
    }
}
