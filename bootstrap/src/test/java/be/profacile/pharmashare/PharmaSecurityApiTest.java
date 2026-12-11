package be.profacile.pharmashare;

import be.profacile.pharmashare.domain.model.*;
import be.profacile.pharmashare.domain.repository.*;
import be.profacile.pharmashare.domain.security.*;
import be.profacile.pharmashare.security.JwtConfiguration;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.*;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(PharmaSecurityApiTest.EndpointsDeTest.class)
class PharmaSecurityApiTest extends JwtTestSupport {
    @Autowired MockMvc mvc;
    @Autowired CompteRepository comptes;
    @Autowired PharmacieRepository pharmacies;
    @Autowired MotsDePasse motsDePasse;
    @Autowired JwtEncoder encoder;
    @Autowired JwtDecoder decoder;
    static final String PASSWORD=UUID.randomUUID().toString();
    static String hash;
    Compte admin, pharma1, pharma2;
    Long pharmacieId;

    /** Contrôleurs de test uniquement : ne réalise pas les tickets métier des étudiants. */
    @RestController
    static class EndpointsDeTest {

        @PostMapping("/api/partenaires") Map<String, String> partenaireAdmin() { return Map.of("resultat", "autorise"); }
        @PatchMapping("/api/partenaires/{id}/habilitation") Map<String, String> habilitation(@PathVariable Long id) { return Map.of("resultat", "autorise"); }
        @GetMapping("/api/pharmacies/{id}") Map<String, Long> consultationPublique(@PathVariable Long id) { return Map.of("id", id); }
        @PatchMapping("/api/pharmacies/{id}")
        @PreAuthorize("@accesPharmacie.autorise(authentication, #id)")
        Map<String, Long> pharmacieProtegee(@PathVariable Long id) { return Map.of("id", id); }
        @GetMapping("/api/pharmacies/{id}/lots")
        @PreAuthorize("@accesPharmacie.autorise(authentication, #id)")
        Map<String, Long> lotsPrives(@PathVariable Long id) { return Map.of("id", id); }
    }
    @BeforeEach void donnees() {
        comptes.deleteAll(); pharmacies.deleteAll();
        if (hash == null) hash=motsDePasse.encoder(PASSWORD);
        admin=comptes.saveAndFlush(new Compte("admin@example.invalid", hash, RoleCompte.ADMIN, null));
        pharma1=pharmacie("pharma1@example.invalid", "Fictive A");
        pharma2=pharmacie("pharma2@example.invalid", "Fictive B");
        pharmacieId=pharma1.identite().pharmacieId();
    }
    Compte pharmacie(String email, String nom) {
        var pharmacie=new Pharmacie(); pharmacie.setNom(nom); pharmacie.setAdresse("Adresse fictive");
        pharmacie=pharmacies.saveAndFlush(pharmacie);
        return comptes.saveAndFlush(new Compte(email, hash, RoleCompte.PHARMACIE, pharmacie));
    }
    String token(Compte compte) { return token(compte.getId().toString(), "pharmashare", "pharmashare-api", Instant.now().plusSeconds(300)); }
    String token(String subject, String issuer, String audience, Instant expiration) {
        var claims=JwtClaimsSet.builder().subject(subject).issuer(issuer).audience(List.of(audience))
            .issuedAt(expiration.minusSeconds(300)).expiresAt(expiration).build();
        return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
    }
    String login(Compte compte) throws Exception {
        String body=mvc.perform(post("/api/auth/login").contentType("application/json")
            .content("{\"email\":\""+compte.getEmail()+"\",\"motDePasse\":\""+PASSWORD+"\"}"))
            .andExpect(status().isOk()).andExpect(header().string("Cache-Control", "no-store"))
            .andExpect(jsonPath("$.tokenType").value("Bearer")).andExpect(jsonPath("$.expiresIn").value(900))
            .andReturn().getResponse().getContentAsString();
        return new tools.jackson.databind.ObjectMapper().readTree(body).get("accessToken").asString();
    }
    @Test void connexionReellePuisProfilAvecLeJetonEmis() throws Exception {
        String jwt=login(pharma1);
        assertEquals(pharma1.getId().toString(), decoder.decode(jwt).getSubject());
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer "+jwt))
            .andExpect(status().isOk()).andExpect(jsonPath("$.role").value("PHARMACIE"))
            .andExpect(jsonPath("$.pharmacieId").value(pharmacieId.intValue()))
            .andExpect(jsonPath("$.motDePasseHash").doesNotExist()).andExpect(jsonPath("$.motDePasse").doesNotExist());
    }
    @Test void motsDePasseSontHachesEtNonReversibles() {
        assertNotEquals(PASSWORD, admin.getMotDePasseHash());
        assertTrue(admin.getMotDePasseHash().startsWith("$2"));
        assertTrue(motsDePasse.correspond(PASSWORD, admin.getMotDePasseHash()));
    }
    @Test void mauvaisMotDePasseEtCompteAbsentOntLaMemeErreur() throws Exception {
        for (String email : new String[]{"admin@example.invalid", "absent@example.invalid"}) {
            mvc.perform(post("/api/auth/login").contentType("application/json")
                .content("{\"email\":\""+email+"\",\"motDePasse\":\"incorrect\"}"))
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.detail").value("Identifiants invalides"));
        }
    }
    @Test void donneesInvalidesEtEscaladeParJsonSontRefusees() throws Exception {
        for (String body : new String[]{"{}", "{\"email\":\"pas-un-email\",\"motDePasse\":\"x\"}",
            "{\"email\":\"admin@example.invalid\",\"motDePasse\":\"x\",\"role\":\"ADMIN\"}", "{\"email\":"}) {
            mvc.perform(post("/api/auth/login").contentType("application/json").content(body)).andExpect(status().isBadRequest());
        }
    }
    @Test void sansJwtOuAvecSignatureFalsifieeRetourne401() throws Exception {
        mvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer faux")).andExpect(status().isUnauthorized());
        var key=new JwtConfiguration().jwtKey(secret());
        // Une autre clé, même taille et même algorithme, ne permet pas de signer pour cette API.
        var autreEncoder=new NimbusJwtEncoder(new com.nimbusds.jose.jwk.source.ImmutableSecret<>(key));
        var claims=JwtClaimsSet.builder().subject(admin.getId().toString()).issuer("pharmashare").audience(List.of("pharmashare-api"))
            .expiresAt(Instant.now().plusSeconds(300)).build();
        String faux=autreEncoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer "+faux)).andExpect(status().isUnauthorized());
    }
    @Test void expirationEmetteurAudienceEtSujetSontVerifies() throws Exception {
        for (String jwt : new String[]{token(admin.getId().toString(), "autre", "pharmashare-api", Instant.now().plusSeconds(300)),
            token(admin.getId().toString(), "pharmashare", "autre-api", Instant.now().plusSeconds(300)),
            token(admin.getId().toString(), "pharmashare", "pharmashare-api", Instant.now().minusSeconds(120)),
            token("pas-un-uuid", "pharmashare", "pharmashare-api", Instant.now().plusSeconds(300)),
            token(UUID.randomUUID().toString(), "pharmashare", "pharmashare-api", Instant.now().plusSeconds(300))}) {
            mvc.perform(get("/api/auth/me").header("Authorization", "Bearer "+jwt)).andExpect(status().isUnauthorized());
        }
    }
    @Test void desactivationInvalideAussiUnJetonDejaEmis() throws Exception {
        String jwt=token(pharma1); pharma1.desactiver(); comptes.saveAndFlush(pharma1);
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer "+jwt)).andExpect(status().isUnauthorized());
    }
    @Test void claimsObligatoiresAbsentsSontRefuses() throws Exception {
        for (JwtClaimsSet claims : List.of(
            JwtClaimsSet.builder().subject(admin.getId().toString()).issuer("pharmashare").issuedAt(Instant.now()).audience(List.of("pharmashare-api")).build(),
            JwtClaimsSet.builder().subject(admin.getId().toString()).issuer("pharmashare").expiresAt(Instant.now().plusSeconds(300)).build(),
            JwtClaimsSet.builder().issuer("pharmashare").audience(List.of("pharmashare-api")).expiresAt(Instant.now().plusSeconds(300)).build())) {
            String jwt=encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
            mvc.perform(get("/api/auth/me").header("Authorization", "Bearer "+jwt)).andExpect(status().isUnauthorized());
        }
    }
    @Test void creationEtHabilitationSontReserveesAdmin() throws Exception {
        for (String endpoint : new String[]{"/api/medicaments", "/api/partenaires"}) {
            // 201 : vrai endpoint médicaments ; 200 : faux endpoint partenaires tant que son ticket n'est pas intégré.
            int statutCreation = endpoint.equals("/api/medicaments") ? 201 : 200;
            mvc.perform(post(endpoint)).andExpect(status().isUnauthorized());
            mvc.perform(post(endpoint).header("Authorization", "Bearer "+token(pharma1))).andExpect(status().isForbidden());
            mvc.perform(post(endpoint).header("Authorization", "Bearer "+token(admin))
                            .contentType("application/json")
                            .content("{\"codeCnk\":\"1234567\",\"nom\":\"Medicament fictif\",\"principeActif\":\"Substance fictive\"}"))
                    .andExpect(status().is(statutCreation));
        }
        mvc.perform(patch("/api/partenaires/1/habilitation").header("Authorization", "Bearer "+token(pharma1))).andExpect(status().isForbidden());
        mvc.perform(patch("/api/partenaires/1/habilitation").header("Authorization", "Bearer "+token(admin))).andExpect(status().isOk());
    }
    @Test void controleDeProprieteRefuseUneAutrePharmacie() throws Exception {
        mvc.perform(patch("/api/pharmacies/{id}", pharmacieId).header("Authorization", "Bearer "+token(pharma1))).andExpect(status().isOk());
        mvc.perform(patch("/api/pharmacies/{id}", pharmacieId).header("Authorization", "Bearer "+token(pharma2))).andExpect(status().isForbidden());
        mvc.perform(patch("/api/pharmacies/{id}", pharmacieId).header("Authorization", "Bearer "+token(admin))).andExpect(status().isOk());
    }
    @Test void recherchePubliqueNeRendPasLesLotsPublics() throws Exception {
        mvc.perform(get("/api/health")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("UP"));
        mvc.perform(get("/api/pharmacies/{id}", pharmacieId)).andExpect(status().isOk());
        mvc.perform(get("/api/pharmacies/{id}/lots", pharmacieId)).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/pharmacies/{id}/lots", pharmacieId).header("Authorization", "Bearer "+token(pharma2))).andExpect(status().isForbidden());
    }
}
