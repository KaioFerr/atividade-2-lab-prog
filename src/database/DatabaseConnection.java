package database;

import factory.ConnectionFactory;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Padrão Singleton: existe uma única instância do gerenciador de conexões
 * durante toda a execução da aplicação.
 *
 * O gerenciador não mantém uma conexão física aberta o tempo todo; ele pede
 * uma conexão nova à ConnectionFactory a cada operação, e quem a usa fecha
 * com try-with-resources.
 */
public final class DatabaseConnection {

    private static DatabaseConnection instancia;

    // Construtor privado: ninguém de fora consegue criar outra instância
    private DatabaseConnection() {
    }

    public static synchronized DatabaseConnection getInstance() {
        if (instancia == null) {
            instancia = new DatabaseConnection();
        }
        return instancia;
    }

    public Connection getConnection() throws SQLException {
        return ConnectionFactory.criarConexao();
    }

    /** Usado na inicialização para avisar cedo se o banco estiver fora do ar. */
    public boolean testarConexao() {
        try (Connection conexao = getConnection()) {
            return conexao.isValid(2);
        } catch (SQLException e) {
            return false;
        }
    }
}
