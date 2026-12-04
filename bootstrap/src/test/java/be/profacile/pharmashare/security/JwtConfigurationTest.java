package be.profacile.pharmashare.security;

import java.util.Base64;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class JwtConfigurationTest {
    @Test void uneCleAbsenteMalEncodeeOuTropCourteEstRefusee() {
        var configuration = new JwtConfiguration();
        assertThrows(IllegalArgumentException.class, () -> configuration.jwtKey(""));
        assertThrows(IllegalArgumentException.class, () -> configuration.jwtKey("pas du base64 !"));
        assertThrows(IllegalArgumentException.class, () -> configuration.jwtKey(Base64.getEncoder().encodeToString(new byte[16])));
    }
}
