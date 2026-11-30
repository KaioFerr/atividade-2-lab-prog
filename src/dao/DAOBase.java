package dao;

import database.DatabaseConnection;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.PersistenceException;
import org.hibernate.exception.ConstraintViolationException;

import java.util.function.Function;

/**
 * Concentra o ciclo de vida do EntityManager e das transações, para que os
 * DAOs não repitam abrir, confirmar, desfazer e fechar em todo método.
 */
abstract class DAOBase {

    private final DatabaseConnection database = DatabaseConnection.getInstance();

    /** Para consultas: abre um EntityManager, executa e fecha. */
    protected <T> T consultar(Function<EntityManager, T> operacao) {
        try (EntityManager em = database.getEntityManager()) {
            return operacao.apply(em);
        }
    }

    /** Para escritas: executa dentro de uma transação, com rollback em caso de erro. */
    protected <T> T executarEmTransacao(Function<EntityManager, T> operacao) {
        try (EntityManager em = database.getEntityManager()) {
            EntityTransaction transacao = em.getTransaction();
            try {
                transacao.begin();
                T resultado = operacao.apply(em);
                transacao.commit();
                return resultado;
            } catch (RuntimeException e) {
                if (transacao.isActive()) transacao.rollback();
                throw e;
            }
        }
    }

    /** Indica se o erro foi violação de restrição do banco (ex.: UNIQUE). */
    protected boolean violouRestricao(PersistenceException e) {
        for (Throwable causa = e; causa != null; causa = causa.getCause()) {
            if (causa instanceof ConstraintViolationException) return true;
        }
        return false;
    }
}
