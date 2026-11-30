package dao;

import jakarta.persistence.PersistenceException;
import model.Livro;

import java.util.List;
import java.util.Optional;

/**
 * Acesso aos livros via JPA: cadastro, consulta, listagem, atualização e exclusão.
 * As consultas usam JPQL, que trabalha com a entidade Livro e seus atributos,
 * e não com a tabela e as colunas.
 */
public class LivroDAO extends DAOBase {

    private static final String JPQL_LISTAR =
            "SELECT l FROM Livro l ORDER BY l.titulo";
    private static final String JPQL_PESQUISAR =
            "SELECT l FROM Livro l WHERE LOWER(l.titulo) LIKE :termo OR LOWER(l.autor) LIKE :termo ORDER BY l.titulo";

    /** Persiste o livro; o id gerado pelo banco é preenchido no próprio objeto. */
    public void inserir(Livro livro) {
        try {
            executarEmTransacao(em -> {
                em.persist(livro);
                return null;
            });
        } catch (PersistenceException e) {
            throw traduzir(e, "Erro ao cadastrar livro", "Já existe um livro com o ISBN " + livro.getIsbn());
        }
    }

    public List<Livro> listarTodos() {
        try {
            return consultar(em -> em.createQuery(JPQL_LISTAR, Livro.class).getResultList());
        } catch (PersistenceException e) {
            throw new DAOException("Erro ao listar livros", e);
        }
    }

    public Optional<Livro> buscarPorId(int id) {
        try {
            return consultar(em -> Optional.ofNullable(em.find(Livro.class, id)));
        } catch (PersistenceException e) {
            throw new DAOException("Erro ao consultar livro", e);
        }
    }

    /** Busca parcial, sem diferenciar maiúsculas, no título ou no autor. */
    public List<Livro> pesquisarPorTituloOuAutor(String termo) {
        try {
            return consultar(em -> em.createQuery(JPQL_PESQUISAR, Livro.class)
                    .setParameter("termo", "%" + termo.toLowerCase() + "%")
                    .getResultList());
        } catch (PersistenceException e) {
            throw new DAOException("Erro ao pesquisar livros", e);
        }
    }

    /** @return true se o livro existia e foi atualizado */
    public boolean atualizar(Livro livro) {
        try {
            return executarEmTransacao(em -> {
                if (em.find(Livro.class, livro.getId()) == null) return false;
                em.merge(livro); // copia o estado do objeto da tela para a entidade gerenciada
                return true;
            });
        } catch (PersistenceException e) {
            throw traduzir(e, "Erro ao atualizar livro", "Já existe outro livro com o ISBN " + livro.getIsbn());
        }
    }

    /** @return true se o livro existia e foi excluído */
    public boolean excluir(int id) {
        try {
            return executarEmTransacao(em -> {
                Livro livro = em.find(Livro.class, id);
                if (livro == null) return false;
                em.remove(livro);
                return true;
            });
        } catch (PersistenceException e) {
            throw new DAOException("Erro ao excluir livro", e);
        }
    }

    private DAOException traduzir(PersistenceException e, String mensagemGenerica, String mensagemIsbnDuplicado) {
        return new DAOException(violouRestricao(e) ? mensagemIsbnDuplicado : mensagemGenerica, e);
    }
}
