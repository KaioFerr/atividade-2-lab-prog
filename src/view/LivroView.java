package view;

import model.Livro;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.function.IntConsumer;

/**
 * Tela de gerenciamento do acervo: formulário, pesquisa e tabela de livros.
 * Expõe os valores digitados como texto; validar e converter é papel do LivroController.
 */
public class LivroView extends JFrame {

    private static final String[] COLUNAS = {"ID", "Título", "Autor", "Editora", "Ano", "ISBN", "Qtd."};

    private final JTextField campoId = new JTextField(6);
    private final JTextField campoTitulo = new JTextField(25);
    private final JTextField campoAutor = new JTextField(25);
    private final JTextField campoEditora = new JTextField(25);
    private final JTextField campoAno = new JTextField(6);
    private final JTextField campoIsbn = new JTextField(15);
    private final JTextField campoQuantidade = new JTextField(6);

    private final JTextField campoPesquisa = new JTextField(20);
    private final JTextField campoBuscaId = new JTextField(5);

    private final JButton botaoNovo = new JButton("Novo");
    private final JButton botaoSalvar = new JButton("Salvar");
    private final JButton botaoExcluir = new JButton("Excluir");
    private final JButton botaoPesquisar = new JButton("Pesquisar");
    private final JButton botaoBuscarId = new JButton("Buscar por ID");
    private final JButton botaoListarTodos = new JButton("Listar todos");

    private final DefaultTableModel modeloTabela = new DefaultTableModel(COLUNAS, 0) {
        @Override
        public boolean isCellEditable(int linha, int coluna) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modeloTabela);

    public LivroView() {
        super("Gerenciamento de livros");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        campoId.setEditable(false); // o ID é gerado pelo banco
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.getTableHeader().setReorderingAllowed(false);

        JPanel conteudo = new JPanel(new BorderLayout(10, 10));
        conteudo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        conteudo.add(criarPainelFormulario(), BorderLayout.NORTH);
        conteudo.add(new JScrollPane(tabela), BorderLayout.CENTER);
        conteudo.add(criarPainelPesquisa(), BorderLayout.SOUTH);
        setContentPane(conteudo);

        setSize(900, 600);
        setLocationRelativeTo(null);
    }

    private JPanel criarPainelFormulario() {
        JPanel campos = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;

        adicionarCampo(campos, gbc, 0, 0, "ID:", campoId);
        adicionarCampo(campos, gbc, 0, 1, "Título:", campoTitulo);
        adicionarCampo(campos, gbc, 0, 2, "Autor:", campoAutor);
        adicionarCampo(campos, gbc, 0, 3, "Editora:", campoEditora);
        adicionarCampo(campos, gbc, 2, 1, "Ano de publicação:", campoAno);
        adicionarCampo(campos, gbc, 2, 2, "ISBN:", campoIsbn);
        adicionarCampo(campos, gbc, 2, 3, "Quantidade:", campoQuantidade);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(botaoNovo);
        botoes.add(botaoSalvar);
        botoes.add(botaoExcluir);

        JPanel painel = new JPanel(new BorderLayout());
        painel.setBorder(BorderFactory.createTitledBorder("Dados do livro"));
        painel.add(campos, BorderLayout.CENTER);
        painel.add(botoes, BorderLayout.SOUTH);
        return painel;
    }

    private JPanel criarPainelPesquisa() {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        painel.setBorder(BorderFactory.createTitledBorder("Consultas"));
        painel.add(new JLabel("Título ou autor:"));
        painel.add(campoPesquisa);
        painel.add(botaoPesquisar);
        painel.add(Box.createHorizontalStrut(15));
        painel.add(new JLabel("ID:"));
        painel.add(campoBuscaId);
        painel.add(botaoBuscarId);
        painel.add(Box.createHorizontalStrut(15));
        painel.add(botaoListarTodos);
        return painel;
    }

