package dao;

import database.DatabaseConnection;
import model.Usuario;
import util.SenhaUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Acesso à tabela usuario. Responsável pela autenticação.
 */
public class UsuarioDAO {

    private static final String SQL_BUSCAR_POR_EMAIL =
            "SELECT id, nome, email, senha FROM usuario WHERE email = ?";

    private final DatabaseConnection database = DatabaseConnection.getInstance();

    /**
     * Retorna o usuário quando o e-mail existe e a senha confere com o hash salvo.
     */
    public Optional<Usuario> autenticar(String email, String senha) {
        return buscarPorEmail(email)
                .filter(usuario -> SenhaUtil.verificar(senha, usuario.getSenha()));
    }

    public Optional<Usuario> buscarPorEmail(String email) {
        try (Connection conexao = database.getConnection();
             PreparedStatement stmt = conexao.prepareStatement(SQL_BUSCAR_POR_EMAIL)) {

            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao consultar usuário no banco de dados", e);
        }
    }

    private Usuario mapear(ResultSet rs) throws SQLException {
        return new Usuario(
                rs.getInt("id"),
                rs.getString("nome"),
                rs.getString("email"),
                rs.getString("senha"));
    }
}
