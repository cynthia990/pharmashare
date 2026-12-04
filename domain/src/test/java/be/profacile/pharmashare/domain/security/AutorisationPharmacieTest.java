package be.profacile.pharmashare.domain.security;

import be.profacile.pharmashare.domain.exception.AccesInterditException;
import be.profacile.pharmashare.domain.service.impl.AutorisationPharmacieImpl;
import org.junit.jupiter.api.Test;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class AutorisationPharmacieTest {
    final AutorisationPharmacie service = new AutorisationPharmacieImpl();
    CompteConnecte compte(RoleCompte role, Long pharmacie) { return new CompteConnecte(UUID.randomUUID(), "fictif@example.invalid", role, pharmacie); }
    @Test void unePharmacieAccedeUniquementASesDonnees() {
        var pharmacie = compte(RoleCompte.PHARMACIE, 10L);
        assertDoesNotThrow(() -> service.verifier(pharmacie, 10L));
        assertThrows(AccesInterditException.class, () -> service.verifier(pharmacie, 20L));
    }
    @Test void adminAccedeAuxPharmacies() { assertTrue(service.autorise(compte(RoleCompte.ADMIN, null), 20L)); }
    @Test void identiteOuPharmacieAbsenteEstRefusee() {
        assertFalse(service.autorise(null, 10L));
        assertFalse(service.autorise(compte(RoleCompte.ADMIN, null), null));
        assertFalse(service.autorise(compte(RoleCompte.PHARMACIE, null), 10L));
    }
}
