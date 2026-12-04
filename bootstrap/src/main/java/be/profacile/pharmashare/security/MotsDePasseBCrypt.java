package be.profacile.pharmashare.security;

import be.profacile.pharmashare.domain.security.MotsDePasse;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import java.util.UUID;

@Component
public class MotsDePasseBCrypt implements MotsDePasse {
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);
    private final String hashFactice = encoder.encode(UUID.randomUUID().toString());
    @Override public String encoder(String brut) { return encoder.encode(brut); }
    @Override public boolean correspond(String brut, String hash) { return encoder.matches(brut, hash); }
    @Override public boolean correspondAuHashFactice(String brut) { return encoder.matches(brut, hashFactice); }
}
