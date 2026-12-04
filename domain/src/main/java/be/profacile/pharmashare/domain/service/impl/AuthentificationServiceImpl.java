package be.profacile.pharmashare.domain.service.impl;

import be.profacile.pharmashare.domain.model.Compte;
import be.profacile.pharmashare.domain.security.*;

import be.profacile.pharmashare.domain.repository.CompteRepository;
import be.profacile.pharmashare.domain.exception.AuthentificationRefuseeException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
@Transactional(readOnly = true)
public class AuthentificationServiceImpl implements AuthentificationService {
    private final CompteRepository comptes;
    private final MotsDePasse motsDePasse;
    public AuthentificationServiceImpl(CompteRepository comptes, MotsDePasse motsDePasse) {
        this.comptes = comptes; this.motsDePasse = motsDePasse;
    }
    @Override
    public CompteConnecte connecter(String email, String motDePasse) {
        if (motDePasse == null || motDePasse.isEmpty() || motDePasse.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Mot de passe invalide (maximum 72 octets UTF-8)");
        }
        var compte = comptes.findByEmail(email.strip().toLowerCase(Locale.ROOT));
        // Même travail de hachage pour un email absent : pas de révélation du compte dans le message.
        boolean correct = compte.isPresent() ? motsDePasse.correspond(motDePasse, compte.get().getMotDePasseHash())
            : motsDePasse.correspondAuHashFactice(motDePasse);
        if (!correct || compte.isEmpty() || !compte.get().isActif()) {
            throw new AuthentificationRefuseeException("Identifiants invalides");
        }
        return compte.get().identite();
    }
    @Override
    public CompteConnecte identifier(UUID id) {
        return comptes.findById(id).filter(c -> c.isActif()).map(c -> c.identite())
            .orElseThrow(() -> new AuthentificationRefuseeException("Compte indisponible"));
    }
}
