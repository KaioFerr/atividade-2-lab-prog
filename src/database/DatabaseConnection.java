package database;

import factory.ConnectionFactory;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

/**
 * Padrão Singleton: existe uma única instância do gerenciador de persistência
 * durante toda a execução da aplicação.
 *
 * Com JPA o Singleton fica ainda mais justificado: a EntityManagerFactory é
 * cara de criar (lê o mapeamento, valida o esquema e abre o pool de conexões)
 * e deve existir uma só por aplicação. Já o EntityManager é leve e é criado
 * um novo a cada operação dos DAOs.
 */
public final class DatabaseConnection {

    private static DatabaseConnection instancia;

    private final EntityManagerFactory entityManagerFactory;

    // Construtor privado: ninguém de fora consegue criar outra instância
    private DatabaseConnection() {
        this.entityManagerFactory = ConnectionFactory.criarEntityManagerFactory();
    }

    /**
     * @throws RuntimeException se não for possível conectar ao banco
     *                          ou se o mapeamento não bater com as tabelas
     */
    public static synchronized DatabaseConnection getInstance() {
        if (instancia == null) {
            instancia = new DatabaseConnection();
        }
        return instancia;
    }

    /** Cada chamada devolve um EntityManager novo; quem usa deve fechá-lo. */
    public EntityManager getEntityManager() {
        return entityManagerFactory.createEntityManager();
    }

    /** Usado na inicialização para avisar cedo se o banco estiver fora do ar. */
    public static boolean testarConexao() {
        try {
            getInstance();
            return true;
        } catch (RuntimeException e) {
            // Banco fora do ar chega como ServiceException do Hibernate, não como
            // PersistenceException; por isso captura RuntimeException
            return false;
        }
    }

    /** Libera o pool de conexões ao encerrar a aplicação. */
    public static synchronized void fechar() {
        if (instancia != null && instancia.entityManagerFactory.isOpen()) {
            instancia.entityManagerFactory.close();
        }
    }
}
