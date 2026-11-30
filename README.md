# Sistema de Gerenciamento de Biblioteca — Entrega 2

Aplicação desktop em **Java Swing** + **MySQL** para a biblioteca comunitária
*Conhecimento para Todos*. Ela usa os padrões **MVC**, **DAO**, **Factory** e
**Singleton**, com persistência via **JPA/Hibernate** (mapeamento
objeto-relacional).

| Entrega | Persistência | Branch |
|---|---|---|
| 1 | JDBC puro (`PreparedStatement`, SQL escrito à mão) | `feat/entrega-1-biblioteca` |
| 2 | JPA/Hibernate (entidades anotadas, JPQL, `EntityManager`) | `feat/entrega-2-jpa` |

## Demonstração

![Sistema rodando: login, cadastro, pesquisa, edição, validação e exclusão de livros](docs/video/sistema-rodando.gif)

Fluxo gravado da aplicação rodando: tentativa de login com senha errada,
login válido, cadastro de livro, pesquisa por autor, edição a partir da
tabela, consulta por ID, validação de campos e exclusão com confirmação.
Versão em MP4: [`docs/video/sistema-rodando.mp4`](docs/video/sistema-rodando.mp4).

## Funcionalidades

- Login de funcionários e voluntários (e-mail + senha), validado no MySQL, com
  senha armazenada como **hash PBKDF2** e nunca em texto puro.
- Gerenciamento de livros: cadastrar, listar, consultar por ID, pesquisar por
  título ou autor, atualizar e excluir.

## Como executar

**Pré-requisitos:** JDK 17+, Maven e MySQL 8.

1. Crie o banco, as tabelas e os registros de teste:

   ```bash
   mysql -u root -p < database/biblioteca_db.sql
   ```

2. Ajuste usuário e senha do MySQL. O padrão é `root` / `root`, definido em
   `resources/META-INF/persistence.xml`. Também dá para sobrescrever pelas
   variáveis de ambiente `DB_URL`, `DB_USER` e `DB_PASSWORD`.

3. Execute:

   ```bash
   mvn compile exec:java
   ```

   No IntelliJ: abra o `pom.xml` como projeto Maven e rode a classe `Main`.

**Usuários de teste**

| E-mail | Senha |
|---|---|
| admin@biblioteca.com | admin123 |
| voluntario@biblioteca.com | voluntario123 |

Para cadastrar outro usuário via SQL, gere o hash da senha com
`java -cp target/classes util.SenhaUtil <senha>` e use o resultado na coluna `senha`.

## Estrutura do projeto

```
src
├── model        Usuario, Livro (entidades JPA)
├── view         LoginView, MenuPrincipalView, LivroView
├── controller   LoginController, MenuPrincipalController, LivroController
├── dao          DAOBase, UsuarioDAO, LivroDAO, DAOException
├── factory      ConnectionFactory (cria a EntityManagerFactory)
├── database     DatabaseConnection (Singleton da EntityManagerFactory)
├── util         SenhaUtil (hash de senha)
└── Main.java
resources
└── META-INF/persistence.xml   unidade de persistência "bibliotecaPU"
database
└── biblioteca_db.sql
docs/screenshots  capturas de tela
```

## Como os padrões foram aplicados

### MVC (Model-View-Controller)

| Camada | Classes | Responsabilidade |
|---|---|---|
| **Model** | `Usuario`, `Livro` | Representam os dados. Na Entrega 2 viraram **entidades JPA**: as anotações descrevem o mapeamento para as tabelas, mas as classes continuam sem lógica de tela ou de banco. |
| **View** | `LoginView`, `MenuPrincipalView`, `LivroView` | Montam os componentes Swing e expõem métodos como `getTitulo()`, `exibirLivros(...)` e `aoClicarSalvar(listener)`. Não acessam o banco e não validam dados. |
| **Controller** | `LoginController`, `MenuPrincipalController`, `LivroController` | Registram os listeners nos botões da view, validam a entrada (campos obrigatórios, tamanho máximo, ano e quantidade numéricos), chamam o DAO e atualizam a view com o resultado ou com mensagens de erro. |

Exemplo do fluxo ao salvar um livro: `LivroView` (clique em *Salvar*) →
`LivroController.salvar()` valida e monta um `Livro` → `LivroDAO.inserir()` ou
`atualizar()` → o controller chama `view.exibirLivros(...)` para atualizar a tabela.

### DAO (Data Access Object)

- `UsuarioDAO`: busca o usuário pelo e-mail e faz a **autenticação** (`autenticar`),
  comparando a senha digitada com o hash salvo.
- `LivroDAO`: `inserir`, `listarTodos`, `buscarPorId`, `pesquisarPorTituloOuAutor`,
  `atualizar` e `excluir`.

- `DAOBase`: classe abstrata com `consultar(...)` e `executarEmTransacao(...)`.
  Ela abre e fecha o `EntityManager` e faz `begin`/`commit`/`rollback`, para
  que nenhum DAO repita esse código.

As consultas ficam nos DAOs, em **JPQL**. Views e controllers não conhecem JPA
nem SQL. Erros de persistência são convertidos em `DAOException`, com mensagem
amigável (por exemplo, ISBN duplicado). Como a assinatura pública dos DAOs é a
mesma da Entrega 1, **nenhum controller nem view precisou mudar** na troca de
JDBC para JPA. Esse é o principal ganho do padrão DAO.

