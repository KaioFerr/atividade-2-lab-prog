package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

/**
 * Tela principal exibida após o login.
 */
public class MenuPrincipalView extends JFrame {

    private final JButton botaoGerenciarLivros = new JButton("Gerenciar livros");
    private final JButton botaoSair = new JButton("Sair");

    public MenuPrincipalView(String nomeUsuario) {
        super("Biblioteca Conhecimento para Todos - Menu principal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setContentPane(criarPainel(nomeUsuario));
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel criarPainel(String nomeUsuario) {
        JPanel painel = new JPanel(new BorderLayout(10, 20));
        painel.setBorder(BorderFactory.createEmptyBorder(25, 40, 25, 40));

        JLabel boasVindas = new JLabel("Bem-vindo(a), " + nomeUsuario + "!", SwingConstants.CENTER);
        boasVindas.setFont(boasVindas.getFont().deriveFont(Font.BOLD, 18f));
        painel.add(boasVindas, BorderLayout.NORTH);

        JPanel botoes = new JPanel(new GridLayout(0, 1, 0, 10));
        botaoGerenciarLivros.setPreferredSize(new Dimension(360, 40));
        botoes.add(botaoGerenciarLivros);
        botoes.add(botaoSair);
        painel.add(botoes, BorderLayout.CENTER);

        return painel;
    }

    public void aoClicarGerenciarLivros(ActionListener listener) {
        botaoGerenciarLivros.addActionListener(listener);
    }

    public void aoClicarSair(ActionListener listener) {
        botaoSair.addActionListener(listener);
    }
}
