# Sistema de Gestao de Projetos e Equipes

Projeto desenvolvido em Java para a disciplina de Programacao Orientada a Objetos.
O sistema permite o cadastro e gerenciamento de usuarios, projetos, equipes e tarefas,
com controle de acesso por perfil e geracao de relatorios de desempenho.

---

## Requisitos

- Java JDK 11 ou superior
- Sistema operacional: Windows, Linux ou macOS

Para instalar o Java no Windows via terminal:

```
winget install --id Microsoft.OpenJDK.21
```

---

## Como compilar e executar

### Opcao 1: Scripts prontos (Windows)

1. Clique duas vezes em `compilar.bat`
2. Clique duas vezes em `executar.bat`

### Opcao 2: Terminal manual

```bash
# Criar pasta de saida
mkdir classes

# Compilar
javac -d classes -encoding UTF-8 -sourcepath src src/gestao/projetos/Main.java

# Executar
java -cp classes gestao.projetos.Main
```

---

## Perfis de acesso para teste

O sistema ja inicializa com os seguintes usuarios cadastrados:

### Administrador (acesso total)

| Campo  | Valor                    |
|--------|--------------------------|
| Login  | admin                    |
| Senha  | admin123                 |
| Nome   | Administrador Sistema    |
| CPF    | 000.000.000-00           |

### Administrador - Perfil Professor/Avaliador

| Campo  | Valor                    |
|--------|--------------------------|
| Login  | professor                |
| Senha  | prof123                  |
| Nome   | Professor Avaliador      |
| CPF    | 999.999.999-99           |

### Gerente

| Campo  | Valor                    |
|--------|--------------------------|
| Login  | gerente1                 |
| Senha  | senha123                 |
| Nome   | Maria Oliveira           |
| CPF    | 111.222.333-44           |
| Cargo  | Gerente de Projetos      |

### Colaborador - Desenvolvedor

| Campo  | Valor                    |
|--------|--------------------------|
| Login  | colab1                   |
| Senha  | senha123                 |
| Nome   | Joao Silva               |
| CPF    | 555.666.777-88           |
| Cargo  | Desenvolvedor            |

### Colaborador - Designer

| Campo  | Valor                    |
|--------|--------------------------|
| Login  | colab2                   |
| Senha  | senha123                 |
| Nome   | Ana Souza                |
| CPF    | 999.000.111-22           |
| Cargo  | Designer                 |

---

## Dados de exemplo pre-carregados

Alem dos usuarios, o sistema ja inicia com os seguintes dados:

### Projetos

| ID | Nome                | Status       | Gerente        | Inicio     | Termino    |
|----|---------------------|--------------|----------------|------------|------------|
| 1  | Sistema de RH       | Em Andamento | Maria Oliveira | 15/01/2025 | 31/12/2025 |
| 2  | Portal do Cliente   | Planejado    | Maria Oliveira | 01/03/2025 | 30/09/2025 |

### Equipes

| ID | Nome          | Membros                         | Projeto alocado   |
|----|---------------|---------------------------------|-------------------|
| 1  | Equipe Alpha  | Joao Silva, Ana Souza           | Sistema de RH     |
| 2  | Equipe Beta   | Ana Souza                       | Portal do Cliente |

### Tarefas

| ID | Nome                        | Projeto           | Responsavel | Status    | Prazo      |
|----|-----------------------------|-------------------|-------------|-----------|------------|
| 1  | Levantamento de Requisitos  | Sistema de RH     | Joao Silva  | Concluida | 15/02/2025 |
| 2  | Modelagem do Banco de Dados | Sistema de RH     | Joao Silva  | Pendente  | 15/03/2025 |
| 3  | Design das Telas            | Sistema de RH     | Ana Souza   | Pendente  | 30/03/2025 |
| 4  | Desenvolvimento Front-end   | Portal do Cliente | Ana Souza   | Pendente  | 30/06/2025 |

---

## Funcionalidades por perfil

### Administrador

- Gerenciar Usuarios: cadastrar, listar, buscar, atualizar, remover, filtrar por perfil
- Gerenciar Projetos: cadastrar, listar, buscar, atualizar, remover, alocar/desalocar equipes
- Gerenciar Equipes: cadastrar, listar, buscar, atualizar, adicionar/remover membros, remover equipe
- Gerenciar Tarefas: cadastrar, listar por projeto, buscar, atualizar, mudar status, remover
- Relatorios: relatorio de projeto especifico, relatorio geral, relatorio por colaborador

### Gerente

- Gerenciar Projetos: cadastrar, listar (apenas os seus), atualizar, alocar/desalocar equipes
- Gerenciar Equipes: cadastrar, listar, atualizar, adicionar/remover membros
- Gerenciar Tarefas: cadastrar, listar, atualizar, mudar status, remover
- Relatorios: relatorio de projeto especifico, relatorio geral, relatorio por colaborador

### Colaborador

- Minhas Tarefas: listar as tarefas atribuidas ao colaborador logado
- Atualizar Status: alterar o status das proprias tarefas
- Projetos em que Participo: visualizar projetos onde o colaborador esta em alguma equipe alocada
- Meu Relatorio de Desempenho: relatorio individual com contagem de tarefas por status

---

## Estrutura do projeto

