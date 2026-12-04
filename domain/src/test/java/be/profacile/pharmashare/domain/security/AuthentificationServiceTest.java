package be.profacile.pharmashare.domain.security;

import be.profacile.pharmashare.domain.model.Compte;
import be.profacile.pharmashare.domain.service.impl.AuthentificationServiceImpl;
import be.profacile.pharmashare.domain.repository.CompteRepository;
import be.profacile.pharmashare.domain.exception.AuthentificationRefuseeException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthentificationServiceTest {
    @Mock CompteRepository comptes;
    @Mock MotsDePasse motsDePasse;
    @InjectMocks AuthentificationServiceImpl service;
    Compte compte() { return new Compte("admin@example.invalid", "hash-fictif", RoleCompte.ADMIN, null); }
    @Test void normaliseLEmailEtRetourneUneIdentiteSansHash() {
        var compte=compte();
        when(comptes.findByEmail("admin@example.invalid")).thenReturn(Optional.of(compte));
        when(motsDePasse.correspond("mot-de-passe", "hash-fictif")).thenReturn(true);
        var identite=service.connecter(" ADMIN@example.invalid ", "mot-de-passe");
        assertEquals(compte.getId(), identite.id()); assertEquals(RoleCompte.ADMIN, identite.role());
    }
    @Test void unEmailAbsentEffectueAussiUneVerificationDeHash() {
        when(comptes.findByEmail("absent@example.invalid")).thenReturn(Optional.empty());
        assertThrows(AuthentificationRefuseeException.class, () -> service.connecter("absent@example.invalid", "invalide"));
        verify(motsDePasse).correspondAuHashFactice("invalide");
    }
    @Test void unMauvaisMotDePasseEstRefuse() {
        when(comptes.findByEmail("admin@example.invalid")).thenReturn(Optional.of(compte()));
        assertThrows(AuthentificationRefuseeException.class, () -> service.connecter("admin@example.invalid", "invalide"));
    }
    @Test void unCompteDesactiveEstRefuseMemeAvecLeBonMotDePasse() {
        var compte=compte(); compte.desactiver();
        when(comptes.findByEmail("admin@example.invalid")).thenReturn(Optional.of(compte));
        when(motsDePasse.correspond("correct", "hash-fictif")).thenReturn(true);
        assertThrows(AuthentificationRefuseeException.class, () -> service.connecter("admin@example.invalid", "correct"));
    }
    @Test void limiteBCryptEnOctetsEstRespectee() {
        assertThrows(IllegalArgumentException.class, () -> service.connecter("admin@example.invalid", "é".repeat(40)));
        verifyNoInteractions(comptes);
    }
    @Test void identificationAbsenteEstRefusee() {
        UUID id=UUID.randomUUID(); when(comptes.findById(id)).thenReturn(Optional.empty());
        assertThrows(AuthentificationRefuseeException.class, () -> service.identifier(id));
    }
}
