package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

/**
 * Tela de login. Só monta os componentes; a lógica fica no LoginController.
 */
public class LoginView extends JFrame {

    private final JTextField campoEmail = new JTextField(22);
    private final JPasswordField campoSenha = new JPasswordField(22);
    private final JButton botaoEntrar = new JButton("Entrar");

    public LoginView() {
        super("Biblioteca Conhecimento para Todos - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setContentPane(criarPainel());
        getRootPane().setDefaultButton(botaoEntrar); // Enter aciona o login
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel criarPainel() {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel titulo = new JLabel("Acesso ao sistema");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 18f));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        painel.add(titulo, gbc);

        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.WEST;
        adicionarLinha(painel, gbc, 1, "E-mail:", campoEmail);
        adicionarLinha(painel, gbc, 2, "Senha:", campoSenha);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        painel.add(botaoEntrar, gbc);

        return painel;
    }

    private void adicionarLinha(JPanel painel, GridBagConstraints gbc, int linha, String rotulo, JComponent campo) {
        gbc.gridx = 0;
        gbc.gridy = linha;
        painel.add(new JLabel(rotulo), gbc);
        gbc.gridx = 1;
        painel.add(campo, gbc);
    }

    public String getEmail() {
        return campoEmail.getText().trim();
    }

    public char[] getSenha() {
        return campoSenha.getPassword();
    }

    public void limparSenha() {
        campoSenha.setText("");
        campoSenha.requestFocusInWindow();
    }

    public void aoClicarEntrar(ActionListener listener) {
        botaoEntrar.addActionListener(listener);
    }

    public void mostrarErro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
    }
}
