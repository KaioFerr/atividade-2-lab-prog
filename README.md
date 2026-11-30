# Sistema de Gerenciamento de Biblioteca — Entrega 1

Aplicação desktop em **Java Swing** + **MySQL** para a biblioteca comunitária
*Conhecimento para Todos*. Ela usa os padrões **MVC**, **DAO**, **Factory** e
**Singleton**, com acesso ao banco via **JDBC**.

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
   `src/factory/ConnectionFactory.java`. Também dá para sobrescrever pelas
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
├── model        Usuario, Livro
├── view         LoginView, MenuPrincipalView, LivroView
├── controller   LoginController, MenuPrincipalController, LivroController
├── dao          UsuarioDAO, LivroDAO, DAOException
├── factory      ConnectionFactory
├── database     DatabaseConnection
├── util         SenhaUtil (hash de senha)
└── Main.java
database
└── biblioteca_db.sql
docs/screenshots  capturas de tela
```

## Como os padrões foram aplicados

### MVC (Model-View-Controller)

| Camada | Classes | Responsabilidade |
|---|---|---|
| **Model** | `Usuario`, `Livro` | Só representam os dados (atributos, getters e setters), sem lógica de tela ou de banco. |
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

Todo o SQL do sistema está nessas duas classes, como constantes. Views e
controllers não conhecem SQL nem `java.sql`. Erros de banco são convertidos em
`DAOException`, com mensagem amigável (por exemplo, ISBN duplicado), para que
`SQLException` não se espalhe pelas outras camadas.

### JDBC

As operações usam `PreparedStatement` com parâmetros (`?`), o que evita SQL
injection, e `try-with-resources`, que fecha automaticamente `Connection`,
`PreparedStatement` e `ResultSet`. No cadastro, o ID gerado pelo `AUTO_INCREMENT`
é lido com `Statement.RETURN_GENERATED_KEYS`.

### Factory — `ConnectionFactory`

É a única classe que sabe **como** criar uma conexão: URL, usuário, senha e
driver. Ela expõe `criarConexao()`, e os dados de acesso não aparecem em mais
nenhum lugar do projeto. Para trocar de servidor, basta mudar essa classe ou as
variáveis de ambiente.

### Singleton — `DatabaseConnection`

- Construtor **privado** e método estático `getInstance()` (`synchronized`), que
  cria a instância na primeira chamada e devolve sempre a mesma depois disso.
- Os DAOs obtêm o gerenciador com `DatabaseConnection.getInstance()` e pedem
  conexões com `getConnection()`, que delega para a `ConnectionFactory`.
- Como o enunciado permite, o Singleton é o **gerenciador**, não a conexão
  física: cada operação abre e fecha a sua conexão, o que evita uma conexão
  esquecida aberta ou derrubada por timeout.
- `testarConexao()` é usado no `Main` para avisar logo na abertura se o MySQL
  estiver fora do ar.

### Segurança da senha

`SenhaUtil` usa **PBKDF2-HMAC-SHA256** (nativo do JDK, sem dependências), com
salt aleatório de 16 bytes e 210.000 iterações. O valor salvo tem o formato
`pbkdf2$iteracoes$salt$hash`. A comparação é feita em tempo constante
(`MessageDigest.isEqual`).

### Clean Code

- Nomes descritivos em português, alinhados ao domínio (`pesquisarPorTituloOuAutor`, `lerFormulario`).
- Métodos curtos com uma responsabilidade cada (`exigirTexto`, `converterInteiro`, `preencherCampos`, `mapear`).
- Sem duplicação: `preencherCampos` é compartilhado entre INSERT e UPDATE, e `executarConsulta`/`mapear` entre todas as consultas.
- Comentários apenas onde explicam uma decisão.

## Capturas de tela

| | |
|---|---|
| Login<br>![](docs/screenshots/01-login.png) | Credenciais inválidas<br>![](docs/screenshots/02-login-invalido.png) |
| Menu principal<br>![](docs/screenshots/03-menu-principal.png) | Listagem de livros<br>![](docs/screenshots/04-listagem-livros.png) |
| Cadastro<br>![](docs/screenshots/05-cadastro-preenchido.png) | Cadastro concluído<br>![](docs/screenshots/06-cadastro-sucesso.png) |
| Pesquisa por título/autor<br>![](docs/screenshots/07-pesquisa-titulo-autor.png) | Consulta por ID<br>![](docs/screenshots/08-busca-por-id.png) |
| Atualização<br>![](docs/screenshots/09-atualizacao.png) | Validação de campos<br>![](docs/screenshots/10-validacao.png) |
| Confirmação de exclusão<br>![](docs/screenshots/11-exclusao-confirmacao.png) | Exclusão concluída<br>![](docs/screenshots/12-exclusao-sucesso.png) |
