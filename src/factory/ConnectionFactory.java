package factory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Padrão Factory: único lugar do projeto que sabe como criar uma conexão JDBC.
 *
 * Os dados de acesso têm valores padrão para ambiente local e podem ser
 * sobrescritos pelas variáveis de ambiente DB_URL, DB_USER e DB_PASSWORD.
 */
public final class ConnectionFactory {

    private static final String URL_PADRAO =
            "jdbc:mysql://localhost:3306/biblioteca_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USUARIO_PADRAO = "root";
    private static final String SENHA_PADRAO = "root";

    private ConnectionFactory() {
    }

    public static Connection criarConexao() throws SQLException {
        return DriverManager.getConnection(
                lerConfiguracao("DB_URL", URL_PADRAO),
                lerConfiguracao("DB_USER", USUARIO_PADRAO),
                lerConfiguracao("DB_PASSWORD", SENHA_PADRAO));
    }

    private static String lerConfiguracao(String variavel, String valorPadrao) {
        String valor = System.getenv(variavel);
        return (valor == null || valor.isBlank()) ? valorPadrao : valor;
    }
}
