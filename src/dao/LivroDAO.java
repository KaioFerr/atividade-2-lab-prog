package dao;

import database.DatabaseConnection;
import model.Livro;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Acesso à tabela livro: cadastro, consulta, listagem, atualização e exclusão.
 * Todo o SQL de livros fica concentrado aqui.
 */
public class LivroDAO {

    private static final String COLUNAS = "id, titulo, autor, editora, ano_publicacao, isbn, quantidade";

    private static final String SQL_INSERIR =
            "INSERT INTO livro (titulo, autor, editora, ano_publicacao, isbn, quantidade) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SQL_LISTAR =
            "SELECT " + COLUNAS + " FROM livro ORDER BY titulo";
    private static final String SQL_BUSCAR_POR_ID =
            "SELECT " + COLUNAS + " FROM livro WHERE id = ?";
    private static final String SQL_PESQUISAR =
            "SELECT " + COLUNAS + " FROM livro WHERE titulo LIKE ? OR autor LIKE ? ORDER BY titulo";
    private static final String SQL_ATUALIZAR =
            "UPDATE livro SET titulo = ?, autor = ?, editora = ?, ano_publicacao = ?, isbn = ?, quantidade = ? WHERE id = ?";
    private static final String SQL_EXCLUIR =
            "DELETE FROM livro WHERE id = ?";

    private final DatabaseConnection database = DatabaseConnection.getInstance();

    /** Insere o livro e preenche o id gerado pelo banco. */
    public void inserir(Livro livro) {
        try (Connection conexao = database.getConnection();
             PreparedStatement stmt = conexao.prepareStatement(SQL_INSERIR, Statement.RETURN_GENERATED_KEYS)) {

            preencherCampos(stmt, livro);
            stmt.executeUpdate();

            try (ResultSet chaves = stmt.getGeneratedKeys()) {
                if (chaves.next()) livro.setId(chaves.getInt(1));
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DAOException("Já existe um livro com o ISBN " + livro.getIsbn(), e);
        } catch (SQLException e) {
            throw new DAOException("Erro ao cadastrar livro", e);
        }
    }

    public List<Livro> listarTodos() {
        try (Connection conexao = database.getConnection();
             PreparedStatement stmt = conexao.prepareStatement(SQL_LISTAR)) {

            return executarConsulta(stmt);
        } catch (SQLException e) {
            throw new DAOException("Erro ao listar livros", e);
        }
    }

    public Optional<Livro> buscarPorId(int id) {
        try (Connection conexao = database.getConnection();
             PreparedStatement stmt = conexao.prepareStatement(SQL_BUSCAR_POR_ID)) {

            stmt.setInt(1, id);
            return executarConsulta(stmt).stream().findFirst();
        } catch (SQLException e) {
            throw new DAOException("Erro ao consultar livro", e);
        }
    }

    /** Busca parcial, sem diferenciar maiúsculas, no título ou no autor. */
    public List<Livro> pesquisarPorTituloOuAutor(String termo) {
        try (Connection conexao = database.getConnection();
             PreparedStatement stmt = conexao.prepareStatement(SQL_PESQUISAR)) {

            String padrao = "%" + termo + "%";
            stmt.setString(1, padrao);
            stmt.setString(2, padrao);
            return executarConsulta(stmt);
        } catch (SQLException e) {
            throw new DAOException("Erro ao pesquisar livros", e);
        }
    }

    /** @return true se algum registro foi atualizado */
    public boolean atualizar(Livro livro) {
        try (Connection conexao = database.getConnection();
             PreparedStatement stmt = conexao.prepareStatement(SQL_ATUALIZAR)) {

            preencherCampos(stmt, livro);
            stmt.setInt(7, livro.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DAOException("Já existe outro livro com o ISBN " + livro.getIsbn(), e);
        } catch (SQLException e) {
            throw new DAOException("Erro ao atualizar livro", e);
        }
    }

    /** @return true se algum registro foi excluído */
    public boolean excluir(int id) {
        try (Connection conexao = database.getConnection();
             PreparedStatement stmt = conexao.prepareStatement(SQL_EXCLUIR)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DAOException("Erro ao excluir livro", e);
        }
    }

    // Mesma ordem de parâmetros usada no INSERT e no UPDATE
    private void preencherCampos(PreparedStatement stmt, Livro livro) throws SQLException {
        stmt.setString(1, livro.getTitulo());
        stmt.setString(2, livro.getAutor());
        stmt.setString(3, livro.getEditora());
        stmt.setInt(4, livro.getAnoPublicacao());
        stmt.setString(5, livro.getIsbn());
        stmt.setInt(6, livro.getQuantidade());
    }

    private List<Livro> executarConsulta(PreparedStatement stmt) throws SQLException {
        List<Livro> livros = new ArrayList<>();
        try (ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                livros.add(mapear(rs));
            }
        }
        return livros;
    }

    private Livro mapear(ResultSet rs) throws SQLException {
        return new Livro(
                rs.getInt("id"),
                rs.getString("titulo"),
                rs.getString("autor"),
                rs.getString("editora"),
                rs.getInt("ano_publicacao"),
                rs.getString("isbn"),
                rs.getInt("quantidade"));
    }
}
