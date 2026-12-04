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
class PharmacieServiceExerciceTest {
    private final PharmacieRepository pharmacies = mock(PharmacieRepository.class);
    private final AutorisationPharmacie autorisation = new AutorisationPharmacieImpl();
    private final PharmacieService service = new PharmacieServiceImpl(pharmacies, autorisation);

    @Test
    void rechercheSansCorrespondanceVide() {
        when(pharmacies.findByNomContainingIgnoreCase("inexistant")).thenReturn(List.of());
        assertTrue(service.rechercher("inexistant").isEmpty());
    }

    @Test
    void officineNeModifiePasUneAutre() {
        assertThrows(AccesInterditException.class,()->service.modifier(20L,new Pharmacie(),officine(10)));
        sansEcriture(pharmacies);
    }

    @Test
    void patchConserveAdresseEtDatePublication() {
        var p=pharmacie();
        p.setDateDernierePublication(LocalDateTime.of(2026,1,1,10,0));
        when(pharmacies.findById(10L)).thenReturn(Optional.of(p));
        echo(pharmacies);
        var d=new Pharmacie();
        d.setNom("Nouveau nom");
        var r=service.modifier(10L,d,officine(10));
        assertEquals("Nouveau nom",r.getNom());
        assertEquals("Adresse fictive",r.getAdresse());
        assertEquals(LocalDateTime.of(2026,1,1,10,0),r.getDateDernierePublication());
        avecEcriture(pharmacies);
    }

    @Test
    void pharmacieAbsenteSignaleIntrouvable() {
        assertThrows(RessourceIntrouvableException.class,()->service.consulter(999L));
    }
}