```
src/
  gestao/projetos/
    Main.java                          Classe principal com menus e navegacao
    enums/
      PerfilUsuario.java               ADMINISTRADOR, GERENTE, COLABORADOR
      StatusProjeto.java               PLANEJADO, EM_ANDAMENTO, CONCLUIDO, CANCELADO
      StatusTarefa.java                PENDENTE, EM_ANDAMENTO, CONCLUIDA, CANCELADA
    model/
      Usuario.java                     Classe abstrata base para todos os usuarios
      Administrador.java               Estende Usuario (perfil administrador)
      Gerente.java                     Estende Usuario (perfil gerente)
      Colaborador.java                 Estende Usuario (perfil colaborador)
      Projeto.java                     Entidade projeto com associacao ao gerente
      Equipe.java                      Entidade equipe com lista de membros (agregacao)
      Tarefa.java                      Entidade tarefa com associacao ao projeto e responsavel
    service/
      GerenciadorUsuarios.java         CRUD e autenticacao de usuarios
      GerenciadorProjetos.java         CRUD de projetos e alocacao de equipes
      GerenciadorEquipes.java          CRUD de equipes e gestao de membros
      GerenciadorTarefas.java          CRUD de tarefas e atualizacao de status
      RelatorioService.java            Geracao de relatorios de desempenho
```

---

## Principios de POO aplicados

### 1. Abstracao

A classe `Usuario` e abstrata e representa o conceito generico de um usuario do sistema.
Ela define o metodo abstrato `getTipoAcesso()`, forcando cada subclasse a descrever
suas proprias permissoes. Isso permite tratar qualquer tipo de usuario de forma uniforme
atraves da referencia `Usuario`, sem precisar saber o tipo exato em tempo de compilacao.

### 2. Encapsulamento

Todos os atributos de todas as classes sao declarados como `private`. O acesso e feito
exclusivamente por metodos `get` e `set` publicos. Um exemplo de encapsulamento com
regra de negocio e o metodo `setDataTerminoPrevista` na classe `Projeto`, que lanca
uma excecao caso a nova data nao seja posterior a data de inicio do projeto.

### 3. Heranca

As classes `Administrador`, `Gerente` e `Colaborador` estendem `Usuario`.
Cada subclasse chama o construtor da classe pai via `super(...)` e implementa
o metodo abstrato `getTipoAcesso()` com o texto de permissao especifico do seu perfil.
O codigo do `GerenciadorUsuarios` utiliza `switch` no `PerfilUsuario` para instanciar
o tipo correto, demonstrando criacao polimorficas de objetos.

### 4. Polimorfismo

O metodo `getTipoAcesso()` e chamado no login (`usuarioLogado.getTipoAcesso()`) sem
verificar o tipo concreto do objeto. O Java executa automaticamente a versao correta
do metodo dependendo de ser um `Administrador`, `Gerente` ou `Colaborador`.
O mesmo ocorre em qualquer iteracao sobre a lista de `Usuario`, onde o `toString()`
herdado formata e exibe os dados de qualquer tipo.

### 5. Relacionamentos entre objetos

- **Associacao**: a classe `Projeto` possui um atributo do tipo `Usuario` (o gerente
  responsavel). A classe `Tarefa` possui um atributo `Projeto` e um atributo `Usuario`.
- **Agregacao**: a classe `Equipe` possui um `List<Usuario>` representando os membros.
  Uma equipe pode atuar em varios projetos. A classe `Projeto` possui um `List<Equipe>`
  e um `List<Tarefa>`.

---

## Roteiro de teste sugerido

### Teste com perfil Administrador

1. Execute o sistema e faca login com `admin` / `admin123`
2. Acesse **Gerenciar Usuarios** > **Listar todos** para ver os 5 usuarios cadastrados
3. Acesse **Gerenciar Projetos** > **Listar** para ver os 2 projetos
4. Acesse **Relatorios** > **Relatorio geral** para ver o progresso de cada projeto
5. Acesse **Relatorios** > **Relatorio de projeto especifico** > ID 1 para o relatorio detalhado
6. Teste cadastrar um novo usuario com perfil Colaborador
7. Faca logout

### Teste com perfil Gerente

1. Faca login com `gerente1` / `senha123`
2. Verifique que o menu nao possui a opcao **Gerenciar Usuarios**
3. Verifique que a opcao **Remover projeto** nao aparece no menu de projetos
4. Acesse **Gerenciar Tarefas** > **Listar tarefas** > selecione o projeto 1
5. Faca logout

### Teste com perfil Colaborador

1. Faca login com `colab1` / `senha123`
2. Acesse **Minhas Tarefas** para ver as tarefas atribuidas a Joao Silva
3. Acesse **Atualizar Status de Tarefa** > ID 2 > escolha Em Andamento
4. Acesse **Projetos em que Participo** para ver o Sistema de RH
5. Acesse **Meu Relatorio de Desempenho**
6. Faca logout

### Teste com perfil Professor/Avaliador

1. Faca login com `professor` / `prof123`
2. Explore todos os menus de Administrador
3. Cadastre novos projetos, equipes, tarefas
4. Verifique a consistencia dos relatorios

---

## Autor

Projeto desenvolvido como avaliacao pratica da disciplina de
Programacao Orientada a Objetos utilizando a linguagem Java.
