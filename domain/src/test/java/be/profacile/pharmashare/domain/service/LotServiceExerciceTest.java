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
class LotServiceExerciceTest {
    private final LotRepository lots = mock(LotRepository.class);
    private final PharmacieRepository pharmacies = mock(PharmacieRepository.class);
    private final MedicamentRepository medicaments = mock(MedicamentRepository.class);
    private final AutorisationPharmacie autorisation = new AutorisationPharmacieImpl();
    private final LotService service = new LotServiceImpl(lots, pharmacies, medicaments, autorisation);

    @Test
    void creationFixeEtatEtVraiesReferences() {
        var p=pharmacie();
        var m=medicament();
        when(pharmacies.findById(10L)).thenReturn(Optional.of(p));
        when(medicaments.findById(20L)).thenReturn(Optional.of(m));
        echo(lots);
        var d=lot();
        d.setStatut(EtatLot.PROPOSE);
        var r=service.creer(10L,20L,d,officine(10));
        assertEquals(EtatLot.A_COMPLETER,r.getStatut());
        assertSame(p,r.getPharmacie());
        assertSame(m,r.getMedicament());
        avecEcriture(lots);
    }

    @Test
    void quantiteZeroRefuseeSansSauvegarde() {
        when(pharmacies.findById(10L)).thenReturn(Optional.of(pharmacie()));
        when(medicaments.findById(20L)).thenReturn(Optional.of(medicament()));
        var d=lot();
        d.setQuantite(0);
        assertThrows(IllegalArgumentException.class,()->service.creer(10L,20L,d,officine(10)));
        sansEcriture(lots);
    }

    @Test
    void prixReduitSuperieurAuNormalRefuse() {
        when(pharmacies.findById(10L)).thenReturn(Optional.of(pharmacie()));
        when(medicaments.findById(20L)).thenReturn(Optional.of(medicament()));
        var d=lot();
        d.setPrixReduit(new BigDecimal("999.00"));
        assertThrows(IllegalArgumentException.class,()->service.creer(10L,20L,d,officine(10)));
        sansEcriture(lots);
    }

    @Test
    void consultationControleLeVraiProprietaireDuLot() {
        var d=lot();
        d.setPharmacie(id(new Pharmacie(),20));
        when(lots.findById(1L)).thenReturn(Optional.of(d));
        assertThrows(AccesInterditException.class,()->service.consulter(1L,officine(10)));
        sansEcriture(lots);
    }

    @Test
    void listeLotsReserveeProprietaire() {
        assertThrows(AccesInterditException.class,()->service.rechercherParPharmacie(20L,officine(10)));
        verifyNoInteractions(lots);
    }
}
