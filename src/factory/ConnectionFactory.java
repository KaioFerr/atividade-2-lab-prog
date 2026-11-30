package factory;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.HashMap;
import java.util.Map;

/**
 * Padrão Factory: único lugar do projeto que sabe como criar a infraestrutura
 * de acesso ao banco. Na versão JPA, ela cria a EntityManagerFactory da
 * unidade de persistência "bibliotecaPU" (definida em META-INF/persistence.xml).
 *
 * URL, usuário e senha vêm do persistence.xml e podem ser sobrescritos pelas
 * variáveis de ambiente DB_URL, DB_USER e DB_PASSWORD.
 */
public final class ConnectionFactory {

    private static final String UNIDADE_PERSISTENCIA = "bibliotecaPU";

    private ConnectionFactory() {
    }

    public static EntityManagerFactory criarEntityManagerFactory() {
        return Persistence.createEntityManagerFactory(UNIDADE_PERSISTENCIA, lerSobrescritas());
    }

    private static Map<String, String> lerSobrescritas() {
        Map<String, String> propriedades = new HashMap<>();
        sobrescreverSeDefinida(propriedades, "jakarta.persistence.jdbc.url", "DB_URL");
        sobrescreverSeDefinida(propriedades, "jakarta.persistence.jdbc.user", "DB_USER");
        sobrescreverSeDefinida(propriedades, "jakarta.persistence.jdbc.password", "DB_PASSWORD");
        return propriedades;
    }

    private static void sobrescreverSeDefinida(Map<String, String> propriedades, String propriedade, String variavel) {
        String valor = System.getenv(variavel);
        if (valor != null && !valor.isBlank()) {
            propriedades.put(propriedade, valor);
        }
    }
}
