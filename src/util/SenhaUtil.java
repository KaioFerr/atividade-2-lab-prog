package util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Gera e confere hashes de senha com PBKDF2 (HMAC-SHA256), que já vem no JDK.
 *
 * Formato salvo no banco: pbkdf2$iteracoes$saltBase64$hashBase64
 * O salt aleatório faz com que duas senhas iguais gerem hashes diferentes.
 */
public final class SenhaUtil {

    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";
    private static final String PREFIXO = "pbkdf2";
    private static final int ITERACOES = 210_000;
    private static final int TAMANHO_SALT_BYTES = 16;
    private static final int TAMANHO_HASH_BITS = 256;

    private static final SecureRandom RANDOM = new SecureRandom();

    private SenhaUtil() {
    }

    public static String gerarHash(String senha) {
        byte[] salt = new byte[TAMANHO_SALT_BYTES];
        RANDOM.nextBytes(salt);
        byte[] hash = calcularHash(senha.toCharArray(), salt, ITERACOES);

        Base64.Encoder base64 = Base64.getEncoder();
        return PREFIXO + "$" + ITERACOES + "$" + base64.encodeToString(salt) + "$" + base64.encodeToString(hash);
    }

    public static boolean verificar(String senha, String hashSalvo) {
        if (senha == null || hashSalvo == null) return false;

        String[] partes = hashSalvo.split("\\$");
        if (partes.length != 4 || !PREFIXO.equals(partes[0])) return false;

        try {
            int iteracoes = Integer.parseInt(partes[1]);
            Base64.Decoder base64 = Base64.getDecoder();
            byte[] salt = base64.decode(partes[2]);
            byte[] hashEsperado = base64.decode(partes[3]);
            byte[] hashCalculado = calcularHash(senha.toCharArray(), salt, iteracoes);

            // Comparação em tempo constante, para não vazar informação pelo tempo de resposta
            return MessageDigest.isEqual(hashEsperado, hashCalculado);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] calcularHash(char[] senha, byte[] salt, int iteracoes) {
        PBEKeySpec spec = new PBEKeySpec(senha, salt, iteracoes, TAMANHO_HASH_BITS);
        try {
            return SecretKeyFactory.getInstance(ALGORITMO).generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Algoritmo de hash indisponível", e);
        } finally {
            spec.clearPassword();
        }
    }

    /**
     * Utilitário para gerar o hash de uma senha nova e inseri-la no banco via SQL.
     * Uso: java -cp target/classes util.SenhaUtil minhaSenha
     */
    public static void main(String[] args) {
        if (args.length != 1) {
            System.out.println("Uso: java util.SenhaUtil <senha>");
            return;
        }
        System.out.println(gerarHash(args[0]));
    }
}
