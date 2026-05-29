package gestao.projetos.model;

import gestao.projetos.enums.PerfilUsuario;

public class Administrador extends Usuario {

    // chama o construtor da classe pai passando todos os dados
    // o perfil ja e definido como ADMINISTRADOR automaticamente aqui
    public Administrador(int id, String nomeCompleto, String cpf, String email,
                         String cargo, String login, String senha) {
        super(id, nomeCompleto, cpf, email, cargo, login, senha, PerfilUsuario.ADMINISTRADOR);
    }

    // implementacao do metodo abstrato da classe pai
    // o administrador tem permissao total no sistema
    @Override
    public String getTipoAcesso() {
        return "Acesso total ao sistema";
    }
}
