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
class PartenaireServiceExerciceTest {
    private final PartenaireRepository partenaires = mock(PartenaireRepository.class);
    private final PartenaireService service = new PartenaireServiceImpl(partenaires);

    @Test
    void creationAdminNeDonnePasHabilitationAutomatique() {
        echo(partenaires);
        var d=new Partenaire();
        d.setNom("Partenaire fictif");
        d.setType("Association");
        d.setPays("BE");
        d.setAdresse("Adresse fictive");
        d.setHabilite(true);
        var r=service.creer(d,adminCompte());
        assertEquals(Boolean.FALSE,r.getHabilite());
        avecEcriture(partenaires);
    }

    @Test
    void officineNePeutPasHabiliter() {
        assertThrows(AccesInterditException.class,()->service.modifierHabilitation(1L,true,officine(10)));
        sansEcriture(partenaires);
    }

    @Test
    void adminHabiliteLePartenaireExistant() {
        var p=id(new Partenaire(),1);
        p.setHabilite(false);
        when(partenaires.findById(1L)).thenReturn(Optional.of(p));
        echo(partenaires);
        assertEquals(Boolean.TRUE,service.modifierHabilitation(1L,true,adminCompte()).getHabilite());
        avecEcriture(partenaires);
    }

    @Test
    void filtreHabiliteUtiliseLeReferentielHabilite() {
        var p=new Partenaire();
        p.setHabilite(true);
        when(partenaires.findByHabiliteTrue()).thenReturn(List.of(p));
        assertEquals(List.of(p),service.rechercher(true,adminCompte()));
    }
}
