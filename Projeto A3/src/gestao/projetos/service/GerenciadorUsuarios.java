package gestao.projetos.service;

import gestao.projetos.enums.PerfilUsuario;
import gestao.projetos.model.Administrador;
import gestao.projetos.model.Colaborador;
import gestao.projetos.model.Gerente;
import gestao.projetos.model.Usuario;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class GerenciadorUsuarios {

    private final List<Usuario> usuarios;
    private int proximoId;

    // ao iniciar o gerenciador ja cria um admin padrao para nao ficar sem ninguem pra logar
    // o proximoId comeca em 1 e vai aumentando a cada novo cadastro
    public GerenciadorUsuarios() {
        this.usuarios = new ArrayList<>();
        this.proximoId = 1;
        usuarios.add(new Administrador(proximoId++, "Administrador Sistema", "000.000.000-00",
                "admin@sistema.com", "Administrador de TI", "admin", "admin123"));
    }

    // cria um novo usuario dependendo do perfil escolhido
    // primeiro verifica se o login e o CPF ja estao em uso para nao duplicar
    public Usuario cadastrar(String nomeCompleto, String cpf, String email, String cargo,
                             String login, String senha, PerfilUsuario perfil) {
        if (buscarPorLogin(login).isPresent()) {
            throw new IllegalArgumentException("Login ja cadastrado: " + login);
        }
        if (buscarPorCpf(cpf).isPresent()) {
            throw new IllegalArgumentException("CPF ja cadastrado: " + cpf);
        }
        // cria o objeto do tipo certo com base no perfil usando polimorfismo
        Usuario usuario;
        switch (perfil) {
            case ADMINISTRADOR:
                usuario = new Administrador(proximoId++, nomeCompleto, cpf, email, cargo, login, senha);
                break;
            case GERENTE:
                usuario = new Gerente(proximoId++, nomeCompleto, cpf, email, cargo, login, senha);
                break;
            default:
                usuario = new Colaborador(proximoId++, nomeCompleto, cpf, email, cargo, login, senha);
        }
        usuarios.add(usuario);
        return usuario;
    }

    // retorna uma copia da lista para nao deixar ninguem alterar a lista original por fora
    public List<Usuario> listarTodos() {
        return new ArrayList<>(usuarios);
    }

    // percorre a lista e retorna so os usuarios que tem o perfil pedido
    public List<Usuario> listarPorPerfil(PerfilUsuario perfil) {
        List<Usuario> resultado = new ArrayList<>();
        for (Usuario u : usuarios) {
            if (u.getPerfil() == perfil) {
                resultado.add(u);
            }
        }
        return resultado;
    }

    // usa stream para procurar pelo id, retorna Optional para evitar NullPointerException
    public Optional<Usuario> buscarPorId(int id) {
        return usuarios.stream().filter(u -> u.getId() == id).findFirst();
    }

    // busca ignorando maiusculas e minusculas para facilitar para o usuario que digita
    public Optional<Usuario> buscarPorLogin(String login) {
        return usuarios.stream()
                .filter(u -> u.getLogin().equalsIgnoreCase(login))
                .findFirst();
    }

    // busca pelo CPF, aqui nao ignoro maiusculas porque CPF nao tem letras
    public Optional<Usuario> buscarPorCpf(String cpf) {
        return usuarios.stream()
                .filter(u -> u.getCpf().equals(cpf))
                .findFirst();
    }

    // verifica login e senha ao mesmo tempo, so retorna o usuario se os dois baterem
    public Optional<Usuario> autenticar(String login, String senha) {
        return usuarios.stream()
                .filter(u -> u.getLogin().equalsIgnoreCase(login) && u.getSenha().equals(senha))
                .findFirst();
    }

    // atualiza os dados do usuario encontrado pelo id
    // a senha so e atualizada se o usuario digitou alguma coisa, para nao apagar a senha atual
    public boolean atualizar(int id, String nomeCompleto, String email, String cargo, String senha) {
        Optional<Usuario> opt = buscarPorId(id);
        if (opt.isPresent()) {
            Usuario u = opt.get();
            u.setNomeCompleto(nomeCompleto);
            u.setEmail(email);
            u.setCargo(cargo);
            if (senha != null && !senha.isBlank()) {
                u.setSenha(senha);
            }
            return true;
        }
        return false;
    }

    // remove o usuario da lista pelo id, o removeIf ja retorna true se encontrou e removeu
    public boolean remover(int id) {
        return usuarios.removeIf(u -> u.getId() == id);
    }
}
