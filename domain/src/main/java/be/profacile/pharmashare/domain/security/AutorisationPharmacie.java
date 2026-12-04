package be.profacile.pharmashare.domain.security;

/** Contrat de contrôle de propriété déjà opérationnel dans le socle. */
public interface AutorisationPharmacie {
    boolean autorise(CompteConnecte compte, Long pharmacieId);
    void verifier(CompteConnecte compte, Long pharmacieId);
}
