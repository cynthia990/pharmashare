package be.profacile.pharmashare.domain.service;

import be.profacile.pharmashare.domain.model.Lot;
import be.profacile.pharmashare.domain.security.CompteConnecte;
import be.profacile.pharmashare.domain.dto.request.*;
import java.util.List;

/** PHARMA-17 — Idriss. Contrat des cas d’utilisation ; voir docs/services-sprint-3.md. */
public interface LotService {

    /**
     * Scénario de déclaration d’un surplus ; activité des contrôles, séquence de persistance et état initial.
     * Identité issue du JWT vérifié, jamais du JSON client.
     */
    Lot creer(Long pharmacieId, CreationLotRequest request, CompteConnecte compte);

    /**
     * Séquence « consulter les lots de son officine » ; alternative de refus d’accès.
     * Identité issue du JWT vérifié, jamais du JSON client.
     */
    List<Lot> rechercherParPharmacie(Long pharmacieId, CompteConnecte compte);

    /**
     * Séquence de lecture d’un lot ; autorisation déterminée à partir de sa vraie pharmacie.
     * Identité issue du JWT vérifié, jamais du JSON client.
     */
    Lot consulter(Long id, CompteConnecte compte);
}
