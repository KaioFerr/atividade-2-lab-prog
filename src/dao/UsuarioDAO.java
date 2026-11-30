package dao;

import jakarta.persistence.PersistenceException;
import model.Usuario;
import util.SenhaUtil;

import java.util.Optional;

/**
 * Acesso aos usuários via JPA. Responsável pela autenticação.
 */
public class UsuarioDAO extends DAOBase {

    private static final String JPQL_BUSCAR_POR_EMAIL =
            "SELECT u FROM Usuario u WHERE u.email = :email";

    /**
     * Retorna o usuário quando o e-mail existe e a senha confere com o hash salvo.
     */
    public Optional<Usuario> autenticar(String email, String senha) {
        return buscarPorEmail(email)
                .filter(usuario -> SenhaUtil.verificar(senha, usuario.getSenha()));
    }

    public Optional<Usuario> buscarPorEmail(String email) {
        try {
            return consultar(em -> em.createQuery(JPQL_BUSCAR_POR_EMAIL, Usuario.class)
                    .setParameter("email", email)
                    .getResultStream()
                    .findFirst());
        } catch (PersistenceException e) {
            throw new DAOException("Erro ao consultar usuário no banco de dados", e);
        }
    }
}
