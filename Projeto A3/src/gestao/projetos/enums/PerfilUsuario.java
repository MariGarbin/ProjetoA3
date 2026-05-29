package gestao.projetos.enums;

public enum PerfilUsuario {
    ADMINISTRADOR("Administrador"),
    GERENTE("Gerente"),
    COLABORADOR("Colaborador");

    private final String descricao;

    // esse construtor e chamado automaticamente para cada valor do enum
    // o Java chama ele passando o texto que fica entre parenteses
    PerfilUsuario(String descricao) {
        this.descricao = descricao;
    }

    // retorna o texto legivel do perfil, por exemplo "Gerente" em vez de "GERENTE"
    public String getDescricao() {
        return descricao;
    }

    // quando o Java precisar converter o perfil para texto ele vai usar a descricao
    // assim no println vai aparecer "Administrador" e nao "ADMINISTRADOR"
    @Override
    public String toString() {
        return descricao;
    }
}