    private void adicionarCampo(JPanel painel, GridBagConstraints gbc, int coluna, int linha,
                                String rotulo, JComponent campo) {
        gbc.gridx = coluna;
        gbc.gridy = linha;
        painel.add(new JLabel(rotulo), gbc);
        gbc.gridx = coluna + 1;
        painel.add(campo, gbc);
    }

    // ---------- Leitura do formulário ----------

    public String getIdTexto() {
        return campoId.getText().trim();
    }

    public String getTitulo() {
        return campoTitulo.getText().trim();
    }

    public String getAutor() {
        return campoAutor.getText().trim();
    }

    public String getEditora() {
        return campoEditora.getText().trim();
    }

    public String getAnoTexto() {
        return campoAno.getText().trim();
    }

    public String getIsbn() {
        return campoIsbn.getText().trim();
    }

    public String getQuantidadeTexto() {
        return campoQuantidade.getText().trim();
    }

    public String getTermoPesquisa() {
        return campoPesquisa.getText().trim();
    }

    public String getIdBuscaTexto() {
        return campoBuscaId.getText().trim();
    }

    // ---------- Atualização da tela ----------

    public void preencherFormulario(Livro livro) {
        campoId.setText(String.valueOf(livro.getId()));
        campoTitulo.setText(livro.getTitulo());
        campoAutor.setText(livro.getAutor());
        campoEditora.setText(livro.getEditora());
        campoAno.setText(String.valueOf(livro.getAnoPublicacao()));
        campoIsbn.setText(livro.getIsbn());
        campoQuantidade.setText(String.valueOf(livro.getQuantidade()));
    }

    public void limparFormulario() {
        for (JTextField campo : List.of(campoId, campoTitulo, campoAutor, campoEditora,
                campoAno, campoIsbn, campoQuantidade)) {
            campo.setText("");
        }
        tabela.clearSelection();
        campoTitulo.requestFocusInWindow();
    }

    public void exibirLivros(List<Livro> livros) {
        modeloTabela.setRowCount(0);
        for (Livro livro : livros) {
            modeloTabela.addRow(new Object[]{
                    livro.getId(), livro.getTitulo(), livro.getAutor(), livro.getEditora(),
                    livro.getAnoPublicacao(), livro.getIsbn(), livro.getQuantidade()
            });
        }
    }

    public void mostrarMensagem(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Informação", JOptionPane.INFORMATION_MESSAGE);
    }

    public void mostrarErro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    public boolean confirmar(String mensagem) {
        return JOptionPane.showConfirmDialog(this, mensagem, "Confirmação",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    // ---------- Registro de eventos (usado pelo controller) ----------

    public void aoClicarNovo(ActionListener listener) {
        botaoNovo.addActionListener(listener);
    }

    public void aoClicarSalvar(ActionListener listener) {
        botaoSalvar.addActionListener(listener);
    }

    public void aoClicarExcluir(ActionListener listener) {
        botaoExcluir.addActionListener(listener);
    }

    public void aoClicarPesquisar(ActionListener listener) {
        botaoPesquisar.addActionListener(listener);
        campoPesquisa.addActionListener(listener); // Enter no campo também pesquisa
    }

    public void aoClicarBuscarPorId(ActionListener listener) {
        botaoBuscarId.addActionListener(listener);
        campoBuscaId.addActionListener(listener);
    }

    public void aoClicarListarTodos(ActionListener listener) {
        botaoListarTodos.addActionListener(listener);
    }

    /** Avisa o controller qual ID foi selecionado na tabela. */
    public void aoSelecionarLivro(IntConsumer listener) {
        tabela.getSelectionModel().addListSelectionListener(evento -> {
            int linha = tabela.getSelectedRow();
            if (!evento.getValueIsAdjusting() && linha >= 0) {
                listener.accept((Integer) modeloTabela.getValueAt(linha, 0));
            }
        });
    }
}
