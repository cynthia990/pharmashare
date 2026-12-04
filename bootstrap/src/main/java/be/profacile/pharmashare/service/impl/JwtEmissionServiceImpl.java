package be.profacile.pharmashare.service.impl;

import be.profacile.pharmashare.security.JwtEmissionService;

import be.profacile.pharmashare.domain.security.CompteConnecte;
import be.profacile.pharmashare.rest.auth.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import java.time.*;
import java.util.*;

@Service
public class JwtEmissionServiceImpl implements JwtEmissionService {
    private final JwtEncoder encoder;
    private final String issuer, audience;
    public JwtEmissionServiceImpl(JwtEncoder encoder, @Value("${pharmashare.jwt.issuer}") String issuer,
            @Value("${pharmashare.jwt.audience}") String audience) {
        this.encoder = encoder; this.issuer = issuer; this.audience = audience;
    }
    @Override public JetonResponse emettre(CompteConnecte compte) {
        Instant maintenant = Instant.now();
        var claims = JwtClaimsSet.builder().issuer(issuer).audience(List.of(audience)).subject(compte.id().toString())
            .issuedAt(maintenant).expiresAt(maintenant.plusSeconds(900)).id(UUID.randomUUID().toString()).build();
        String value = encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
        return new JetonResponse(value, "Bearer", 900);
    }
}
