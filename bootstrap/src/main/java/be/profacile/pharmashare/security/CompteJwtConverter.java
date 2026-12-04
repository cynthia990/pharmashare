package be.profacile.pharmashare.security;

import be.profacile.pharmashare.domain.security.AuthentificationService;
import be.profacile.pharmashare.domain.exception.AuthentificationRefuseeException;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.*;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import java.util.*;

/** Recharge le compte : une désactivation ou un changement de droits prend effet immédiatement. */
@Component
public class CompteJwtConverter implements Converter<Jwt, AbstractAuthenticationToken> {
    private final AuthentificationService service;
    public CompteJwtConverter(AuthentificationService service) { this.service = service; }
    @Override public AbstractAuthenticationToken convert(Jwt jwt) {
        try {
            var compte = service.identifier(UUID.fromString(jwt.getSubject()));
            return UsernamePasswordAuthenticationToken.authenticated(compte, null,
                List.of(new SimpleGrantedAuthority("ROLE_" + compte.role().name())));
        } catch (IllegalArgumentException | AuthentificationRefuseeException e) {
            throw new OAuth2AuthenticationException(new OAuth2Error("invalid_token"));
        }
    }
}
