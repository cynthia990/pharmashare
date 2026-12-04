package be.profacile.pharmashare.local;

import be.profacile.pharmashare.domain.model.*;
import be.profacile.pharmashare.domain.repository.*;
import be.profacile.pharmashare.domain.security.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("local")
public class DonneesLocales implements CommandLineRunner {
    private final CompteRepository comptes;
    private final PharmacieRepository pharmacies;
    private final MotsDePasse motsDePasse;
    private final String admin, pharmacie1, pharmacie2;
    public DonneesLocales(CompteRepository comptes, PharmacieRepository pharmacies, MotsDePasse motsDePasse,
            @Value("${LOCAL_ADMIN_PASSWORD}") String admin, @Value("${LOCAL_PHARMACIE1_PASSWORD}") String pharmacie1,
            @Value("${LOCAL_PHARMACIE2_PASSWORD}") String pharmacie2) {
        this.comptes=comptes; this.pharmacies=pharmacies; this.motsDePasse=motsDePasse;
        this.admin=admin; this.pharmacie1=pharmacie1; this.pharmacie2=pharmacie2;
    }
    @Override @Transactional public void run(String... args) {
        creer("admin@example.invalid", admin, null);
        creer("pharmacie1@example.invalid", pharmacie1, "Pharmacie fictive A");
        creer("pharmacie2@example.invalid", pharmacie2, "Pharmacie fictive B");
    }
    private void creer(String email, String password, String nomPharmacie) {
        if (comptes.existsByEmail(email)) return; // Ne jamais réinitialiser un compte au redémarrage.
        if (password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length < 16 || password.length() > 72) {
            throw new IllegalArgumentException("Le mot de passe local doit contenir entre 16 et 72 caractères ASCII");
        }
        Pharmacie pharmacie = null;
        if (nomPharmacie != null) {
            pharmacie = new Pharmacie(); pharmacie.setNom(nomPharmacie); pharmacie.setAdresse("Adresse fictive de démonstration");
            pharmacie = pharmacies.saveAndFlush(pharmacie);
        }
        comptes.save(new Compte(email, motsDePasse.encoder(password), pharmacie == null ? RoleCompte.ADMIN : RoleCompte.PHARMACIE, pharmacie));
    }
}
