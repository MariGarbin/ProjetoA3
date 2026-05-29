package gestao.projetos;

import gestao.projetos.enums.PerfilUsuario;
import gestao.projetos.enums.StatusProjeto;
import gestao.projetos.enums.StatusTarefa;
import gestao.projetos.model.Colaborador;
import gestao.projetos.model.Equipe;
import gestao.projetos.model.Projeto;
import gestao.projetos.model.Tarefa;
import gestao.projetos.model.Usuario;
import gestao.projetos.service.GerenciadorEquipes;
import gestao.projetos.service.GerenciadorProjetos;
import gestao.projetos.service.GerenciadorTarefas;
import gestao.projetos.service.GerenciadorUsuarios;
import gestao.projetos.service.RelatorioService;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static GerenciadorUsuarios gerUsuarios;
    private static GerenciadorProjetos gerProjetos;
    private static GerenciadorEquipes gerEquipes;
    private static GerenciadorTarefas gerTarefas;
    private static RelatorioService relatorios;
    private static Usuario usuarioLogado;

    // ponto de entrada do programa
    // fica repetindo o menu de login ate o usuario escolher sair
    public static void main(String[] args) {
        inicializar();
        boolean continuar = true;
        while (continuar) {
            continuar = menuLogin();
        }
        System.out.println("\nSistema encerrado. Ate logo!");
        scanner.close();
    }

    // cria todos os gerenciadores que vao controlar os dados do sistema
    private static void inicializar() {
        gerUsuarios = new GerenciadorUsuarios();
        gerProjetos = new GerenciadorProjetos();
        gerEquipes = new GerenciadorEquipes();
        gerTarefas = new GerenciadorTarefas();
        relatorios = new RelatorioService(gerProjetos, gerTarefas);
        carregarDadosDeExemplo();
    }

    // insere dados de exemplo para facilitar os testes e a avaliacao do sistema
    private static void carregarDadosDeExemplo() {
        gerUsuarios.cadastrar("Professor Avaliador", "999.999.999-99",
                "professor@faculdade.edu", "Professor", "professor", "prof123", PerfilUsuario.ADMINISTRADOR);

        Usuario gerente = gerUsuarios.cadastrar("Maria Oliveira", "111.222.333-44",
                "maria@empresa.com", "Gerente de Projetos", "gerente1", "senha123", PerfilUsuario.GERENTE);
        Usuario colab1 = gerUsuarios.cadastrar("Joao Silva", "555.666.777-88",
                "joao@empresa.com", "Desenvolvedor", "colab1", "senha123", PerfilUsuario.COLABORADOR);
        Usuario colab2 = gerUsuarios.cadastrar("Ana Souza", "999.000.111-22",
                "ana@empresa.com", "Designer", "colab2", "senha123", PerfilUsuario.COLABORADOR);

        Projeto p1 = gerProjetos.cadastrar("Sistema de RH",
                "Desenvolvimento do sistema de gestao de recursos humanos",
                LocalDate.of(2025, 1, 15), LocalDate.of(2025, 12, 31), gerente);
        Projeto p2 = gerProjetos.cadastrar("Portal do Cliente",
                "Portal web para atendimento ao cliente",
                LocalDate.of(2025, 3, 1), LocalDate.of(2025, 9, 30), gerente);

        Equipe e1 = gerEquipes.cadastrar("Equipe Alpha", "Equipe principal de desenvolvimento");
        gerEquipes.adicionarMembro(e1.getId(), colab1);
        gerEquipes.adicionarMembro(e1.getId(), colab2);
        gerProjetos.alocarEquipe(p1.getId(), e1);

        Equipe e2 = gerEquipes.cadastrar("Equipe Beta", "Equipe de front-end e design");
        gerEquipes.adicionarMembro(e2.getId(), colab2);
        gerProjetos.alocarEquipe(p2.getId(), e2);

        Tarefa t1 = gerTarefas.cadastrar("Levantamento de Requisitos",
                "Documentar todos os requisitos do sistema",
                LocalDate.of(2025, 1, 15), LocalDate.of(2025, 2, 15), colab1, p1);
        gerTarefas.atualizarStatus(t1.getId(), StatusTarefa.CONCLUIDA);

        gerTarefas.cadastrar("Modelagem do Banco de Dados",
                "Criar o modelo entidade-relacionamento",
                LocalDate.of(2025, 2, 16), LocalDate.of(2025, 3, 15), colab1, p1);

        gerTarefas.cadastrar("Design das Telas",
                "Criar prototipos de alta fidelidade no Figma",
                LocalDate.of(2025, 2, 16), LocalDate.of(2025, 3, 30), colab2, p1);

        gerTarefas.cadastrar("Desenvolvimento Front-end",
                "Implementar as telas do portal",
                LocalDate.of(2025, 3, 1), LocalDate.of(2025, 6, 30), colab2, p2);

        p1.setStatus(StatusProjeto.EM_ANDAMENTO);
        p2.setStatus(StatusProjeto.PLANEJADO);
    }

    // exibe a tela inicial e trata o login do usuario
    // retorna false quando o usuario escolhe sair, encerrando o loop principal
    private static boolean menuLogin() {
        System.out.println("\n================================================");
        System.out.println("   SISTEMA DE GESTAO DE PROJETOS E EQUIPES");
        System.out.println("================================================");
        System.out.println("1. Fazer Login");
        System.out.println("0. Sair do Sistema");
        System.out.print("Opcao: ");
        int opcao = lerInt();
        if (opcao == 0) {
            return false;
        }
        if (opcao == 1) {
            System.out.print("Login: ");
            String login = lerString();
            System.out.print("Senha: ");
            String senha = lerString();
            Optional<Usuario> opt = gerUsuarios.autenticar(login, senha);
            if (opt.isPresent()) {
                usuarioLogado = opt.get();
                System.out.println("\nBem-vindo(a), " + usuarioLogado.getNomeCompleto() + "!");
                System.out.println("Perfil: " + usuarioLogado.getPerfil() + " | " + usuarioLogado.getTipoAcesso());
                menuPrincipal();
            } else {
                System.out.println("Login ou senha invalidos. Tente novamente.");
            }
        }
        return true;
    }

    // decide qual menu mostrar com base no perfil do usuario que esta logado
    // quando o loop termina limpa o usuario logado para a proxima sessao
    private static void menuPrincipal() {
        boolean logado = true;
        while (logado) {
            switch (usuarioLogado.getPerfil()) {
                case ADMINISTRADOR:
                    logado = menuAdmin();
                    break;
                case GERENTE:
                    logado = menuGerente();
                    break;
                default:
                    logado = menuColaborador();
            }
        }
        usuarioLogado = null;
    }

    // menu do administrador com todas as opcoes do sistema
    // retorna false quando o admin faz logout
    private static boolean menuAdmin() {
        System.out.println("\n--- MENU ADMINISTRADOR ---");
        System.out.println("1. Gerenciar Usuarios");
        System.out.println("2. Gerenciar Projetos");
        System.out.println("3. Gerenciar Equipes");
        System.out.println("4. Gerenciar Tarefas");
        System.out.println("5. Relatorios");
        System.out.println("6. Logout");
        System.out.print("Opcao: ");
        switch (lerInt()) {
            case 1: menuUsuarios(); break;
            case 2: menuProjetos(); break;
            case 3: menuEquipes(); break;
            case 4: menuTarefas(); break;
            case 5: menuRelatorios(); break;
            case 6: return false;
            default: System.out.println("Opcao invalida.");
        }
        return true;
    }

    // menu do gerente, sem acesso ao gerenciamento de usuarios
    // retorna false no logout
    private static boolean menuGerente() {
        System.out.println("\n--- MENU GERENTE ---");
        System.out.println("1. Gerenciar Projetos");
        System.out.println("2. Gerenciar Equipes");
        System.out.println("3. Gerenciar Tarefas");
        System.out.println("4. Relatorios");
        System.out.println("5. Logout");
        System.out.print("Opcao: ");
        switch (lerInt()) {
            case 1: menuProjetos(); break;
            case 2: menuEquipes(); break;
            case 3: menuTarefas(); break;
            case 4: menuRelatorios(); break;
            case 5: return false;
            default: System.out.println("Opcao invalida.");
        }
        return true;
    }

    // menu simplificado para o colaborador, focado nas tarefas dele
    // depois de cada acao chama aguardarEnter para nao sumir com o resultado
    private static boolean menuColaborador() {
        System.out.println("\n--- MENU COLABORADOR ---");
        System.out.println("1. Minhas Tarefas");
        System.out.println("2. Atualizar Status de Tarefa");
        System.out.println("3. Projetos em que Participo");
        System.out.println("4. Meu Relatorio de Desempenho");
        System.out.println("5. Logout");
        System.out.print("Opcao: ");
        switch (lerInt()) {
            case 1: listarMinhasTarefas(); break;
            case 2: atualizarStatusTarefaColaborador(); break;
            case 3: listarMeusProjetos(); break;
            case 4:
                System.out.println(relatorios.gerarRelatorioColaborador(
                        usuarioLogado.getId(), usuarioLogado.getNomeCompleto()));
                break;
            case 5: return false;
            default: System.out.println("Opcao invalida.");
        }
        aguardarEnter();
        return true;
    }

    // sub-menu completo para gerenciar usuarios, so acessivel pelo administrador
    private static void menuUsuarios() {
        boolean continuar = true;
        while (continuar) {
            System.out.println("\n=== GERENCIAMENTO DE USUARIOS ===");
            System.out.println("1. Listar todos os usuarios");
            System.out.println("2. Buscar usuario por ID");
            System.out.println("3. Cadastrar novo usuario");
            System.out.println("4. Atualizar usuario");
            System.out.println("5. Remover usuario");
            System.out.println("6. Listar por perfil");
            System.out.println("0. Voltar");
            System.out.print("Opcao: ");
            switch (lerInt()) {
                case 1: listarUsuarios(); break;
                case 2: buscarUsuario(); break;
                case 3: cadastrarUsuario(); break;
                case 4: atualizarUsuario(); break;
                case 5: removerUsuario(); break;
                case 6: listarUsuariosPorPerfil(); break;
                case 0: continuar = false; break;
                default: System.out.println("Opcao invalida.");
            }
            if (continuar) aguardarEnter();
        }
    }

    // busca todos os usuarios e exibe na tela
    private static void listarUsuarios() {
        List<Usuario> lista = gerUsuarios.listarTodos();
        System.out.println("\n--- USUARIOS CADASTRADOS (" + lista.size() + ") ---");
        if (lista.isEmpty()) {
            System.out.println("Nenhum usuario cadastrado.");
        } else {
            for (Usuario u : lista) {
                System.out.println(u);
            }
        }
    }

    // pede um ID e mostra todas as informacoes daquele usuario
    private static void buscarUsuario() {
        System.out.print("Digite o ID do usuario: ");
        int id = lerInt();
        Optional<Usuario> opt = gerUsuarios.buscarPorId(id);
        if (opt.isPresent()) {
            Usuario u = opt.get();
            System.out.println("\n--- DADOS DO USUARIO ---");
            System.out.println("ID     : " + u.getId());
            System.out.println("Nome   : " + u.getNomeCompleto());
            System.out.println("CPF    : " + u.getCpf());
            System.out.println("Email  : " + u.getEmail());
            System.out.println("Cargo  : " + u.getCargo());
            System.out.println("Login  : " + u.getLogin());
            System.out.println("Perfil : " + u.getPerfil());
            System.out.println("Acesso : " + u.getTipoAcesso());
        } else {
            System.out.println("Usuario nao encontrado.");
        }
    }

    // coleta todos os dados necessarios e cria o usuario no sistema
    private static void cadastrarUsuario() {
        System.out.println("\n--- CADASTRAR USUARIO ---");
        System.out.print("Nome completo: ");
        String nome = lerString();
        System.out.print("CPF (xxx.xxx.xxx-xx): ");
        String cpf = lerString();
        System.out.print("E-mail: ");
        String email = lerString();
        System.out.print("Cargo: ");
        String cargo = lerString();
        System.out.print("Login: ");
        String login = lerString();
        System.out.print("Senha: ");
        String senha = lerString();
        System.out.println("Perfil:");
        System.out.println("  1. Administrador");
        System.out.println("  2. Gerente");
        System.out.println("  3. Colaborador");
        System.out.print("Opcao: ");
        PerfilUsuario perfil;
        switch (lerInt()) {
            case 1: perfil = PerfilUsuario.ADMINISTRADOR; break;
            case 2: perfil = PerfilUsuario.GERENTE; break;
            default: perfil = PerfilUsuario.COLABORADOR;
        }
        // o try catch pega o erro caso o login ou CPF ja existam
        try {
            Usuario u = gerUsuarios.cadastrar(nome, cpf, email, cargo, login, senha, perfil);
            System.out.println("Usuario cadastrado com sucesso!");
            System.out.println(u);
        } catch (IllegalArgumentException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    // permite editar os dados de um usuario
    // se o usuario so apertar enter sem digitar nada o valor antigo e mantido
    private static void atualizarUsuario() {
        listarUsuarios();
        System.out.print("\nDigite o ID do usuario a atualizar: ");
        int id = lerInt();
        Optional<Usuario> opt = gerUsuarios.buscarPorId(id);
        if (!opt.isPresent()) {
            System.out.println("Usuario nao encontrado.");
            return;
        }
        Usuario u = opt.get();
        System.out.println("Atualizando: " + u.getNomeCompleto());
        System.out.print("Novo nome completo [" + u.getNomeCompleto() + "]: ");
        String nome = lerStringOpcional(u.getNomeCompleto());
        System.out.print("Novo e-mail [" + u.getEmail() + "]: ");
        String email = lerStringOpcional(u.getEmail());
        System.out.print("Novo cargo [" + u.getCargo() + "]: ");
        String cargo = lerStringOpcional(u.getCargo());
        System.out.print("Nova senha (ENTER para manter): ");
        String senha = lerStringOpcional(null);
        gerUsuarios.atualizar(id, nome, email, cargo, senha);
        System.out.println("Usuario atualizado com sucesso!");
    }

    // exclui um usuario do sistema
    // tem uma protecao para nao deixar o admin remover a si mesmo
    private static void removerUsuario() {
        listarUsuarios();
        System.out.print("\nDigite o ID do usuario a remover: ");
        int id = lerInt();
        if (id == usuarioLogado.getId()) {
            System.out.println("Nao e possivel remover o usuario logado.");
            return;
        }
        if (gerUsuarios.remover(id)) {
            System.out.println("Usuario removido com sucesso.");
        } else {
            System.out.println("Usuario nao encontrado.");
        }
    }

    // lista somente os usuarios que tem um perfil especifico
    private static void listarUsuariosPorPerfil() {
        System.out.println("Selecione o perfil:");
        System.out.println("  1. Administrador");
        System.out.println("  2. Gerente");
        System.out.println("  3. Colaborador");
        System.out.print("Opcao: ");
        PerfilUsuario perfil;
        switch (lerInt()) {
            case 1: perfil = PerfilUsuario.ADMINISTRADOR; break;
            case 2: perfil = PerfilUsuario.GERENTE; break;
            default: perfil = PerfilUsuario.COLABORADOR;
        }
        List<Usuario> lista = gerUsuarios.listarPorPerfil(perfil);
        System.out.println("\n--- USUARIOS COM PERFIL: " + perfil + " ---");
        if (lista.isEmpty()) {
            System.out.println("Nenhum usuario encontrado.");
        } else {
            for (Usuario u : lista) {
                System.out.println(u);
            }
        }
    }

    // sub-menu de projetos
    // a opcao de remover so aparece para o administrador
    private static void menuProjetos() {
        boolean continuar = true;
        while (continuar) {
            System.out.println("\n=== GERENCIAMENTO DE PROJETOS ===");
            System.out.println("1. Listar todos os projetos");
            System.out.println("2. Buscar projeto por ID");
            System.out.println("3. Cadastrar novo projeto");
            System.out.println("4. Atualizar projeto");
            System.out.println("5. Alocar equipe no projeto");
            System.out.println("6. Desalocar equipe do projeto");
            if (usuarioLogado.getPerfil() == PerfilUsuario.ADMINISTRADOR) {
                System.out.println("7. Remover projeto");
            }
            System.out.println("0. Voltar");
            System.out.print("Opcao: ");
            int opcao = lerInt();
            switch (opcao) {
                case 1: listarProjetos(); break;
                case 2: buscarProjeto(); break;
                case 3: cadastrarProjeto(); break;
                case 4: atualizarProjeto(); break;
                case 5: alocarEquipe(); break;
                case 6: desalocarEquipe(); break;
                case 7:
                    if (usuarioLogado.getPerfil() == PerfilUsuario.ADMINISTRADOR) {
                        removerProjeto();
                    } else {
                        System.out.println("Opcao invalida.");
                    }
                    break;
                case 0: continuar = false; break;
                default: System.out.println("Opcao invalida.");
            }
            if (continuar) aguardarEnter();
        }
    }

    // o gerente so ve os projetos onde ele e o responsavel
    // o admin ve todos os projetos
    private static void listarProjetos() {
        List<Projeto> lista;
        if (usuarioLogado.getPerfil() == PerfilUsuario.GERENTE) {
            lista = gerProjetos.listarPorGerente(usuarioLogado.getId());
        } else {
            lista = gerProjetos.listarTodos();
        }
        System.out.println("\n--- PROJETOS (" + lista.size() + ") ---");
        if (lista.isEmpty()) {
            System.out.println("Nenhum projeto encontrado.");
        } else {
            for (Projeto p : lista) {
                System.out.println(p);
            }
        }
    }

    // exibe os detalhes completos de um projeto pelo ID
    private static void buscarProjeto() {
        System.out.print("Digite o ID do projeto: ");
        int id = lerInt();
        Optional<Projeto> opt = gerProjetos.buscarPorId(id);
        if (opt.isPresent()) {
            Projeto p = opt.get();
            System.out.println("\n--- DETALHES DO PROJETO ---");
            System.out.println("ID         : " + p.getId());
            System.out.println("Nome       : " + p.getNome());
            System.out.println("Descricao  : " + p.getDescricao());
            System.out.println("Inicio     : " + p.getDataInicio());
            System.out.println("Termino    : " + p.getDataTerminoPrevista());
            System.out.println("Status     : " + p.getStatus());
            System.out.println("Gerente    : " + p.getGerente().getNomeCompleto());
            System.out.println("Equipes    : " + p.getEquipes().size());
            System.out.println("Tarefas    : " + p.getTarefas().size());
        } else {
            System.out.println("Projeto nao encontrado.");
        }
    }

    // coleta os dados e cria um novo projeto
    // se o usuario logado for gerente ele ja e definido como responsavel automaticamente
    private static void cadastrarProjeto() {
        System.out.println("\n--- CADASTRAR PROJETO ---");
        System.out.print("Nome do projeto: ");
        String nome = lerString();
        System.out.print("Descricao: ");
        String descricao = lerString();
        LocalDate inicio = lerData("Data de inicio (dd/MM/yyyy): ");
        LocalDate termino = lerData("Data de termino prevista (dd/MM/yyyy): ");

        Usuario gerente;
        if (usuarioLogado.getPerfil() == PerfilUsuario.GERENTE) {
            gerente = usuarioLogado;
        } else {
            // admin precisa escolher qual gerente vai ser responsavel
            List<Usuario> gerentes = gerUsuarios.listarPorPerfil(PerfilUsuario.GERENTE);
            System.out.println("\n--- GERENTES DISPONIVEIS ---");
            for (Usuario u : gerentes) {
                System.out.println(u);
            }
            System.out.print("ID do gerente responsavel: ");
            int gerenteId = lerInt();
            Optional<Usuario> optGerente = gerUsuarios.buscarPorId(gerenteId);
            if (!optGerente.isPresent() || optGerente.get().getPerfil() != PerfilUsuario.GERENTE) {
                System.out.println("Gerente invalido.");
                return;
            }
            gerente = optGerente.get();
        }

        try {
            Projeto p = gerProjetos.cadastrar(nome, descricao, inicio, termino, gerente);
            System.out.println("Projeto cadastrado com sucesso!");
            System.out.println(p);
        } catch (IllegalArgumentException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    // edita os dados de um projeto existente
    // campos em branco mantem o valor atual
    private static void atualizarProjeto() {
        listarProjetos();
        System.out.print("\nDigite o ID do projeto a atualizar: ");
        int id = lerInt();
        Optional<Projeto> opt = gerProjetos.buscarPorId(id);
        if (!opt.isPresent()) {
            System.out.println("Projeto nao encontrado.");
            return;
        }
        Projeto p = opt.get();
        System.out.print("Novo nome [" + p.getNome() + "]: ");
        String nome = lerStringOpcional(p.getNome());
        System.out.print("Nova descricao [" + p.getDescricao() + "]: ");
        String descricao = lerStringOpcional(p.getDescricao());
        LocalDate termino = lerDataOpcional("Nova data de termino (dd/MM/yyyy) [" + p.getDataTerminoPrevista() + "]: ",
                p.getDataTerminoPrevista());
        System.out.println("Novo status:");
        System.out.println("  1. Planejado  2. Em Andamento  3. Concluido  4. Cancelado");
        System.out.print("Opcao [atual: " + p.getStatus() + "]: ");
        StatusProjeto status = lerStatusProjeto(p.getStatus());

        // so o admin pode trocar o gerente responsavel pelo projeto
        Usuario gerente = p.getGerente();
        if (usuarioLogado.getPerfil() == PerfilUsuario.ADMINISTRADOR) {
            System.out.print("ID do novo gerente (ENTER para manter " + p.getGerente().getNomeCompleto() + "): ");
            String entrada = scanner.nextLine().trim();
            if (!entrada.isEmpty()) {
                try {
                    int gerenteId = Integer.parseInt(entrada);
                    Optional<Usuario> optG = gerUsuarios.buscarPorId(gerenteId);
                    if (optG.isPresent() && optG.get().getPerfil() == PerfilUsuario.GERENTE) {
                        gerente = optG.get();
                    } else {
                        System.out.println("Gerente invalido, mantendo o atual.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("ID invalido, mantendo o gerente atual.");
                }
            }
        }

        gerProjetos.atualizar(id, nome, descricao, termino, status, gerente);
        System.out.println("Projeto atualizado com sucesso!");
    }

    // exclui um projeto apos o usuario confirmar
    private static void removerProjeto() {
        listarProjetos();
        System.out.print("\nDigite o ID do projeto a remover: ");
        int id = lerInt();
        System.out.print("Confirmar remocao? (s/n): ");
        String confirmacao = lerString();
        if (confirmacao.equalsIgnoreCase("s")) {
            if (gerProjetos.remover(id)) {
                System.out.println("Projeto removido com sucesso.");
            } else {
                System.out.println("Projeto nao encontrado.");
            }
        } else {
            System.out.println("Operacao cancelada.");
        }
    }

    // vincula uma equipe a um projeto para poder acompanhar quem trabalha nele
    private static void alocarEquipe() {
        listarProjetos();
        System.out.print("\nID do projeto: ");
        int projetoId = lerInt();
        Optional<Projeto> optP = gerProjetos.buscarPorId(projetoId);
        if (!optP.isPresent()) {
            System.out.println("Projeto nao encontrado.");
            return;
        }
        listarEquipes();
        System.out.print("ID da equipe: ");
        int equipeId = lerInt();
        Optional<Equipe> optE = gerEquipes.buscarPorId(equipeId);
        if (!optE.isPresent()) {
            System.out.println("Equipe nao encontrada.");
            return;
        }
        if (gerProjetos.alocarEquipe(projetoId, optE.get())) {
            System.out.println("Equipe alocada ao projeto com sucesso!");
        } else {
            System.out.println("Equipe ja esta alocada neste projeto.");
        }
    }

    // remove a vinculacao de uma equipe com um projeto
    private static void desalocarEquipe() {
        System.out.print("ID do projeto: ");
        int projetoId = lerInt();
        Optional<Projeto> optP = gerProjetos.buscarPorId(projetoId);
        if (!optP.isPresent()) {
            System.out.println("Projeto nao encontrado.");
            return;
        }
        Projeto p = optP.get();
        if (p.getEquipes().isEmpty()) {
            System.out.println("Nenhuma equipe alocada neste projeto.");
            return;
        }
        // mostra as equipes que estao no projeto para o usuario escolher
        System.out.println("Equipes alocadas:");
        for (Equipe e : p.getEquipes()) {
            System.out.println(e);
        }
        System.out.print("ID da equipe a desalocar: ");
        int equipeId = lerInt();
        Optional<Equipe> optE = gerEquipes.buscarPorId(equipeId);
        if (!optE.isPresent()) {
            System.out.println("Equipe nao encontrada.");
            return;
        }
        if (gerProjetos.desalocarEquipe(projetoId, optE.get())) {
            System.out.println("Equipe desalocada com sucesso.");
        } else {
            System.out.println("Operacao nao realizada.");
        }
    }

    // sub-menu para gerenciar equipes e seus membros
    private static void menuEquipes() {
        boolean continuar = true;
        while (continuar) {
            System.out.println("\n=== GERENCIAMENTO DE EQUIPES ===");
            System.out.println("1. Listar todas as equipes");
            System.out.println("2. Buscar equipe por ID");
            System.out.println("3. Cadastrar nova equipe");
            System.out.println("4. Atualizar equipe");
            System.out.println("5. Adicionar membro a equipe");
            System.out.println("6. Remover membro da equipe");
            System.out.println("7. Remover equipe");
            System.out.println("0. Voltar");
            System.out.print("Opcao: ");
            switch (lerInt()) {
                case 1: listarEquipes(); break;
                case 2: buscarEquipe(); break;
                case 3: cadastrarEquipe(); break;
                case 4: atualizarEquipe(); break;
                case 5: adicionarMembroEquipe(); break;
                case 6: removerMembroEquipe(); break;
                case 7: removerEquipe(); break;
                case 0: continuar = false; break;
                default: System.out.println("Opcao invalida.");
            }
            if (continuar) aguardarEnter();
        }
    }

    // busca e exibe todas as equipes cadastradas
    private static void listarEquipes() {
        List<Equipe> lista = gerEquipes.listarTodas();
        System.out.println("\n--- EQUIPES CADASTRADAS (" + lista.size() + ") ---");
        if (lista.isEmpty()) {
            System.out.println("Nenhuma equipe cadastrada.");
        } else {
            for (Equipe e : lista) {
                System.out.println(e);
            }
        }
    }

    // mostra os dados da equipe e a lista completa de membros
    private static void buscarEquipe() {
        System.out.print("Digite o ID da equipe: ");
        int id = lerInt();
        Optional<Equipe> opt = gerEquipes.buscarPorId(id);
        if (opt.isPresent()) {
            Equipe e = opt.get();
            System.out.println("\n--- DETALHES DA EQUIPE ---");
            System.out.println("ID        : " + e.getId());
            System.out.println("Nome      : " + e.getNome());
            System.out.println("Descricao : " + e.getDescricao());
            System.out.println("Membros   : " + e.getMembros().size());
            for (Usuario u : e.getMembros()) {
                System.out.println("  - " + u.getNomeCompleto() + " (" + u.getCargo() + ")");
            }
        } else {
            System.out.println("Equipe nao encontrada.");
        }
    }

    // cria uma nova equipe com nome e descricao
    private static void cadastrarEquipe() {
        System.out.println("\n--- CADASTRAR EQUIPE ---");
        System.out.print("Nome da equipe: ");
        String nome = lerString();
        System.out.print("Descricao: ");
        String descricao = lerString();
        Equipe e = gerEquipes.cadastrar(nome, descricao);
        System.out.println("Equipe cadastrada com sucesso!");
        System.out.println(e);
    }

    // edita o nome e a descricao de uma equipe existente
    private static void atualizarEquipe() {
        listarEquipes();
        System.out.print("\nDigite o ID da equipe a atualizar: ");
        int id = lerInt();
        Optional<Equipe> opt = gerEquipes.buscarPorId(id);
        if (!opt.isPresent()) {
            System.out.println("Equipe nao encontrada.");
            return;
        }
        Equipe e = opt.get();
        System.out.print("Novo nome [" + e.getNome() + "]: ");
        String nome = lerStringOpcional(e.getNome());
        System.out.print("Nova descricao [" + e.getDescricao() + "]: ");
        String descricao = lerStringOpcional(e.getDescricao());
        gerEquipes.atualizar(id, nome, descricao);
        System.out.println("Equipe atualizada com sucesso!");
    }

    // mostra os colaboradores disponiveis e adiciona o escolhido como membro da equipe
    private static void adicionarMembroEquipe() {
        listarEquipes();
        System.out.print("\nID da equipe: ");
        int equipeId = lerInt();
        List<Usuario> colaboradores = gerUsuarios.listarPorPerfil(PerfilUsuario.COLABORADOR);
        System.out.println("\n--- COLABORADORES DISPONIVEIS ---");
        for (Usuario u : colaboradores) {
            System.out.println(u);
        }
        System.out.print("ID do usuario a adicionar: ");
        int usuarioId = lerInt();
        Optional<Usuario> optU = gerUsuarios.buscarPorId(usuarioId);
        if (!optU.isPresent()) {
            System.out.println("Usuario nao encontrado.");
            return;
        }
        if (gerEquipes.adicionarMembro(equipeId, optU.get())) {
            System.out.println("Membro adicionado com sucesso!");
        } else {
            System.out.println("Usuario ja e membro desta equipe ou equipe nao encontrada.");
        }
    }

    // mostra os membros da equipe e remove o escolhido
    private static void removerMembroEquipe() {
        System.out.print("ID da equipe: ");
        int equipeId = lerInt();
        Optional<Equipe> optE = gerEquipes.buscarPorId(equipeId);
        if (!optE.isPresent()) {
            System.out.println("Equipe nao encontrada.");
            return;
        }
        Equipe e = optE.get();
        if (e.getMembros().isEmpty()) {
            System.out.println("A equipe nao possui membros.");
            return;
        }
        System.out.println("Membros da equipe:");
        for (Usuario u : e.getMembros()) {
            System.out.println("  " + u);
        }
        System.out.print("ID do usuario a remover: ");
        int usuarioId = lerInt();
        Optional<Usuario> optU = gerUsuarios.buscarPorId(usuarioId);
        if (!optU.isPresent()) {
            System.out.println("Usuario nao encontrado.");
            return;
        }
        if (gerEquipes.removerMembro(equipeId, optU.get())) {
            System.out.println("Membro removido com sucesso.");
        } else {
            System.out.println("Operacao nao realizada.");
        }
    }

    // exclui uma equipe apos confirmacao do usuario
    private static void removerEquipe() {
        listarEquipes();
        System.out.print("\nDigite o ID da equipe a remover: ");
        int id = lerInt();
        System.out.print("Confirmar remocao? (s/n): ");
        String confirmacao = lerString();
        if (confirmacao.equalsIgnoreCase("s")) {
            if (gerEquipes.remover(id)) {
                System.out.println("Equipe removida com sucesso.");
            } else {
                System.out.println("Equipe nao encontrada.");
            }
        } else {
            System.out.println("Operacao cancelada.");
        }
    }

    // sub-menu para gerenciar todas as tarefas do sistema
    private static void menuTarefas() {
        boolean continuar = true;
        while (continuar) {
            System.out.println("\n=== GERENCIAMENTO DE TAREFAS ===");
            System.out.println("1. Listar tarefas de um projeto");
            System.out.println("2. Buscar tarefa por ID");
            System.out.println("3. Cadastrar nova tarefa");
            System.out.println("4. Atualizar tarefa");
            System.out.println("5. Atualizar status de tarefa");
            System.out.println("6. Remover tarefa");
            System.out.println("0. Voltar");
            System.out.print("Opcao: ");
            switch (lerInt()) {
                case 1: listarTarefasDoProjeto(); break;
                case 2: buscarTarefa(); break;
                case 3: cadastrarTarefa(); break;
                case 4: atualizarTarefa(); break;
                case 5: atualizarStatusTarefa(); break;
                case 6: removerTarefa(); break;
                case 0: continuar = false; break;
                default: System.out.println("Opcao invalida.");
            }
            if (continuar) aguardarEnter();
        }
    }

    // pede o projeto e lista todas as tarefas que pertencem a ele
    private static void listarTarefasDoProjeto() {
        listarProjetos();
        System.out.print("\nID do projeto: ");
        int projetoId = lerInt();
        Optional<Projeto> optP = gerProjetos.buscarPorId(projetoId);
        if (!optP.isPresent()) {
            System.out.println("Projeto nao encontrado.");
            return;
        }
        List<Tarefa> tarefas = gerTarefas.listarPorProjeto(projetoId);
        System.out.println("\n--- TAREFAS DO PROJETO: " + optP.get().getNome() + " (" + tarefas.size() + ") ---");
        if (tarefas.isEmpty()) {
            System.out.println("Nenhuma tarefa cadastrada.");
        } else {
            for (Tarefa t : tarefas) {
                System.out.println(t);
            }
        }
    }

    // mostra os detalhes completos de uma tarefa pelo ID
    private static void buscarTarefa() {
        System.out.print("Digite o ID da tarefa: ");
        int id = lerInt();
        Optional<Tarefa> opt = gerTarefas.buscarPorId(id);
        if (opt.isPresent()) {
            Tarefa t = opt.get();
            System.out.println("\n--- DETALHES DA TAREFA ---");
            System.out.println("ID          : " + t.getId());
            System.out.println("Nome        : " + t.getNome());
            System.out.println("Descricao   : " + t.getDescricao());
            System.out.println("Inicio      : " + t.getDataInicio());
            System.out.println("Termino     : " + t.getDataTermino());
            System.out.println("Status      : " + t.getStatus());
            System.out.println("Projeto     : " + t.getProjeto().getNome());
            System.out.println("Responsavel : " + (t.getResponsavel() != null ? t.getResponsavel().getNomeCompleto() : "Nao atribuido"));
        } else {
            System.out.println("Tarefa nao encontrada.");
        }
    }

    // cria uma tarefa dentro de um projeto e permite atribuir um responsavel
    private static void cadastrarTarefa() {
        System.out.println("\n--- CADASTRAR TAREFA ---");
        listarProjetos();
        System.out.print("\nID do projeto: ");
        int projetoId = lerInt();
        Optional<Projeto> optP = gerProjetos.buscarPorId(projetoId);
        if (!optP.isPresent()) {
            System.out.println("Projeto nao encontrado.");
            return;
        }
        System.out.print("Nome da tarefa: ");
        String nome = lerString();
        System.out.print("Descricao: ");
        String descricao = lerString();
        LocalDate inicio = lerData("Data de inicio (dd/MM/yyyy): ");
        LocalDate termino = lerData("Data de termino (dd/MM/yyyy): ");

        // mostra todos os usuarios para o escolha do responsavel
        List<Usuario> usuarios = gerUsuarios.listarTodos();
        System.out.println("\n--- SELECIONAR RESPONSAVEL ---");
        for (Usuario u : usuarios) {
            System.out.println(u);
        }
        System.out.print("ID do responsavel (0 = sem responsavel): ");
        int usuarioId = lerInt();
        Usuario responsavel = null;
        if (usuarioId > 0) {
            responsavel = gerUsuarios.buscarPorId(usuarioId).orElse(null);
            if (responsavel == null) {
                System.out.println("Usuario nao encontrado. Tarefa sera criada sem responsavel.");
            }
        }

        Tarefa t = gerTarefas.cadastrar(nome, descricao, inicio, termino, responsavel, optP.get());
        System.out.println("Tarefa cadastrada com sucesso!");
        System.out.println(t);
    }

    // edita todos os dados de uma tarefa existente
    private static void atualizarTarefa() {
        System.out.print("ID da tarefa a atualizar: ");
        int id = lerInt();
        Optional<Tarefa> opt = gerTarefas.buscarPorId(id);
        if (!opt.isPresent()) {
            System.out.println("Tarefa nao encontrada.");
            return;
        }
        Tarefa t = opt.get();
        System.out.print("Novo nome [" + t.getNome() + "]: ");
        String nome = lerStringOpcional(t.getNome());
        System.out.print("Nova descricao [" + t.getDescricao() + "]: ");
        String descricao = lerStringOpcional(t.getDescricao());
        LocalDate termino = lerDataOpcional("Novo termino (dd/MM/yyyy) [" + t.getDataTermino() + "]: ", t.getDataTermino());
        System.out.println("Novo status:");
        System.out.println("  1. Pendente  2. Em Andamento  3. Concluida  4. Cancelada");
        System.out.print("Opcao [atual: " + t.getStatus() + "]: ");
        StatusTarefa status = lerStatusTarefa(t.getStatus());

        // tenta ler o novo responsavel, se nao digitar nada mantém o atual
        System.out.print("ID do novo responsavel (ENTER para manter): ");
        String entrada = scanner.nextLine().trim();
        Usuario responsavel = t.getResponsavel();
        if (!entrada.isEmpty()) {
            try {
                int uid = Integer.parseInt(entrada);
                Optional<Usuario> optU = gerUsuarios.buscarPorId(uid);
                if (optU.isPresent()) {
                    responsavel = optU.get();
                } else {
                    System.out.println("Usuario nao encontrado, mantendo responsavel atual.");
                }
            } catch (NumberFormatException e) {
                System.out.println("ID invalido, mantendo responsavel atual.");
            }
        }

        gerTarefas.atualizar(id, nome, descricao, termino, status, responsavel);
        System.out.println("Tarefa atualizada com sucesso!");
    }

    // muda apenas o status de uma tarefa sem alterar nenhum outro campo
    private static void atualizarStatusTarefa() {
        System.out.print("ID da tarefa: ");
        int id = lerInt();
        Optional<Tarefa> opt = gerTarefas.buscarPorId(id);
        if (!opt.isPresent()) {
            System.out.println("Tarefa nao encontrada.");
            return;
        }
        System.out.println("Status atual: " + opt.get().getStatus());
        System.out.println("Novo status:");
        System.out.println("  1. Pendente  2. Em Andamento  3. Concluida  4. Cancelada");
        System.out.print("Opcao: ");
        StatusTarefa status = lerStatusTarefa(opt.get().getStatus());
        gerTarefas.atualizarStatus(id, status);
        System.out.println("Status atualizado para: " + status);
    }

    // exclui uma tarefa apos confirmacao
    private static void removerTarefa() {
        System.out.print("ID da tarefa a remover: ");
        int id = lerInt();
        System.out.print("Confirmar remocao? (s/n): ");
        String confirmacao = lerString();
        if (confirmacao.equalsIgnoreCase("s")) {
            if (gerTarefas.remover(id)) {
                System.out.println("Tarefa removida com sucesso.");
            } else {
                System.out.println("Tarefa nao encontrada.");
            }
        } else {
            System.out.println("Operacao cancelada.");
        }
    }

    // sub-menu de relatorios com tres tipos de visualizacao
    private static void menuRelatorios() {
        boolean continuar = true;
        while (continuar) {
            System.out.println("\n=== RELATORIOS ===");
            System.out.println("1. Relatorio de projeto especifico");
            System.out.println("2. Relatorio geral de projetos");
            System.out.println("3. Relatorio de colaborador");
            System.out.println("0. Voltar");
            System.out.print("Opcao: ");
            switch (lerInt()) {
                case 1:
                    listarProjetos();
                    System.out.print("\nID do projeto: ");
                    System.out.println(relatorios.gerarRelatorioProjeto(lerInt()));
                    break;
                case 2:
                    System.out.println(relatorios.gerarRelatorioGeral());
                    break;
                case 3:
                    List<Usuario> colaboradores = gerUsuarios.listarPorPerfil(PerfilUsuario.COLABORADOR);
                    System.out.println("\n--- COLABORADORES ---");
                    for (Usuario u : colaboradores) {
                        System.out.println(u);
                    }
                    System.out.print("ID do colaborador: ");
                    int uid = lerInt();
                    Optional<Usuario> optU = gerUsuarios.buscarPorId(uid);
                    if (optU.isPresent()) {
                        System.out.println(relatorios.gerarRelatorioColaborador(uid, optU.get().getNomeCompleto()));
                    } else {
                        System.out.println("Usuario nao encontrado.");
                    }
                    break;
                case 0: continuar = false; break;
                default: System.out.println("Opcao invalida.");
            }
            if (continuar) aguardarEnter();
        }
    }

    // lista as tarefas atribuidas ao colaborador que esta logado
    private static void listarMinhasTarefas() {
        List<Tarefa> tarefas = gerTarefas.listarPorResponsavel(usuarioLogado.getId());
        System.out.println("\n--- MINHAS TAREFAS (" + tarefas.size() + ") ---");
        if (tarefas.isEmpty()) {
            System.out.println("Nenhuma tarefa atribuida.");
        } else {
            for (Tarefa t : tarefas) {
                System.out.printf("  [%d] %-25s | [%-12s] | Projeto: %-20s | Prazo: %s%n",
                        t.getId(), t.getNome(), t.getStatus(),
                        t.getProjeto().getNome(), t.getDataTermino());
            }
        }
    }

    // o colaborador so pode mudar o status das tarefas onde ele e o responsavel
    private static void atualizarStatusTarefaColaborador() {
        listarMinhasTarefas();
        System.out.print("\nID da tarefa: ");
        int id = lerInt();
        Optional<Tarefa> opt = gerTarefas.buscarPorId(id);
        if (!opt.isPresent()) {
            System.out.println("Tarefa nao encontrada.");
            return;
        }
        Tarefa t = opt.get();
        // verifica se a tarefa realmente pertence ao colaborador logado
        if (t.getResponsavel() == null || t.getResponsavel().getId() != usuarioLogado.getId()) {
            System.out.println("Voce nao e responsavel por esta tarefa.");
            return;
        }
        System.out.println("Status atual: " + t.getStatus());
        System.out.println("  1. Pendente  2. Em Andamento  3. Concluida  4. Cancelada");
        System.out.print("Novo status: ");
        StatusTarefa status = lerStatusTarefa(t.getStatus());
        gerTarefas.atualizarStatus(id, status);
        System.out.println("Status atualizado para: " + status);
    }

    // mostra os projetos onde o colaborador faz parte de alguma equipe alocada
    private static void listarMeusProjetos() {
        System.out.println("\n--- PROJETOS EM QUE PARTICIPO ---");
        boolean encontrou = false;
        // percorre todos os projetos, depois as equipes de cada projeto, depois os membros
        for (Projeto p : gerProjetos.listarTodos()) {
            for (Equipe e : p.getEquipes()) {
                for (Usuario u : e.getMembros()) {
                    if (u.getId() == usuarioLogado.getId()) {
                        System.out.println(p);
                        encontrou = true;
                        break;
                    }
                }
            }
        }
        if (!encontrou) {
            System.out.println("Voce nao esta alocado em nenhum projeto.");
        }
    }

    // le um numero inteiro do teclado
    // se o usuario digitar algo que nao seja numero retorna -1 para nao quebrar o programa
    private static int lerInt() {
        try {
            String linha = scanner.nextLine().trim();
            return Integer.parseInt(linha);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    // le uma linha de texto removendo espacos no inicio e no fim
    private static String lerString() {
        return scanner.nextLine().trim();
    }

    // le texto mas se o usuario apertar enter sem digitar nada mantem o valor passado
    // esse metodo e util nas telas de atualizacao onde nem todo campo precisa mudar
    private static String lerStringOpcional(String valorAtual) {
        String entrada = scanner.nextLine().trim();
        return entrada.isEmpty() ? valorAtual : entrada;
    }

    // le uma data no formato brasileiro dd/MM/yyyy
    // fica em loop ate o usuario digitar uma data valida
    private static LocalDate lerData(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String entrada = scanner.nextLine().trim();
            try {
                return LocalDate.parse(entrada, FORMATO_DATA);
            } catch (DateTimeParseException e) {
                System.out.println("Formato invalido. Use dd/MM/yyyy.");
            }
        }
    }

    // le uma data mas permite manter a data atual se o usuario nao digitar nada
    private static LocalDate lerDataOpcional(String mensagem, LocalDate valorAtual) {
        System.out.print(mensagem);
        String entrada = scanner.nextLine().trim();
        if (entrada.isEmpty()) {
            return valorAtual;
        }
        try {
            return LocalDate.parse(entrada, FORMATO_DATA);
        } catch (DateTimeParseException e) {
            System.out.println("Formato invalido. Mantendo data atual.");
            return valorAtual;
        }
    }

    // converte o numero digitado no status correspondente do projeto
    // se digitar um numero invalido mantem o status que estava antes
    private static StatusProjeto lerStatusProjeto(StatusProjeto atual) {
        switch (lerInt()) {
            case 1: return StatusProjeto.PLANEJADO;
            case 2: return StatusProjeto.EM_ANDAMENTO;
            case 3: return StatusProjeto.CONCLUIDO;
            case 4: return StatusProjeto.CANCELADO;
            default: return atual;
        }
    }

    // converte o numero digitado no status correspondente da tarefa
    // se digitar invalido mantem o status atual
    private static StatusTarefa lerStatusTarefa(StatusTarefa atual) {
        switch (lerInt()) {
            case 1: return StatusTarefa.PENDENTE;
            case 2: return StatusTarefa.EM_ANDAMENTO;
            case 3: return StatusTarefa.CONCLUIDA;
            case 4: return StatusTarefa.CANCELADA;
            default: return atual;
        }
    }

    // pausa o programa ate o usuario pressionar enter
    // uso isso para o usuario ter tempo de ler o resultado antes do menu aparecer de novo
    private static void aguardarEnter() {
        System.out.print("\nPressione ENTER para continuar...");
        scanner.nextLine();
    }
}
