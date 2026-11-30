package controller;

import dao.DAOException;
import dao.LivroDAO;
import model.Livro;
import view.LivroView;

import java.time.Year;
import java.util.List;
import java.util.Optional;

/**
 * Recebe as ações da LivroView, valida os dados e aciona o LivroDAO.
 */
public class LivroController {

    private static final int ANO_MINIMO = 1450; // invenção da prensa de Gutenberg
    private static final int TAMANHO_MAX_TITULO = 150;
    private static final int TAMANHO_MAX_TEXTO = 100;
    private static final int TAMANHO_MAX_ISBN = 20;

    private final LivroView view;
    private final LivroDAO livroDAO;

    public LivroController(LivroView view, LivroDAO livroDAO) {
        this.view = view;
        this.livroDAO = livroDAO;
        registrarEventos();
    }

    public void iniciar() {
        listarTodos();
        view.setVisible(true);
    }

    private void registrarEventos() {
        view.aoClicarNovo(evento -> view.limparFormulario());
        view.aoClicarSalvar(evento -> salvar());
        view.aoClicarExcluir(evento -> excluir());
        view.aoClicarPesquisar(evento -> pesquisar());
        view.aoClicarBuscarPorId(evento -> buscarPorId());
        view.aoClicarListarTodos(evento -> listarTodos());
        view.aoSelecionarLivro(this::carregarNoFormulario);
    }

    // ---------- Ações ----------

    /** Cadastra quando o formulário não tem ID; caso contrário, atualiza. */
    private void salvar() {
        try {
            Livro livro = lerFormulario();
            if (livro.getId() == null) {
                livroDAO.inserir(livro);
                view.mostrarMensagem("Livro cadastrado com ID " + livro.getId() + ".");
            } else if (livroDAO.atualizar(livro)) {
                view.mostrarMensagem("Livro atualizado.");
            } else {
                view.mostrarErro("Livro não encontrado. Ele pode ter sido excluído.");
            }
            view.limparFormulario();
            listarTodos();
        } catch (IllegalArgumentException | DAOException e) {
            view.mostrarErro(e.getMessage());
        }
    }

    private void excluir() {
        String idTexto = view.getIdTexto();
        if (idTexto.isEmpty()) {
            view.mostrarErro("Selecione na tabela o livro que deseja excluir.");
            return;
        }
        if (!view.confirmar("Excluir o livro \"" + view.getTitulo() + "\"?")) return;

        try {
            if (livroDAO.excluir(Integer.parseInt(idTexto))) {
                view.mostrarMensagem("Livro excluído.");
            } else {
                view.mostrarErro("Livro não encontrado.");
            }
            view.limparFormulario();
            listarTodos();
        } catch (DAOException e) {
            view.mostrarErro(e.getMessage());
        }
    }

    private void pesquisar() {
        String termo = view.getTermoPesquisa();
        if (termo.isEmpty()) {
            listarTodos();
            return;
        }
        executarConsulta(() -> livroDAO.pesquisarPorTituloOuAutor(termo));
    }

    private void buscarPorId() {
        try {
            int id = converterInteiro(view.getIdBuscaTexto(), "ID");
            Optional<Livro> livro = livroDAO.buscarPorId(id);
            if (livro.isPresent()) {
                view.exibirLivros(List.of(livro.get()));
                view.preencherFormulario(livro.get());
            } else {
                view.mostrarErro("Nenhum livro com ID " + id + ".");
            }
        } catch (IllegalArgumentException | DAOException e) {
            view.mostrarErro(e.getMessage());
        }
    }

    private void listarTodos() {
        executarConsulta(livroDAO::listarTodos);
    }

    private void carregarNoFormulario(int id) {
        try {
            livroDAO.buscarPorId(id).ifPresent(view::preencherFormulario);
        } catch (DAOException e) {
            view.mostrarErro(e.getMessage());
        }
    }

    private void executarConsulta(Consulta consulta) {
        try {
            view.exibirLivros(consulta.executar());
        } catch (DAOException e) {
            view.mostrarErro(e.getMessage());
        }
    }

    @FunctionalInterface
    private interface Consulta {
        List<Livro> executar();
    }

    // ---------- Validação ----------

    /**
     * Converte os campos da tela em um Livro válido.
     * @throws IllegalArgumentException com a mensagem a ser exibida ao usuário
     */
    private Livro lerFormulario() {
        String titulo = exigirTexto(view.getTitulo(), "Título", TAMANHO_MAX_TITULO);
        String autor = exigirTexto(view.getAutor(), "Autor", TAMANHO_MAX_TEXTO);
        String editora = exigirTexto(view.getEditora(), "Editora", TAMANHO_MAX_TEXTO);
        String isbn = exigirTexto(view.getIsbn(), "ISBN", TAMANHO_MAX_ISBN);

        int ano = converterInteiro(view.getAnoTexto(), "Ano de publicação");
        int anoAtual = Year.now().getValue();
        if (ano < ANO_MINIMO || ano > anoAtual) {
            throw new IllegalArgumentException("Ano de publicação deve estar entre " + ANO_MINIMO + " e " + anoAtual + ".");
        }

        int quantidade = converterInteiro(view.getQuantidadeTexto(), "Quantidade");
        if (quantidade < 0) {
            throw new IllegalArgumentException("Quantidade não pode ser negativa.");
        }

        Integer id = view.getIdTexto().isEmpty() ? null : Integer.valueOf(view.getIdTexto());
        return new Livro(id, titulo, autor, editora, ano, isbn, quantidade);
    }

    private String exigirTexto(String valor, String campo, int tamanhoMaximo) {
        if (valor.isEmpty()) {
            throw new IllegalArgumentException("O campo " + campo + " é obrigatório.");
        }
        if (valor.length() > tamanhoMaximo) {
            throw new IllegalArgumentException("O campo " + campo + " aceita no máximo " + tamanhoMaximo + " caracteres.");
        }
        return valor;
    }

    private int converterInteiro(String valor, String campo) {
        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("O campo " + campo + " deve ser um número inteiro.");
        }
    }
}
