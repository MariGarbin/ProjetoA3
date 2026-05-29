package gestao.projetos.model;

import gestao.projetos.enums.PerfilUsuario;

public abstract class Usuario {

    private int id;
    private String nomeCompleto;
    private String cpf;
    private String email;
    private String cargo;
    private String login;
    private String senha;
    private PerfilUsuario perfil;

    // construtor que preenche todos os dados do usuario de uma vez
    // usei o this. para diferenciar os atributos da classe dos parametros
    public Usuario(int id, String nomeCompleto, String cpf, String email,
                   String cargo, String login, String senha, PerfilUsuario perfil) {
        this.id = id;
        this.nomeCompleto = nomeCompleto;
        this.cpf = cpf;
        this.email = email;
        this.cargo = cargo;
        this.login = login;
        this.senha = senha;
        this.perfil = perfil;
    }

    // metodo abstrato que cada subclasse precisa implementar do seu jeito
    // assim consigo chamar getTipoAcesso() em qualquer usuario sem saber o tipo exato
    public abstract String getTipoAcesso();

    // getters e setters para acessar e modificar os atributos privados
    // os atributos sao private entao so da pra acessar por aqui
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNomeCompleto() { return nomeCompleto; }
    public void setNomeCompleto(String nomeCompleto) { this.nomeCompleto = nomeCompleto; }

    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getCargo() { return cargo; }
    public void setCargo(String cargo) { this.cargo = cargo; }

    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }

    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }

    public PerfilUsuario getPerfil() { return perfil; }
    public void setPerfil(PerfilUsuario perfil) { this.perfil = perfil; }

    // formata os dados do usuario numa linha so para exibir no console
    // o %-25s deixa o texto alinhado ocupando pelo menos 25 caracteres
    @Override
    public String toString() {
        return String.format("[%d] %-25s | CPF: %-14s | Login: %-15s | Perfil: %s",
                id, nomeCompleto, cpf, login, perfil);
    }
}
