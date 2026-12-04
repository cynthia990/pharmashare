package be.profacile.pharmashare.domain.service;

import be.profacile.pharmashare.domain.model.Medicament;
import be.profacile.pharmashare.domain.security.CompteConnecte;
import be.profacile.pharmashare.domain.dto.request.*;
import java.util.List;

/** PHARMA-15 — Cynthia. Contrat des cas d’utilisation ; voir docs/services-sprint-3.md. */
public interface MedicamentService {

    /**
     * Scénario de recherche ; activité « saisir le filtre → rechercher → afficher ».
     * Lecture publique prévue par le ticket.
     */
    List<Medicament> rechercher(String codeCnk);

    /**
     * Séquence de consultation : service → repository → entité, alternative « absent ».
     * Lecture publique prévue par le ticket.
     */
    Medicament consulter(Long id);

    /**
     * Scénario de création d’une référence ; activité de validation puis séquence de sauvegarde.
     * Identité issue du JWT vérifié, jamais du JSON client.
     */
    Medicament creer(CreationMedicamentRequest request, CompteConnecte compte);
}
