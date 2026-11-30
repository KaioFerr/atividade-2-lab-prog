package controller;

import dao.LivroDAO;
import model.Usuario;
import view.LivroView;
import view.MenuPrincipalView;

/**
 * Navegação a partir do menu principal.
 */
public class MenuPrincipalController {

    private final MenuPrincipalView view;

    public MenuPrincipalController(Usuario usuarioLogado) {
        this.view = new MenuPrincipalView(usuarioLogado.getNome());
        view.aoClicarGerenciarLivros(evento -> abrirGerenciamentoDeLivros());
        view.aoClicarSair(evento -> System.exit(0));
    }

    public void iniciar() {
        view.setVisible(true);
    }

    private void abrirGerenciamentoDeLivros() {
        new LivroController(new LivroView(), new LivroDAO()).iniciar();
    }
}
