package gestao.projetos.model;

import gestao.projetos.enums.PerfilUsuario;

public class Gerente extends Usuario {

    // chama o construtor da classe pai e ja define o perfil como GERENTE
    public Gerente(int id, String nomeCompleto, String cpf, String email,
                   String cargo, String login, String senha) {
        super(id, nomeCompleto, cpf, email, cargo, login, senha, PerfilUsuario.GERENTE);
    }

    // o gerente pode criar e gerenciar projetos e equipes
    @Override
    public String getTipoAcesso() {
        return "Gerenciamento de projetos e equipes";
    }
}
