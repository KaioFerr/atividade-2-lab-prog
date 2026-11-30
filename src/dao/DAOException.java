package dao;

/**
 * Erro de acesso a dados. Evita que SQLException se espalhe para
 * controllers e telas.
 */
public class DAOException extends RuntimeException {

    public DAOException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
