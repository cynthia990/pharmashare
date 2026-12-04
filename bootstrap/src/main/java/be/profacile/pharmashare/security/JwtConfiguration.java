package be.profacile.pharmashare.security;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.*;

@Configuration
public class JwtConfiguration {
    @Bean public SecretKey jwtKey(@Value("${pharmashare.jwt.secret-base64}") String base64) {
        byte[] bytes;
        try { bytes = Base64.getDecoder().decode(base64); }
        catch (IllegalArgumentException e) { throw new IllegalArgumentException("JWT_SECRET_BASE64 doit être du Base64 valide"); }
        if (bytes.length < 32) throw new IllegalArgumentException("La clé JWT doit contenir au moins 32 octets aléatoires");
        return new SecretKeySpec(bytes, "HmacSHA256");
    }
    @Bean JwtEncoder jwtEncoder(SecretKey jwtKey) { return new NimbusJwtEncoder(new ImmutableSecret<>(jwtKey)); }
    @Bean JwtDecoder jwtDecoder(SecretKey jwtKey, @Value("${pharmashare.jwt.issuer}") String issuer,
            @Value("${pharmashare.jwt.audience}") String audience) {
        var decoder = NimbusJwtDecoder.withSecretKey(jwtKey).macAlgorithm(MacAlgorithm.HS256).build();
        OAuth2TokenValidator<Jwt> destinataire = jwt -> jwt.getAudience() != null && jwt.getAudience().contains(audience)
            ? OAuth2TokenValidatorResult.success()
            : OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token", "Audience invalide", null));
        OAuth2TokenValidator<Jwt> claimsObligatoires = jwt -> jwt.getExpiresAt() != null && jwt.getSubject() != null
            ? OAuth2TokenValidatorResult.success()
            : OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token", "Claims manquants", null));
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(JwtValidators.createDefaultWithIssuer(issuer), destinataire, claimsObligatoires));
        return decoder;
    }
}
