package be.profacile.pharmashare.domain.service;

import be.profacile.pharmashare.domain.model.Partenaire;
import be.profacile.pharmashare.domain.security.CompteConnecte;
import be.profacile.pharmashare.domain.dto.request.*;
import java.util.List;

/** PHARMA-18 — Florent. Contrat des cas d’utilisation ; voir docs/services-sprint-3.md. */
public interface PartenaireService {

    /**
     * Scénario de consultation des partenaires ; branche « uniquement les habilités ».
     * Identité issue du JWT vérifié, jamais du JSON client.
     */
    List<Partenaire> rechercher(Boolean habilite, CompteConnecte compte);

    /**
     * Activité de création d’un établissement, puis séquence service → repository.
     * Identité issue du JWT vérifié, jamais du JSON client.
     */
    Partenaire creer(CreationPartenaireRequest request, CompteConnecte compte);

    /**
     * Scénario administratif d’habilitation ; alternative « acteur non autorisé ».
     * Identité issue du JWT vérifié, jamais du JSON client.
     */
    Partenaire modifierHabilitation(Long id, boolean habilite, CompteConnecte compte);
}
