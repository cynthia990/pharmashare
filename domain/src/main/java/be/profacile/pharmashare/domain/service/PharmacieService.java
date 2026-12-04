package be.profacile.pharmashare.domain.service;

import be.profacile.pharmashare.domain.model.Pharmacie;
import be.profacile.pharmashare.domain.security.CompteConnecte;
import be.profacile.pharmashare.domain.dto.request.*;
import java.util.List;

/** PHARMA-16 — Jordan. Contrat des cas d’utilisation ; voir docs/services-sprint-3.md. */
public interface PharmacieService {

    /**
     * Scénario de recherche de proximité, réduit au filtre nom prévu par le ticket.
     * Lecture publique prévue par le ticket.
     */
    List<Pharmacie> rechercher(String nom);

    /**
     * Séquence de consultation d’un profil public de pharmacie.
     * Lecture publique prévue par le ticket.
     */
    Pharmacie consulter(Long id);

    /**
     * Activité « modifier son profil » ; alternative « autre propriétaire » et PATCH partiel.
     * Identité issue du JWT vérifié, jamais du JSON client.
     */
    Pharmacie modifier(Long id, ModificationPharmacieRequest request, CompteConnecte compte);
}
