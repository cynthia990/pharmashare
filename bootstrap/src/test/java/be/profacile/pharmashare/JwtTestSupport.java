package be.profacile.pharmashare;

import java.security.SecureRandom;
import java.util.Base64;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** Clé éphémère créée en mémoire : aucun secret de test versionné. */
abstract class JwtTestSupport {
    static final String SECRET = secret();
    static String secret() {
        byte[] bytes = new byte[32]; new SecureRandom().nextBytes(bytes);
        return Base64.getEncoder().encodeToString(bytes);
    }
    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("pharmashare.jwt.secret-base64", () -> SECRET);
    }
}
