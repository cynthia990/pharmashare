package be.profacile.pharmashare.domain.service;

import be.profacile.pharmashare.domain.model.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import be.profacile.pharmashare.domain.security.*;
import be.profacile.pharmashare.domain.repository.*;
import be.profacile.pharmashare.domain.exception.*;
import be.profacile.pharmashare.domain.service.impl.*;
import static be.profacile.pharmashare.domain.support.ExerciceFixtures.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;

/** Contrat exécutable : lancer avec -Pexercices-services. Rouge tant que les TODO manquent. */
@Tag("exercice-services")
class MedicamentServiceExerciceTest {
    private final MedicamentRepository medicaments = mock(MedicamentRepository.class);
    private final MedicamentService service = new MedicamentServiceImpl(medicaments);

    @Test
    void conserveLeZeroInitialDuCnk() {
        var m=new Medicament();
        m.setCodeCnk("0012345");
        when(medicaments.findByCodeCnk("0012345")).thenReturn(Optional.of(m));
        assertEquals(List.of(m),service.rechercher("0012345"));
    }

    @Test
    void uneRechercheSansResultatRetourneUneListeVide() {
        when(medicaments.findByCodeCnk("0012345")).thenReturn(Optional.empty());
        assertTrue(service.rechercher("0012345").isEmpty());
    }

    @Test
    void refuseUnCnkInvalideSansEcriture() {
        assertThrows(IllegalArgumentException.class,()->service.rechercher("ABC"));
        sansEcriture(medicaments);
    }

    @Test
    void seulAdminCreeUnMedicament() {
        var m=medicament();
        assertThrows(AccesInterditException.class,()->service.creer(m,officine(10)));
        sansEcriture(medicaments);
    }

    @Test
    void refuseUnDoublonCnk() {
        when(medicaments.findByCodeCnk("0012345")).thenReturn(Optional.of(medicament()));
        assertThrows(ConflitMetierException.class,()->service.creer(medicament(),adminCompte()));
        sansEcriture(medicaments);
    }

    @Test
    void adminCreeUneReferenceSansDonneesDeLot() {
        echo(medicaments);
        var r=service.creer(medicament(),adminCompte());
        assertEquals("0012345",r.getCodeCnk());
        assertEquals("Médicament fictif",r.getNom());
        avecEcriture(medicaments);
    }

    @Test
    void medicamentAbsentSignaleIntrouvable() {
        assertThrows(RessourceIntrouvableException.class,()->service.consulter(999L));
    }
}
