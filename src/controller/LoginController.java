package controller;

import dao.DAOException;
import dao.UsuarioDAO;
import model.Usuario;
import view.LoginView;

import java.util.Arrays;
import java.util.Optional;

/**
 * Recebe a ação de login, valida os campos e consulta o UsuarioDAO.
 */
public class LoginController {

    private final LoginView view;
    private final UsuarioDAO usuarioDAO;

    public LoginController(LoginView view, UsuarioDAO usuarioDAO) {
        this.view = view;
        this.usuarioDAO = usuarioDAO;
        view.aoClicarEntrar(evento -> autenticar());
    }

    public void iniciar() {
        view.setVisible(true);
    }

    private void autenticar() {
        String email = view.getEmail();
        char[] senhaDigitada = view.getSenha();

        try {
            if (email.isEmpty() || senhaDigitada.length == 0) {
                view.mostrarErro("Informe e-mail e senha.");
                return;
            }

            Optional<Usuario> usuario = usuarioDAO.autenticar(email, new String(senhaDigitada));
            if (usuario.isPresent()) {
                abrirMenuPrincipal(usuario.get());
            } else {
                view.mostrarErro("E-mail ou senha inválidos.");
                view.limparSenha();
            }
        } catch (DAOException e) {
            view.mostrarErro(e.getMessage() + "\nVerifique se o MySQL está em execução.");
        } finally {
            Arrays.fill(senhaDigitada, '\0'); // não deixa a senha em memória à toa
        }
    }

    private void abrirMenuPrincipal(Usuario usuario) {
        view.dispose();
        new MenuPrincipalController(usuario).iniciar();
    }
}
