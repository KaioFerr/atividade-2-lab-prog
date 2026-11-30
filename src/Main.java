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

        // Fecha a EntityManagerFactory (e o pool de conexões) ao sair
        Runtime.getRuntime().addShutdownHook(new Thread(DatabaseConnection::fechar));

        SwingUtilities.invokeLater(() -> {
            if (!DatabaseConnection.testarConexao()) {
                JOptionPane.showMessageDialog(null,
                        "Não foi possível conectar ao banco biblioteca_db.\n"
                                + "Verifique se o MySQL está em execução e os dados em persistence.xml.",
                        "Erro de conexão", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
            new LoginController(new LoginView(), new UsuarioDAO()).iniciar();
        });
    }
}
