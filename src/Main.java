import controller.LoginController;
import dao.UsuarioDAO;
import database.DatabaseConnection;
import view.LoginView;

import javax.swing.*;
import java.util.Locale;

public class Main {

    public static void main(String[] args) {
        // Botões padrão dos diálogos ("Sim", "Não", "Cancelar") em português
        Locale.setDefault(Locale.forLanguageTag("pt-BR"));
        JComponent.setDefaultLocale(Locale.getDefault());

        SwingUtilities.invokeLater(() -> {
            if (!DatabaseConnection.getInstance().testarConexao()) {
                JOptionPane.showMessageDialog(null,
                        "Não foi possível conectar ao banco biblioteca_db.\n"
                                + "Verifique se o MySQL está em execução e os dados em ConnectionFactory.",
                        "Erro de conexão", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
            new LoginController(new LoginView(), new UsuarioDAO()).iniciar();
        });
    }
}