### JPA/Hibernate (Entrega 2)

**Mapeamento objeto-relacional.** As classes do model são entidades:

| Anotação | Onde | Efeito |
|---|---|---|
| `@Entity`, `@Table(name = "livro")` | `Livro` | Liga a classe à tabela |
| `@Id`, `@GeneratedValue(strategy = IDENTITY)` | `id` | Chave primária gerada pelo `AUTO_INCREMENT` do MySQL |
| `@Column(name = "ano_publicacao")` | `anoPublicacao` | Liga o atributo em camelCase à coluna com outro nome |
| `@Column(unique = true, length = 20)` | `isbn`, `email` | Documenta as restrições do banco |

**Operações no `LivroDAO`:**

| Operação | Entrega 1 (JDBC) | Entrega 2 (JPA) |
|---|---|---|
| Cadastrar | `INSERT` + `RETURN_GENERATED_KEYS` | `em.persist(livro)`, que preenche o id sozinho |
| Buscar por ID | `SELECT ... WHERE id = ?` + mapeamento manual | `em.find(Livro.class, id)` |
| Listar / pesquisar | SQL + loop no `ResultSet` | JPQL: `SELECT l FROM Livro l WHERE LOWER(l.titulo) LIKE :termo ...` |
| Atualizar | `UPDATE ... SET ...` | `em.merge(livro)` |
| Excluir | `DELETE ... WHERE id = ?` | `em.find(...)` + `em.remove(livro)` |

O código de mapeamento manual (`mapear(ResultSet)`, `preencherCampos(...)`)
deixou de existir: o Hibernate gera o SQL e converte linhas em objetos.

Consultas JPQL usam parâmetros nomeados (`:termo`), que também protegem
contra SQL injection.

**`persistence.xml`.** Define a unidade de persistência `bibliotecaPU`, as
entidades e a conexão. `hibernate.hbm2ddl.auto=validate` faz o Hibernate
conferir, na inicialização, se o mapeamento bate com as tabelas criadas pelo
script SQL. Para ver o SQL gerado, mude `hibernate.show_sql` para `true`.

### Factory — `ConnectionFactory`

É a única classe que sabe **como** criar a infraestrutura de acesso ao banco.
Na Entrega 1 ela criava `Connection` JDBC; na Entrega 2, `criarEntityManagerFactory()`
cria a `EntityManagerFactory` da unidade `bibliotecaPU`, aplicando as
variáveis de ambiente `DB_URL`, `DB_USER` e `DB_PASSWORD` quando definidas.

### Singleton — `DatabaseConnection`

- Construtor **privado** e método estático `getInstance()` (`synchronized`), que
  cria a instância na primeira chamada e devolve sempre a mesma depois disso.
- Na Entrega 2 o Singleton guarda a **`EntityManagerFactory`**. Ela é cara de
  criar (lê o mapeamento, valida o esquema, abre o pool de conexões) e deve
  existir uma só por aplicação, o que torna o padrão especialmente adequado aqui.
- `getEntityManager()` devolve um `EntityManager` novo a cada operação. Ele é
  leve e não é thread-safe, então não deve ser compartilhado.
- `testarConexao()` é usado no `Main` para avisar logo na abertura se o MySQL
  estiver fora do ar, e `fechar()` é chamado por um *shutdown hook* para
  liberar o pool ao sair.

### Segurança da senha

`SenhaUtil` usa **PBKDF2-HMAC-SHA256** (nativo do JDK, sem dependências), com
salt aleatório de 16 bytes e 210.000 iterações. O valor salvo tem o formato
`pbkdf2$iteracoes$salt$hash`. A comparação é feita em tempo constante
(`MessageDigest.isEqual`).

### Clean Code

- Nomes descritivos em português, alinhados ao domínio (`pesquisarPorTituloOuAutor`, `lerFormulario`).
- Métodos curtos com uma responsabilidade cada (`exigirTexto`, `converterInteiro`, `executarEmTransacao`, `violouRestricao`).
- Sem duplicação: o controle de `EntityManager` e transações fica uma única vez no `DAOBase`.
- Comentários apenas onde explicam uma decisão.

## Capturas de tela

As telas são as mesmas nas duas entregas: a troca de JDBC para JPA ficou
restrita às camadas DAO, Factory e Singleton.

| | |
|---|---|
| Login<br>![](docs/screenshots/01-login.png) | Credenciais inválidas<br>![](docs/screenshots/02-login-invalido.png) |
| Menu principal<br>![](docs/screenshots/03-menu-principal.png) | Listagem de livros<br>![](docs/screenshots/04-listagem-livros.png) |
| Cadastro<br>![](docs/screenshots/05-cadastro-preenchido.png) | Cadastro concluído<br>![](docs/screenshots/06-cadastro-sucesso.png) |
| Pesquisa por título/autor<br>![](docs/screenshots/07-pesquisa-titulo-autor.png) | Consulta por ID<br>![](docs/screenshots/08-busca-por-id.png) |
| Atualização<br>![](docs/screenshots/09-atualizacao.png) | Validação de campos<br>![](docs/screenshots/10-validacao.png) |
| Confirmação de exclusão<br>![](docs/screenshots/11-exclusao-confirmacao.png) | Exclusão concluída<br>![](docs/screenshots/12-exclusao-sucesso.png) |
