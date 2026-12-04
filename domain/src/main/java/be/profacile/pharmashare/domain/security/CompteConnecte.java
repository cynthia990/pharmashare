package be.profacile.pharmashare.domain.security;

import java.security.Principal;
import java.util.UUID;

/** Identité construite côté serveur. Ne jamais la créer depuis le JSON du client. */
public record CompteConnecte(UUID id, String email, RoleCompte role, Long pharmacieId) implements Principal {
    @Override public String getName() { return id.toString(); }
    public boolean estAdmin() { return role == RoleCompte.ADMIN; }
}
