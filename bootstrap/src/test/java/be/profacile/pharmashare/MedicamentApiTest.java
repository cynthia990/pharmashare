package be.profacile.pharmashare;

import be.profacile.pharmashare.domain.model.*;
import be.profacile.pharmashare.domain.repository.*;
import be.profacile.pharmashare.domain.security.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.test.web.servlet.MockMvc;
import java.time.Instant;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Tests HTTP de l'endpoint /api/medicaments (PHARMA-15) : succès et refus. */
@SpringBootTest
@AutoConfigureMockMvc
class MedicamentApiTest extends JwtTestSupport {
    static final String CORPS_VALIDE =
            "{\"codeCnk\":\"0012345\",\"nom\":\"Medicament fictif\",\"principeActif\":\"Substance fictive\"}";

    @Autowired MockMvc mvc;
    @Autowired CompteRepository comptes;
    @Autowired PharmacieRepository pharmacies;
    @Autowired MedicamentRepository medicaments;
    @Autowired MotsDePasse motsDePasse;
    @Autowired JwtEncoder encoder;
    Compte admin, pharmacie;

    @BeforeEach void donnees() {
        comptes.deleteAll(); pharmacies.deleteAll(); medicaments.deleteAll();
        String hash = motsDePasse.encoder("mot-de-passe-fictif");
        admin = comptes.saveAndFlush(new Compte("admin@example.invalid", hash, RoleCompte.ADMIN, null));
        var p = new Pharmacie(); p.setNom("Fictive A"); p.setAdresse("Adresse fictive");
        p = pharmacies.saveAndFlush(p);
        pharmacie = comptes.saveAndFlush(new Compte("pharma@example.invalid", hash, RoleCompte.PHARMACIE, p));
    }

    @AfterEach void nettoyage() { medicaments.deleteAll(); }

    String token(Compte compte) {
        Instant expiration = Instant.now().plusSeconds(300);
        var claims = JwtClaimsSet.builder().subject(compte.getId().toString()).issuer("pharmashare")
                .audience(List.of("pharmashare-api")).issuedAt(expiration.minusSeconds(300)).expiresAt(expiration).build();
        return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
    }

    Medicament enregistrer(String cnk) {
        var m = new Medicament();
        m.setCodeCnk(cnk); m.setNom("Medicament fictif"); m.setPrincipeActif("Substance fictive");
        return medicaments.saveAndFlush(m);
    }

    @Test void adminCreeUnMedicamentEtIlEstPersiste() throws Exception {
        mvc.perform(post("/api/medicaments").header("Authorization", "Bearer " + token(admin))
                        .contentType("application/json").content(CORPS_VALIDE))
                .andExpect(status().isCreated()).andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").exists()).andExpect(jsonPath("$.codeCnk").value("0012345"))
                .andExpect(jsonPath("$.nom").value("Medicament fictif"));
        assertTrue(medicaments.findByCodeCnk("0012345").isPresent());
    }

    @Test void creationSansJetonEstRefusee() throws Exception {
        mvc.perform(post("/api/medicaments").contentType("application/json").content(CORPS_VALIDE))
                .andExpect(status().isUnauthorized());
        assertEquals(0, medicaments.count());
    }

    @Test void unComptePharmacieNePeutPasCreer() throws Exception {
        mvc.perform(post("/api/medicaments").header("Authorization", "Bearer " + token(pharmacie))
                        .contentType("application/json").content(CORPS_VALIDE))
                .andExpect(status().isForbidden());
        assertEquals(0, medicaments.count());
    }

    @Test void unDoublonDeCnkEstRefuse() throws Exception {
        enregistrer("0012345");
        mvc.perform(post("/api/medicaments").header("Authorization", "Bearer " + token(admin))
                        .contentType("application/json").content(CORPS_VALIDE))
                .andExpect(status().isConflict());
        assertEquals(1, medicaments.count());
    }

    @Test void unCnkInvalideEstRefuseSansEcriture() throws Exception {
        mvc.perform(post("/api/medicaments").header("Authorization", "Bearer " + token(admin))
                        .contentType("application/json")
                        .content("{\"codeCnk\":\"ABC\",\"nom\":\"Medicament fictif\",\"principeActif\":\"Substance fictive\"}"))
                .andExpect(status().isBadRequest());
        assertEquals(0, medicaments.count());
    }

    @Test void rechercheParCnkEstPubliqueEtConserveLeZeroInitial() throws Exception {
        enregistrer("0012345");
        mvc.perform(get("/api/medicaments").param("codeCnk", "0012345"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].codeCnk").value("0012345"));
    }

    @Test void rechercheSansResultatRetourneUneListeVide() throws Exception {
        mvc.perform(get("/api/medicaments").param("codeCnk", "7654321"))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
    }

    @Test void consultationParIdEstPubliqueEtUnIdAbsentDonne404() throws Exception {
        Medicament m = enregistrer("0012345");
        mvc.perform(get("/api/medicaments/{id}", m.getId()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.codeCnk").value("0012345"));
        mvc.perform(get("/api/medicaments/{id}", 999999L)).andExpect(status().isNotFound());
    }
}